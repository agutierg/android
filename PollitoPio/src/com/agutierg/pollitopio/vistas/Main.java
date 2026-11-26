package com.agutierg.pollitopio.vistas;

import java.util.concurrent.atomic.AtomicBoolean;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.Toast;

import com.agutierg.pollitopio.R;
import com.agutierg.pollitopio.ads.Intersticial;
import com.agutierg.pollitopio.ads.Recompensado;
import com.agutierg.pollitopio.constants.ConstantesParametros;
import com.agutierg.pollitopio.sonidos.Sonido;
import com.agutierg.pollitopio.sonidos.Tonos;
import com.agutierg.pollitopio.widget.WidgetPollito;
import com.google.android.gms.ads.MobileAds;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

public class Main extends Activity {

	// Preferencias para controlar cuándo pedir la valoración
	private static final String PREFS = "pollito_prefs";
	private static final String KEY_REPRODUCCIONES = "reproducciones";
	private static final String KEY_APERTURAS = "aperturas";

	// Apps propias para promoción cruzada: se alternan en cada apertura
	private static final String PEQUELETRAS_ID = "com.agutierg.pequeletras";
	private static final String KINDIWISE_ID = "com.gutapps.appkindiwise";

	// La canción para llamada y alarma, y un "pío pío" de 2 s para las
	// notificaciones (la canción entera sonaría con cada mensaje)
	private static final Sonido CANCION = new Sonido("pollito_pio.m4a", R.raw.pio_tono, "Pollito Pio");
	private static final Sonido CANCION_CORTA = new Sonido("pollito_pio_corto.m4a", R.raw.pio_corto,
			"Pollito Pio (corto)");

	// Acciones de los accesos directos del icono (res/xml/shortcuts.xml)
	private static final String ACCION_VER_VIDEO = "com.agutierg.pollitopio.VER_VIDEO";
	private static final String ACCION_PONER_TONO = "com.agutierg.pollitopio.PONER_TONO";
	private static final String ACCION_BOTONERA = "com.agutierg.pollitopio.BOTONERA";
	private static final String ACCION_ANADIR_WIDGET = "com.agutierg.pollitopio.ANADIR_WIDGET";

	private Tonos tonos;
	private ObjectAnimator latidoPlay;

	private Button btnPlay;
	private Button btnBotonera;
	private Button btnShare;
	private Button btnWall;
	private Button btnTono;
	private Button btnPromo;

	private ConsentInformation consentInformation;
	// Evita inicializar el SDK de anuncios dos veces
	private final AtomicBoolean adsInicializados = new AtomicBoolean(false);

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
			this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
					WindowManager.LayoutParams.FLAG_FULLSCREEN);
		}

		setContentView(R.layout.layout_main);

		// Consentimiento GDPR (obligatorio en la UE desde 2024).
		// Muestra el formulario si hace falta y después inicializa los anuncios.
		ConsentRequestParameters params = new ConsentRequestParameters.Builder().build();
		consentInformation = UserMessagingPlatform.getConsentInformation(this);
		consentInformation.requestConsentInfoUpdate(this, params,
				() -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(
						Main.this, formError -> {
							if (consentInformation.canRequestAds()) {
								inicializarAds();
							}
						}),
				requestError -> {
					// Sin red o fallo del formulario: si ya había consentimiento previo, seguimos
					if (consentInformation.canRequestAds()) {
						inicializarAds();
					}
				});

		// Si ya se obtuvo consentimiento en una sesión anterior, no hay que esperar
		if (consentInformation.canRequestAds()) {
			inicializarAds();
		}

		tonos = new Tonos(this);

		btnPlay = (Button) findViewById(R.id.btnPlay);
		btnBotonera = (Button) findViewById(R.id.btnBotonera);
		btnShare = (Button) findViewById(R.id.btnShare);
		btnWall = (Button) findViewById(R.id.btnWallpaper);
		btnTono = (Button) findViewById(R.id.btnTono);
		btnPromo = (Button) findViewById(R.id.btnPequeLetras);

		// Aperturas pares: KindiWise; impares: PequeLetras
		SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
		int aperturas = prefs.getInt(KEY_APERTURAS, 0);
		prefs.edit().putInt(KEY_APERTURAS, aperturas + 1).apply();
		final boolean promoKindiWise = aperturas % 2 == 0;
		btnPromo.setText(promoKindiWise ? R.string.kindiwise : R.string.pequeletras);

		btnPromo.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View view) {
				abrirFichaPlay(promoKindiWise ? KINDIWISE_ID : PEQUELETRAS_ID);
			}
		});

		btnTono.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View view) {
				if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
					Toast.makeText(Main.this, R.string.tono_no_disponible, Toast.LENGTH_LONG).show();
				} else {
					tonos.elegirTipo(CANCION, CANCION_CORTA);
				}
			}
		});

		btnPlay.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View view) {
				Intent vistaPlayer = new Intent(view.getContext(),
						VideoViewDemo.class);
				startActivityForResult(vistaPlayer,
						Integer.valueOf(ConstantesParametros.VISTA_PLAYER));
			}
		});

		btnBotonera.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View view) {
				startActivity(new Intent(view.getContext(), Botonera.class));
			}
		});

		btnShare.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View view) {
				// Se comparte la ficha de la app: cada envío es una posible instalación
				final Intent intent = new Intent(Intent.ACTION_SEND);
				intent.setType("text/plain");
				intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.compartir_texto)
						+ "\nhttps://play.google.com/store/apps/details?id=" + getPackageName()
						+ "&referrer=utm_source%3Dshare%26utm_medium%3Dapp");
				intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				Intersticial.mostrar(Main.this, () -> startActivity(
						Intent.createChooser(intent, getString(R.string.compartir_con))));
			}
		});

		btnWall.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View view) {
				Intent vistaWall = new Intent(view.getContext(),
						SetWallpaper.class);
				startActivityForResult(vistaWall,
						Integer.valueOf(ConstantesParametros.VISTA_WALL));
			}
		});

		animarEntrada();

		// Solo en un arranque nuevo: si el sistema recrea la actividad, no se repite
		if (savedInstanceState == null) {
			atenderAtajo(getIntent());
		}
	}

	/** Si se entró desde un acceso directo del icono, va directo a esa función. */
	private void atenderAtajo(Intent intent) {
		String accion = intent != null ? intent.getAction() : null;
		if (ACCION_VER_VIDEO.equals(accion)) {
			btnPlay.performClick();
		} else if (ACCION_PONER_TONO.equals(accion)) {
			btnTono.performClick();
		} else if (ACCION_BOTONERA.equals(accion)) {
			btnBotonera.performClick();
		} else if (ACCION_ANADIR_WIDGET.equals(accion)) {
			anadirWidget();
		}
	}

	/**
	 * Pide al launcher que coloque el widget del pollito en la pantalla de
	 * inicio (el usuario confirma en un diálogo del sistema). Si el launcher no
	 * lo permite, explica cómo añadirlo a mano.
	 */
	private void anadirWidget() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			AppWidgetManager manager = getSystemService(AppWidgetManager.class);
			if (manager != null && manager.isRequestPinAppWidgetSupported()) {
				manager.requestPinAppWidget(new ComponentName(this, WidgetPollito.class), null, null);
				return;
			}
		}
		Toast.makeText(this, R.string.widget_a_mano, Toast.LENGTH_LONG).show();
	}

	@Override
	protected void onResume() {
		super.onResume();
		// Al volver de la pantalla de permisos, aplicamos el tono que se pidió
		tonos.alVolver();
	}

	@Override
	protected void onDestroy() {
		if (latidoPlay != null) {
			latidoPlay.cancel();
		}
		super.onDestroy();
	}

	/**
	 * Los botones suben uno tras otro y el de PLAY se queda "latiendo"
	 * suavemente para invitar a pulsarlo.
	 */
	private void animarEntrada() {
		ViewGroup contenedor = (ViewGroup) btnPlay.getParent();
		float desplazamiento = 80 * getResources().getDisplayMetrics().density;
		for (int i = 0; i < contenedor.getChildCount(); i++) {
			View boton = contenedor.getChildAt(i);
			boton.setAlpha(0f);
			boton.setTranslationY(desplazamiento);
			boton.animate()
					.alpha(1f)
					.translationY(0f)
					.setStartDelay(150L + i * 90L)
					.setDuration(450)
					.setInterpolator(new OvershootInterpolator(1.2f))
					.start();
		}

		latidoPlay = ObjectAnimator.ofPropertyValuesHolder(btnPlay,
				PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.06f),
				PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.06f));
		latidoPlay.setDuration(700);
		latidoPlay.setStartDelay(1200);
		latidoPlay.setRepeatCount(ValueAnimator.INFINITE);
		latidoPlay.setRepeatMode(ValueAnimator.REVERSE);
		latidoPlay.setInterpolator(new DecelerateInterpolator());
		latidoPlay.start();
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);

		// Al volver de reproducir el vídeo (momento positivo) contamos la
		// reproducción y, cada cierto número de veces, pedimos la valoración.
		if (requestCode == Integer.valueOf(ConstantesParametros.VISTA_PLAYER)) {
			SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
			int veces = prefs.getInt(KEY_REPRODUCCIONES, 0) + 1;
			prefs.edit().putInt(KEY_REPRODUCCIONES, veces).apply();

			// Pedimos valoración en la 2ª reproducción y luego cada 15.
			// Google decide (cuotas) si muestra realmente el diálogo.
			if (veces == 2 || veces % 15 == 0) {
				solicitarValoracion();
			}
		}
	}

	/**
	 * Abre la ficha de otra app propia en Google Play, con referrer UTM para
	 * ver en Play Console las instalaciones que llegan desde el Pollito.
	 * Usa el esquema market:// y, si no hay tienda instalada, cae al navegador.
	 */
	private void abrirFichaPlay(String paquete) {
		String query = "details?id=" + paquete
				+ "&referrer=utm_source%3Dpollitopio%26utm_medium%3Dapp%26utm_campaign%3Dcrosspromo";
		try {
			Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://" + query));
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			startActivity(intent);
		} catch (ActivityNotFoundException e) {
			Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(
					"https://play.google.com/store/apps/" + query));
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			startActivity(intent);
		}
	}

	/**
	 * Lanza el flujo oficial de valoración dentro de la app (In-App Review API).
	 * No sabemos si el usuario valora ni si se muestra el diálogo: Google lo
	 * gestiona con cuotas. Por eso no hay que mostrar mensajes ni recompensas.
	 */
	private void solicitarValoracion() {
		final ReviewManager manager = ReviewManagerFactory.create(this);
		manager.requestReviewFlow().addOnCompleteListener(request -> {
			if (request.isSuccessful()) {
				ReviewInfo reviewInfo = request.getResult();
				manager.launchReviewFlow(Main.this, reviewInfo)
						.addOnCompleteListener(flow -> {
							// Flujo terminado; nada más que hacer.
						});
			}
		});
	}

	private void inicializarAds() {
		if (adsInicializados.getAndSet(true)) {
			return;
		}
		MobileAds.initialize(this, initializationStatus -> {
			Intersticial.precargar(Main.this);
			// Para ofrecer la hora sin anuncios tras el intersticial
			Recompensado.precargar(Main.this);
		});
	}
}
