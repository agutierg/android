package com.agutierg.pollitopio.vistas;

import java.util.Locale;

import android.app.Activity;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.window.OnBackInvokedDispatcher;

import androidx.annotation.RequiresApi;
import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import com.agutierg.pollitopio.R;
import com.agutierg.pollitopio.ads.Banner;
import com.agutierg.pollitopio.ads.Intersticial;
import com.google.android.gms.ads.AdView;

/**
 * Reproductor del vídeo con Media3 (ExoPlayer): bucle automático, foco de
 * audio (se pausa si entra una llamada o se desconectan los auriculares) y
 * barra de progreso para saltar a cualquier punto.
 */
public class VideoViewDemo extends Activity {

	// Cada cuánto se refresca la barra de progreso
	private static final long REFRESCO_MS = 250;

	private ExoPlayer player;
	private PlayerView playerView;
	private ImageButton mPlay;
	private ImageButton mReset;
	private ImageButton mStop;
	private SeekBar sbProgreso;
	private TextView tvPosicion;
	private TextView tvDuracion;
	private boolean arrastrando;

	private LinearLayout llPlayer;
	private AdView adView;

	private final Handler handler = new Handler(Looper.getMainLooper());
	private final Runnable refrescarProgreso = new Runnable() {
		@Override
		public void run() {
			actualizarProgreso();
			handler.postDelayed(this, REFRESCO_MS);
		}
	};

	@Override
	public void onCreate(Bundle icicle) {
		super.onCreate(icicle);
		setContentView(R.layout.ejemplo);

		llPlayer = (LinearLayout) findViewById(R.id.llPlayer);

		adView = Banner.cargar(this, llPlayer);

		playerView = (PlayerView) findViewById(R.id.playerView);
		mPlay = (ImageButton) findViewById(R.id.play);
		mReset = (ImageButton) findViewById(R.id.reset);
		mStop = (ImageButton) findViewById(R.id.stop);
		sbProgreso = (SeekBar) findViewById(R.id.sbProgreso);
		tvPosicion = (TextView) findViewById(R.id.tvPosicion);
		tvDuracion = (TextView) findViewById(R.id.tvDuracion);

		prepararVideo();

		// Un único botón que alterna entre reproducir y pausar
		mPlay.setOnClickListener(new OnClickListener() {
			public void onClick(View view) {
				if (player.isPlaying()) {
					player.pause();
				} else {
					player.play();
				}
			}
		});
		mReset.setOnClickListener(new OnClickListener() {
			public void onClick(View view) {
				// Reiniciar desde el principio y reproducir
				player.seekTo(0);
				player.play();
			}
		});
		mStop.setOnClickListener(new OnClickListener() {
			public void onClick(View view) {
				// Cerrar el reproductor y volver a la pantalla principal
				cerrar();
			}
		});

		sbProgreso.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
			@Override
			public void onProgressChanged(SeekBar seekBar, int progreso, boolean delUsuario) {
				if (delUsuario) {
					tvPosicion.setText(formatear(progreso));
				}
			}

			@Override
			public void onStartTrackingTouch(SeekBar seekBar) {
				arrastrando = true;
			}

			@Override
			public void onStopTrackingTouch(SeekBar seekBar) {
				arrastrando = false;
				player.seekTo(seekBar.getProgress());
			}
		});

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			registrarAtras();
		}
	}

	private void prepararVideo() {
		player = new ExoPlayer.Builder(this).build();
		// true = gestiona el foco de audio (llamadas, otras apps de música...)
		player.setAudioAttributes(new AudioAttributes.Builder()
				.setUsage(C.USAGE_MEDIA)
				.setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
				.build(), true);
		// Pausa si se desconectan los auriculares
		player.setHandleAudioBecomingNoisy(true);
		// Repetir el vídeo automáticamente al terminar
		player.setRepeatMode(Player.REPEAT_MODE_ONE);
		player.addListener(new Player.Listener() {
			@Override
			public void onIsPlayingChanged(boolean isPlaying) {
				actualizarBotonPlay();
			}

			@Override
			public void onPlaybackStateChanged(int estado) {
				if (estado == Player.STATE_READY) {
					long duracion = player.getDuration();
					if (duracion != C.TIME_UNSET) {
						sbProgreso.setMax((int) duracion);
						tvDuracion.setText(formatear(duracion));
					}
				}
			}
		});

		playerView.setPlayer(player);
		player.setMediaItem(MediaItem.fromUri(Uri.parse("android.resource://"
				+ getPackageName() + "/" + R.raw.pio)));
		player.prepare();
		player.setPlayWhenReady(true);
	}

	/**
	 * Android 13+: el gesto/botón "atrás" llega por OnBackInvokedDispatcher
	 * (necesario con enableOnBackInvokedCallback="true" y la animación predictiva).
	 */
	@RequiresApi(Build.VERSION_CODES.TIRAMISU)
	private void registrarAtras() {
		getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
				OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::cerrar);
	}

	private void actualizarBotonPlay() {
		boolean reproduciendo = player.isPlaying();
		mPlay.setImageResource(reproduciendo
				? android.R.drawable.ic_media_pause
				: android.R.drawable.ic_media_play);
		mPlay.setContentDescription(getString(reproduciendo ? R.string.pause : R.string.play));
	}

	private void actualizarProgreso() {
		if (player == null || arrastrando) {
			return;
		}
		long posicion = player.getCurrentPosition();
		sbProgreso.setProgress((int) posicion);
		tvPosicion.setText(formatear(posicion));
	}

	private static String formatear(long ms) {
		long segundos = ms / 1000;
		return String.format(Locale.ROOT, "%d:%02d", segundos / 60, segundos % 60);
	}

	/** Solo se usa hasta Android 12; desde Android 13 lo gestiona registrarAtras(). */
	@SuppressWarnings("deprecation")
	@Override
	public void onBackPressed() {
		cerrar();
	}

	/** Sale del reproductor pasando por el intersticial. */
	private void cerrar() {
		player.pause();
		Intersticial.mostrar(this, this::finish);
	}

	@Override
	protected void onPause() {
		if (adView != null) {
			adView.pause();
		}
		handler.removeCallbacks(refrescarProgreso);
		if (player != null) {
			player.pause();
		}
		super.onPause();
	}

	@Override
	protected void onResume() {
		super.onResume();
		if (adView != null) {
			adView.resume();
		}
		handler.post(refrescarProgreso);
	}

	@Override
	protected void onDestroy() {
		if (adView != null) {
			adView.destroy();
		}
		handler.removeCallbacks(refrescarProgreso);
		if (player != null) {
			player.release();
			player = null;
		}
		super.onDestroy();
	}
}
