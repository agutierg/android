package com.agutierg.pollitopio.ads;

import android.app.Activity;
import android.util.DisplayMetrics;
import android.view.ViewGroup;

import com.agutierg.pollitopio.BuildConfig;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;

/**
 * Banner adaptativo anclado: ocupa todo el ancho de la pantalla con la altura
 * que AdMob considera óptima para ese dispositivo (suele rendir más que el
 * BANNER fijo de 320x50).
 */
public final class Banner {

	// En debug (y debugMinificado) se usan anuncios de prueba; en release, el bloque real "Pollito pio"
	private static final String AD_UNIT_ID = BuildConfig.ANUNCIOS_PRUEBA
			? "ca-app-pub-3940256099942544/9214589741"
			: "ca-app-pub-3391184176179743/1249072833";

	private Banner() {
	}

	/**
	 * Crea el banner, lo añade al contenedor y empieza a cargarlo.
	 * Devuelve null (sin banner) durante la hora sin anuncios.
	 */
	public static AdView cargar(Activity activity, ViewGroup contenedor) {
		if (SinAnuncios.activo(activity)) {
			return null;
		}
		AdView adView = new AdView(activity);
		adView.setAdUnitId(AD_UNIT_ID);
		adView.setAdSize(tamanoAdaptativo(activity));
		contenedor.addView(adView);
		adView.loadAd(new AdRequest.Builder().build());
		return adView;
	}

	private static AdSize tamanoAdaptativo(Activity activity) {
		DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
		int anchoDp = (int) (metrics.widthPixels / metrics.density);
		return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, anchoDp);
	}
}
