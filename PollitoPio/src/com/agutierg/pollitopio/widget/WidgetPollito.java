package com.agutierg.pollitopio.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.widget.RemoteViews;

import com.agutierg.pollitopio.R;
import com.agutierg.pollitopio.vistas.Main;

/**
 * Widget de la pantalla de inicio: al tocar el pollito suena "pío pío";
 * al tocar el texto se abre la app.
 */
public class WidgetPollito extends AppWidgetProvider {

	private static final String ACCION_PIO = "com.agutierg.pollitopio.WIDGET_PIO";

	@Override
	public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
		Intent pio = new Intent(context, WidgetPollito.class).setAction(ACCION_PIO);
		PendingIntent piPio = PendingIntent.getBroadcast(context, 0, pio,
				PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

		Intent abrir = new Intent(context, Main.class)
				.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
		PendingIntent piAbrir = PendingIntent.getActivity(context, 1, abrir,
				PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

		for (int id : ids) {
			RemoteViews vistas = new RemoteViews(context.getPackageName(), R.layout.widget_pollito);
			vistas.setOnClickPendingIntent(R.id.ivWidgetPollito, piPio);
			vistas.setOnClickPendingIntent(R.id.tvWidgetTexto, piAbrir);
			manager.updateAppWidget(id, vistas);
		}
	}

	@Override
	public void onReceive(Context context, Intent intent) {
		super.onReceive(context, intent);
		if (ACCION_PIO.equals(intent.getAction())) {
			sonar(context);
		}
	}

	/**
	 * Reproduce el pío. goAsync() mantiene vivo el receptor hasta que acaba
	 * el sonido (dura 2 s; el sistema permite unos 10).
	 */
	private void sonar(Context context) {
		final PendingResult resultado = goAsync();
		AudioAttributes atributos = new AudioAttributes.Builder()
				.setUsage(AudioAttributes.USAGE_MEDIA)
				.setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
				.build();
		MediaPlayer mp = MediaPlayer.create(context.getApplicationContext(),
				R.raw.animal_pollito, atributos, AudioManager.AUDIO_SESSION_ID_GENERATE);
		if (mp == null) {
			resultado.finish();
			return;
		}
		mp.setOnCompletionListener(reproductor -> {
			reproductor.release();
			resultado.finish();
		});
		mp.setOnErrorListener((reproductor, what, extra) -> {
			reproductor.release();
			resultado.finish();
			return true;
		});
		mp.start();
	}
}
