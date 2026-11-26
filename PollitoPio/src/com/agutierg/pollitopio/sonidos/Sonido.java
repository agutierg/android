package com.agutierg.pollitopio.sonidos;

/** Un audio de la app que se puede poner de tono o compartir. */
public final class Sonido {

	/** Nombre del fichero en la carpeta Ringtones (y al compartirlo). */
	public final String fichero;
	/** Recurso en res/raw. */
	public final int raw;
	/** Título con el que aparece en el selector de tonos del sistema. */
	public final String titulo;

	public Sonido(String fichero, int raw, String titulo) {
		this.fichero = fichero;
		this.raw = raw;
		this.titulo = titulo;
	}
}
