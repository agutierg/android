package com.agutierg.pollitopio.vistas;

import android.app.Activity;
import android.app.AlertDialog;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.agutierg.pollitopio.R;
import com.agutierg.pollitopio.ads.Banner;
import com.agutierg.pollitopio.ads.Recompensado;
import com.agutierg.pollitopio.sonidos.Sonido;
import com.agutierg.pollitopio.sonidos.Tonos;
import com.google.android.gms.ads.AdView;

/**
 * Botonera con los sonidos de todos los animales de la canción.
 * Tocar = suena; mantener pulsado (o el botón ⋮) = ponerlo de tono o compartirlo.
 * Algunos sonidos llevan candado y se desbloquean para siempre viendo un
 * anuncio recompensado (en esta pantalla no hay intersticial al salir).
 */
public class Botonera extends Activity {

	/** Un animal de la botonera. Los audios se recortaron de pio_tono.m4a. */
	private static final class Animal {
		final String clave;
		final int nombre;
		final String onomatopeya;
		final int raw;
		final int imagen;
		// Se desbloquea viendo un anuncio recompensado
		final boolean premium;

		Animal(String clave, int nombre, String onomatopeya, int raw, int imagen, boolean premium) {
			this.clave = clave;
			this.nombre = nombre;
			this.onomatopeya = onomatopeya;
			this.raw = raw;
			this.imagen = imagen;
			this.premium = premium;
		}
	}

	// Mismo orden en que aparecen en la canción
	private static final Animal[] ANIMALES = {
			new Animal("pollito", R.string.animal_pollito, "Pío pío", R.raw.animal_pollito, R.drawable.animal_pollito, false),
			new Animal("gallina", R.string.animal_gallina, "Coo", R.raw.animal_gallina, R.drawable.animal_gallina, false),
			new Animal("gallo", R.string.animal_gallo, "Cocorocó", R.raw.animal_gallo, R.drawable.animal_gallo, false),
			new Animal("pavo", R.string.animal_pavo, "Glú glú glú", R.raw.animal_pavo, R.drawable.animal_pavo, false),
			new Animal("paloma", R.string.animal_paloma, "Ruu", R.raw.animal_paloma, R.drawable.animal_paloma, false),
			new Animal("gato", R.string.animal_gato, "Miao", R.raw.animal_gato, R.drawable.animal_gato, false),
			new Animal("perro", R.string.animal_perro, "Guau guau", R.raw.animal_perro, R.drawable.animal_perro, false),
			new Animal("cabra", R.string.animal_cabra, "Meee", R.raw.animal_cabra, R.drawable.animal_cabra, false),
			new Animal("oveja", R.string.animal_oveja, "Beee", R.raw.animal_oveja, R.drawable.animal_oveja, true),
			new Animal("vaca", R.string.animal_vaca, "Moo", R.raw.animal_vaca, R.drawable.animal_vaca, true),
			new Animal("toro", R.string.animal_toro, "Muu", R.raw.animal_toro, R.drawable.animal_toro, true),
			new Animal("tractor", R.string.animal_tractor, "Brum", R.raw.animal_tractor, R.drawable.animal_tractor, true),
			new Animal("ohoh", R.string.animal_ohoh, "¡Oh oh!", R.raw.animal_ohoh, R.drawable.animal_ohoh, true),
	};

	private static final String PREFS = "pollito_prefs";
	private static final String KEY_DESBLOQUEADO = "desbloqueado_";

	private SoundPool soundPool;
	private int[] idsSonido;
	private Tonos tonos;
	private AdView adView;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.layout_botonera);

		tonos = new Tonos(this);
		Recompensado.precargar(this);
		adView = Banner.cargar(this, (LinearLayout) findViewById(R.id.llBotonera));

		// SoundPool: los sonidos se precargan y suenan al instante, aunque se
		// pulsen varios seguidos
		soundPool = new SoundPool.Builder()
				.setMaxStreams(4)
				.setAudioAttributes(new AudioAttributes.Builder()
						.setUsage(AudioAttributes.USAGE_MEDIA)
						.setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
						.build())
				.build();
		idsSonido = new int[ANIMALES.length];
		for (int i = 0; i < ANIMALES.length; i++) {
			idsSonido[i] = soundPool.load(this, ANIMALES[i].raw, 1);
		}

		findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

		GridLayout grid = (GridLayout) findViewById(R.id.gridAnimales);
		LayoutInflater inflater = LayoutInflater.from(this);
		for (int i = 0; i < ANIMALES.length; i++) {
			grid.addView(crearTarjeta(inflater, grid, i));
		}
	}

	private View crearTarjeta(LayoutInflater inflater, GridLayout grid, final int indice) {
		final Animal animal = ANIMALES[indice];
		final View tarjeta = inflater.inflate(R.layout.item_animal, grid, false);

		// Dos columnas del mismo ancho
		GridLayout.LayoutParams params = (GridLayout.LayoutParams) tarjeta.getLayoutParams();
		params.width = 0;
		params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
		tarjeta.setLayoutParams(params);

		ImageView imagen = (ImageView) tarjeta.findViewById(R.id.ivAnimal);
		imagen.setImageResource(animal.imagen);
		imagen.setClipToOutline(true);
		((TextView) tarjeta.findViewById(R.id.tvNombre)).setText(animal.nombre);
		((TextView) tarjeta.findViewById(R.id.tvSonido)).setText(animal.onomatopeya);
		tarjeta.setContentDescription(getString(animal.nombre) + ", " + animal.onomatopeya);

		pintarCandado(tarjeta, animal);
		tarjeta.setOnClickListener(v -> {
			if (bloqueado(animal)) {
				ofrecerDesbloqueo(indice, tarjeta);
			} else {
				sonar(indice, tarjeta);
			}
		});
		tarjeta.setOnLongClickListener(v -> {
			abrirOpciones(indice, tarjeta);
			return true;
		});
		tarjeta.findViewById(R.id.btnMas).setOnClickListener(v -> abrirOpciones(indice, tarjeta));
		return tarjeta;
	}

	private void abrirOpciones(int indice, View tarjeta) {
		if (bloqueado(ANIMALES[indice])) {
			ofrecerDesbloqueo(indice, tarjeta);
		} else {
			mostrarOpciones(ANIMALES[indice]);
		}
	}

	private boolean bloqueado(Animal animal) {
		return animal.premium && !getSharedPreferences(PREFS, MODE_PRIVATE)
				.getBoolean(KEY_DESBLOQUEADO + animal.clave, false);
	}

	private void pintarCandado(View tarjeta, Animal animal) {
		tarjeta.findViewById(R.id.tvCandado)
				.setVisibility(bloqueado(animal) ? View.VISIBLE : View.GONE);
	}

	/** Propone ver un vídeo para desbloquear el sonido para siempre. */
	private void ofrecerDesbloqueo(final int indice, final View tarjeta) {
		final Animal animal = ANIMALES[indice];
		new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
				.setTitle(getString(R.string.desbloquear_titulo, getString(animal.nombre)))
				.setMessage(R.string.desbloquear_mensaje)
				.setPositiveButton(R.string.desbloquear_ver, (dialog, which) ->
						Recompensado.mostrar(this,
								() -> desbloquear(indice, tarjeta, R.string.desbloqueado),
								() -> desbloquear(indice, tarjeta, R.string.desbloqueado_regalo)))
				.setNegativeButton(R.string.desbloquear_no, null)
				.show();
	}

	private void desbloquear(int indice, View tarjeta, int mensaje) {
		Animal animal = ANIMALES[indice];
		getSharedPreferences(PREFS, MODE_PRIVATE).edit()
				.putBoolean(KEY_DESBLOQUEADO + animal.clave, true).apply();
		pintarCandado(tarjeta, animal);
		Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
		sonar(indice, tarjeta);
	}

	/** Reproduce el sonido con un pequeño "bote" de la tarjeta. */
	private void sonar(int indice, View tarjeta) {
		soundPool.play(idsSonido[indice], 1f, 1f, 1, 0, 1f);
		tarjeta.setScaleX(0.9f);
		tarjeta.setScaleY(0.9f);
		tarjeta.animate()
				.scaleX(1f)
				.scaleY(1f)
				.setDuration(300)
				.setInterpolator(new OvershootInterpolator(3f))
				.start();
	}

	private void mostrarOpciones(final Animal animal) {
		final Sonido sonido = new Sonido("pollito_pio_" + animal.clave + ".m4a", animal.raw,
				"Pollito Pio - " + getString(animal.nombre));
		final int[] tipos = { RingtoneManager.TYPE_RINGTONE,
				RingtoneManager.TYPE_NOTIFICATION, RingtoneManager.TYPE_ALARM };

		new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
				.setTitle(getString(animal.nombre) + " · " + animal.onomatopeya)
				.setItems(new CharSequence[] { getString(R.string.tono_llamada),
						getString(R.string.tono_notificacion),
						getString(R.string.tono_alarma),
						getString(R.string.compartir_sonido) },
						(dialog, which) -> {
							if (which == 3) {
								tonos.compartir(sonido);
							} else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
								Toast.makeText(this, R.string.tono_no_disponible, Toast.LENGTH_LONG).show();
							} else {
								tonos.establecer(sonido, tipos[which]);
							}
						})
				.show();
	}

	@Override
	protected void onResume() {
		super.onResume();
		if (adView != null) {
			adView.resume();
		}
		// Al volver de la pantalla de permisos, aplicamos el tono que se pidió
		tonos.alVolver();
	}

	@Override
	protected void onPause() {
		if (adView != null) {
			adView.pause();
		}
		super.onPause();
	}

	@Override
	protected void onDestroy() {
		if (adView != null) {
			adView.destroy();
		}
		if (soundPool != null) {
			soundPool.release();
		}
		super.onDestroy();
	}
}
