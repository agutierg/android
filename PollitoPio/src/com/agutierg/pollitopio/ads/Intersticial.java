package com.agutierg.pollitopio.ads;

import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;

import androidx.annotation.NonNull;

import com.agutierg.pollitopio.BuildConfig;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

/**
 * Intersticial compartido por toda la app.
 * Se precarga para mostrarse al instante y, tras cada muestra, se carga el
 * siguiente. Un tiempo mínimo entre anuncios evita saturar al usuario
 * (y problemas con las políticas de AdMob).
 */
public final class Intersticial {

	// En debug (y debugMinificado) se usan anuncios de prueba; en release, el bloque real "Pollito pio"
	private static final String AD_UNIT_ID = BuildConfig.ANUNCIOS_PRUEBA
			? "ca-app-pub-3940256099942544/1033173712"
			: "ca-app-pub-3391184176179743/3153181446";

	// Tiempo mínimo entre dos intersticiales
	private static final long INTERVALO_MINIMO_MS = 180_000;

	private static InterstitialAd anuncio;
	private static boolean cargando;
	private static long ultimaMuestra;

	private Intersticial() {
	}

	/** Carga el siguiente anuncio si no hay uno listo ni cargándose. */
	public static void precargar(Context context) {
		if (anuncio != null || cargando) {
			return;
		}
		cargando = true;
		InterstitialAd.load(context.getApplicationContext(), AD_UNIT_ID,
				new AdRequest.Builder().build(),
				new InterstitialAdLoadCallback() {
					@Override
					public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
						anuncio = interstitialAd;
						cargando = false;
					}

					@Override
					public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
						cargando = false;
					}
				});
	}

	/**
	 * Muestra el intersticial si está listo, ha pasado el tiempo mínimo y el
	 * usuario no está en su hora sin anuncios.
	 * {@code despues} se ejecuta siempre: al cerrar el anuncio o, si no se
	 * muestra, inmediatamente.
	 */
	public static void mostrar(final Activity activity, final Runnable despues) {
		if (SinAnuncios.activo(activity)) {
			despues.run();
			return;
		}
		long ahora = SystemClock.elapsedRealtime();
		if (anuncio == null || (ultimaMuestra != 0 && ahora - ultimaMuestra < INTERVALO_MINIMO_MS)) {
			precargar(activity);
			despues.run();
			return;
		}

		InterstitialAd actual = anuncio;
		anuncio = null;
		ultimaMuestra = ahora;
		actual.setFullScreenContentCallback(new FullScreenContentCallback() {
			@Override
			public void onAdDismissedFullScreenContent() {
				precargar(activity);
				// Justo tras un intersticial es cuando más apetece quitarlos
				SinAnuncios.ofrecer(activity, despues);
			}

			@Override
			public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
				precargar(activity);
				despues.run();
			}
		});
		actual.show(activity);
	}
}
