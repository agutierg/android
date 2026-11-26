package com.agutierg.pollitopio.ads;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import com.agutierg.pollitopio.R;

/**
 * Una hora sin anuncios a cambio de ver un recompensado.
 * Se ofrece al cerrar un intersticial, como mucho una vez al día. Mientras
 * dura no salen intersticiales ni banners (la promoción de apps propias sí).
 * Se guarda la hora de fin en preferencias para que sobreviva a cerrar la app.
 */
public final class SinAnuncios {

	private static final String PREFS = "pollito_prefs";
	private static final String KEY_HASTA = "sin_anuncios_hasta";
	private static final String KEY_DIA_OFERTA = "sin_anuncios_dia_oferta";

	private static final long DURACION_MS = 60 * 60 * 1000L;
	private static final long DIA_MS = 24 * 60 * 60 * 1000L;

	private SinAnuncios() {
	}

	/** Indica si el usuario está dentro de su hora sin anuncios. */
	public static boolean activo(Context context) {
		return System.currentTimeMillis() < prefs(context).getLong(KEY_HASTA, 0);
	}

	/**
	 * Tras un intersticial: si hoy no se ha ofrecido y hay recompensado
	 * cargado, propone la hora sin anuncios. {@code despues} se ejecuta
	 * siempre, acepte o no, cuando el usuario termina.
	 */
	public static void ofrecer(final Activity activity, final Runnable despues) {
		long hoy = System.currentTimeMillis() / DIA_MS;
		SharedPreferences prefs = prefs(activity);
		if (activity.isFinishing() || !Recompensado.listo()
				|| prefs.getLong(KEY_DIA_OFERTA, -1) == hoy) {
			despues.run();
			return;
		}
		prefs.edit().putLong(KEY_DIA_OFERTA, hoy).apply();

		new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
				.setTitle(R.string.sin_anuncios_titulo)
				.setMessage(R.string.sin_anuncios_mensaje)
				.setCancelable(false)
				.setPositiveButton(R.string.desbloquear_ver, (dialog, which) ->
						Recompensado.mostrar(activity,
								() -> {
									activar(activity);
									despues.run();
								},
								despues,
								despues))
				.setNegativeButton(R.string.sin_anuncios_no, (dialog, which) -> despues.run())
				.show();
	}

	private static void activar(Context context) {
		prefs(context).edit()
				.putLong(KEY_HASTA, System.currentTimeMillis() + DURACION_MS).apply();
		Toast.makeText(context.getApplicationContext(), R.string.sin_anuncios_ok, Toast.LENGTH_LONG).show();
	}

	private static SharedPreferences prefs(Context context) {
		return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}
}
