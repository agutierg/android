package com.agutierg.pollitopio.sonidos;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.core.content.FileProvider;

import com.agutierg.pollitopio.R;
import com.agutierg.pollitopio.ads.Intersticial;

/**
 * Pone sonidos de la app como tono de llamada, notificación o alarma, y los
 * comparte como audio. Cada pantalla crea su instancia y llama a
 * {@link #alVolver()} desde onResume para completar lo pendiente tras
 * conceder el permiso WRITE_SETTINGS.
 */
public final class Tonos {

	private static final int[] TIPOS = { RingtoneManager.TYPE_RINGTONE,
			RingtoneManager.TYPE_NOTIFICATION, RingtoneManager.TYPE_ALARM };

	private final Activity activity;

	// Tono pendiente de aplicar al volver de conceder WRITE_SETTINGS
	private Sonido sonidoPendiente;
	private int tipoPendiente = -1;

	public Tonos(Activity activity) {
		this.activity = activity;
	}

	/**
	 * Pregunta si el sonido se usará como llamada, notificación o alarma.
	 * {@code paraNotificacion} permite usar otro audio (más corto) en ese caso.
	 */
	@RequiresApi(Build.VERSION_CODES.Q)
	public void elegirTipo(final Sonido sonido, final Sonido paraNotificacion) {
		new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
				.setTitle(R.string.tono_donde)
				.setItems(new CharSequence[] { activity.getString(R.string.tono_llamada),
						activity.getString(R.string.tono_notificacion),
						activity.getString(R.string.tono_alarma) },
						(dialog, which) -> establecer(
								TIPOS[which] == RingtoneManager.TYPE_NOTIFICATION
										? paraNotificacion : sonido,
								TIPOS[which]))
				.show();
	}

	/** Llamar desde onResume: aplica el tono si se acaba de conceder el permiso. */
	public void alVolver() {
		if (tipoPendiente != -1 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
				&& Settings.System.canWrite(activity)) {
			Sonido sonido = sonidoPendiente;
			int tipo = tipoPendiente;
			sonidoPendiente = null;
			tipoPendiente = -1;
			establecer(sonido, tipo);
		}
	}

	/**
	 * Copia el sonido a la carpeta de tonos del sistema (solo la primera vez)
	 * y lo establece como tono del tipo indicado. Necesita el permiso especial
	 * WRITE_SETTINGS; si falta, se pide y se aplica al volver.
	 */
	@RequiresApi(Build.VERSION_CODES.Q)
	public void establecer(final Sonido sonido, final int tipo) {
		if (!Settings.System.canWrite(activity)) {
			sonidoPendiente = sonido;
			tipoPendiente = tipo;
			Toast.makeText(activity, R.string.tono_permiso, Toast.LENGTH_LONG).show();
			Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
					Uri.parse("package:" + activity.getPackageName()));
			activity.startActivity(intent);
			return;
		}

		new Thread(() -> {
			try {
				Uri uri = obtenerUri(sonido);
				RingtoneManager.setActualDefaultRingtoneUri(activity, tipo, uri);

				activity.runOnUiThread(() -> {
					Toast.makeText(activity, R.string.tono_ok, Toast.LENGTH_LONG).show();
					Intersticial.mostrar(activity, () -> {
					});
				});
			} catch (Exception e) {
				activity.runOnUiThread(() -> Toast.makeText(activity,
						R.string.tono_error, Toast.LENGTH_LONG).show());
			}
		}).start();
	}

	/**
	 * Devuelve el tono ya copiado por esta app o lo crea. Así no se acumulan
	 * copias "pollito_pio (1).m4a", "(2)"... cada vez que se pulsa el botón.
	 */
	@RequiresApi(Build.VERSION_CODES.Q)
	private Uri obtenerUri(Sonido sonido) throws Exception {
		Uri coleccion = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);

		try (Cursor cursor = activity.getContentResolver().query(coleccion,
				new String[] { MediaStore.MediaColumns._ID },
				MediaStore.MediaColumns.DISPLAY_NAME + "=? AND "
						+ MediaStore.MediaColumns.RELATIVE_PATH + "=?",
				new String[] { sonido.fichero, Environment.DIRECTORY_RINGTONES + "/" },
				null)) {
			if (cursor != null && cursor.moveToFirst()) {
				return ContentUris.withAppendedId(coleccion, cursor.getLong(0));
			}
		}

		// Visible en los tres selectores del sistema (llamada, notificación, alarma)
		ContentValues valores = new ContentValues();
		valores.put(MediaStore.MediaColumns.DISPLAY_NAME, sonido.fichero);
		valores.put(MediaStore.MediaColumns.MIME_TYPE, "audio/mp4");
		valores.put(MediaStore.MediaColumns.TITLE, sonido.titulo);
		valores.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_RINGTONES);
		valores.put(MediaStore.Audio.Media.IS_RINGTONE, true);
		valores.put(MediaStore.Audio.Media.IS_NOTIFICATION, true);
		valores.put(MediaStore.Audio.Media.IS_ALARM, true);

		Uri uri = activity.getContentResolver().insert(coleccion, valores);
		try (InputStream in = activity.getResources().openRawResource(sonido.raw);
				OutputStream out = activity.getContentResolver().openOutputStream(uri)) {
			copiar(in, out);
		}
		return uri;
	}

	/**
	 * Comparte el sonido como fichero de audio (WhatsApp, Telegram...).
	 * Se copia a la caché y se expone con el FileProvider de la app.
	 */
	public void compartir(final Sonido sonido) {
		new Thread(() -> {
			try {
				File carpeta = new File(activity.getCacheDir(), "sonidos");
				carpeta.mkdirs();
				File fichero = new File(carpeta, sonido.fichero);
				try (InputStream in = activity.getResources().openRawResource(sonido.raw);
						OutputStream out = new FileOutputStream(fichero)) {
					copiar(in, out);
				}
				Uri uri = FileProvider.getUriForFile(activity,
						activity.getPackageName() + ".archivos", fichero);

				final Intent intent = new Intent(Intent.ACTION_SEND);
				intent.setType("audio/mp4");
				intent.putExtra(Intent.EXTRA_STREAM, uri);
				intent.putExtra(Intent.EXTRA_TEXT, activity.getString(R.string.compartir_texto)
						+ "\nhttps://play.google.com/store/apps/details?id=" + activity.getPackageName()
						+ "&referrer=utm_source%3Dshare_sonido%26utm_medium%3Dapp");
				intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

				activity.runOnUiThread(() -> activity.startActivity(Intent.createChooser(
						intent, activity.getString(R.string.compartir_con))));
			} catch (Exception e) {
				activity.runOnUiThread(() -> Toast.makeText(activity,
						R.string.compartir_error, Toast.LENGTH_LONG).show());
			}
		}).start();
	}

	private static void copiar(InputStream in, OutputStream out) throws Exception {
		byte[] buffer = new byte[8192];
		int leidos;
		while ((leidos = in.read(buffer)) > 0) {
			out.write(buffer, 0, leidos);
		}
	}
}
