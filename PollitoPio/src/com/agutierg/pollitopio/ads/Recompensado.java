package com.agutierg.pollitopio.ads;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.NonNull;

import com.agutierg.pollitopio.BuildConfig;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

/**
 * Anuncio recompensado: desbloquea sonidos de la botonera y da una hora sin
 * anuncios (ver {@link SinAnuncios}).
 * Se precarga para mostrarse al instante. Si no hay anuncio (sin conexión
 * o sin inventario) se avisa con {@code sinAnuncio}
 * para no dejar al usuario bloqueado en una app que presume de offline.
 */
public final class Recompensado {

	// En debug (y debugMinificado) se usa el anuncio de prueba de Google; en release, el bloque
	// recompensado real de Pollito pio
	private static final String AD_UNIT_ID = BuildConfig.ANUNCIOS_PRUEBA
			? "ca-app-pub-3940256099942544/5224354917"
			: "ca-app-pub-3391184176179743/9394034973";

	private static RewardedAd anuncio;
	private static boolean cargando;

	private Recompensado() {
	}

	/** Carga el siguiente anuncio si no hay uno listo ni cargándose. */
	public static void precargar(Context context) {
		if (anuncio != null || cargando) {
			return;
		}
		cargando = true;
		RewardedAd.load(context.getApplicationContext(), AD_UNIT_ID,
				new AdRequest.Builder().build(),
				new RewardedAdLoadCallback() {
					@Override
					public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
						anuncio = rewardedAd;
						cargando = false;
					}

					@Override
					public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
						cargando = false;
					}
				});
	}

	/** Indica si hay un anuncio cargado y listo para mostrarse. */
	public static boolean listo() {
		return anuncio != null;
	}

	/**
	 * Muestra el anuncio. {@code alGanar} se ejecuta si el usuario lo ve
	 * entero; {@code sinAnuncio} si no hay ninguno disponible.
	 * Si lo cierra antes de tiempo, no se ejecuta ninguno de los dos.
	 */
	public static void mostrar(final Activity activity, final Runnable alGanar,
			final Runnable sinAnuncio) {
		mostrar(activity, alGanar, sinAnuncio, null);
	}

	/**
	 * Como {@link #mostrar(Activity, Runnable, Runnable)}, pero si el usuario
	 * lo cierra antes de tiempo se ejecuta {@code alAbandonar} (puede ser null).
	 */
	public static void mostrar(final Activity activity, final Runnable alGanar,
			final Runnable sinAnuncio, final Runnable alAbandonar) {
		if (anuncio == null) {
			precargar(activity);
			sinAnuncio.run();
			return;
		}

		RewardedAd actual = anuncio;
		anuncio = null;
		final boolean[] ganado = { false };
		actual.setFullScreenContentCallback(new FullScreenContentCallback() {
			@Override
			public void onAdDismissedFullScreenContent() {
				precargar(activity);
				// La recompensa se aplica al cerrar, cuando ya se ve la botonera
				if (ganado[0]) {
					alGanar.run();
				} else if (alAbandonar != null) {
					alAbandonar.run();
				}
			}

			@Override
			public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
				precargar(activity);
				sinAnuncio.run();
			}
		});
		actual.show(activity, rewardItem -> ganado[0] = true);
	}
}
