package com.agutierg.pollitopio.vistas;

import java.io.IOException;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.WallpaperManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.agutierg.pollitopio.R;
import com.agutierg.pollitopio.ads.Banner;
import com.agutierg.pollitopio.ads.Intersticial;
import com.google.android.gms.ads.AdView;

public class SetWallpaper extends Activity {

	private LinearLayout llWallpaper;
	private AdView adView;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.layout_wallpaper);

		llWallpaper = (LinearLayout) findViewById(R.id.llWallpaper);

		adView = Banner.cargar(this, llWallpaper);

		Button buttonSetWallpaper = (Button) findViewById(R.id.btnWall);
		ImageView imagePreview = (ImageView) findViewById(R.id.ivWall);
		imagePreview.setImageResource(R.drawable.wall);

		buttonSetWallpaper.setOnClickListener(new Button.OnClickListener() {
			@Override
			public void onClick(View arg0) {
				elegirPantalla();
			}
		});
	}

	/** Pregunta si el fondo va en la pantalla de inicio, en la de bloqueo o en ambas. */
	private void elegirPantalla() {
		final int[] destinos = { WallpaperManager.FLAG_SYSTEM, WallpaperManager.FLAG_LOCK,
				WallpaperManager.FLAG_SYSTEM | WallpaperManager.FLAG_LOCK };
		new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
				.setTitle(R.string.wall_donde)
				.setItems(new CharSequence[] { getString(R.string.wall_inicio),
						getString(R.string.wall_bloqueo), getString(R.string.wall_ambas) },
						(dialog, which) -> aplicarFondo(destinos[which]))
				.show();
	}

	/** Decodificar y aplicar la imagen tarda: se hace fuera del hilo principal. */
	private void aplicarFondo(final int destino) {
		new Thread(() -> {
			boolean ok;
			try {
				WallpaperManager.getInstance(getApplicationContext())
						.setResource(R.drawable.wall, destino);
				ok = true;
			} catch (IOException e) {
				ok = false;
			}
			final boolean aplicado = ok;
			runOnUiThread(() -> {
				Toast.makeText(SetWallpaper.this,
						aplicado ? R.string.wall_ok : R.string.wall_error,
						Toast.LENGTH_LONG).show();
				Intersticial.mostrar(SetWallpaper.this, SetWallpaper.this::finish);
			});
		}).start();
	}

	@Override
	protected void onPause() {
		if (adView != null) {
			adView.pause();
		}
		super.onPause();
	}

	@Override
	protected void onResume() {
		super.onResume();
		if (adView != null) {
			adView.resume();
		}
	}

	@Override
	protected void onDestroy() {
		if (adView != null) {
			adView.destroy();
		}
		super.onDestroy();
	}
}
