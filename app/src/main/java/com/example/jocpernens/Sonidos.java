package com.example.jocpernens;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;

// todos los sonidos de la app: aciertos, fallos, musica de fondo y canciones
public class Sonidos {

    static MediaPlayer fondo;
    static int fondoActual = 0;
    static MediaPlayer cancion;

    // sonido corto de acierto o fallo
    public static void efecto(Context c, int sonido) {
        MediaPlayer mp = MediaPlayer.create(c, sonido);
        mp.setVolume(volumen(c), volumen(c));
        mp.setOnCompletionListener(m -> m.release());
        mp.start();
    }

    // musica de fondo de la estacion, se repite todo el rato
    public static void empezarFondo(Context c, int musica) {
        if (!musicaActiva(c)) {
            pararFondo();
            return;
        }
        if (fondo != null && fondoActual == musica) return;
        pararFondo();
        fondo = MediaPlayer.create(c, musica);
        fondo.setLooping(true);
        fondo.setVolume(volumen(c), volumen(c));
        fondo.start();
        fondoActual = musica;
    }

    // para la musica de fondo (al volver al inicio)
    public static void pararFondo() {
        if (fondo != null) {
            fondo.stop();
            fondo.release();
            fondo = null;
            fondoActual = 0;
        }
    }

    // cancion de la pantalla de canciones (para la musica de fondo mientras suena)
    public static void ponerCancion(Context c, int sonido) {
        pararFondo();
        pararCancion();
        cancion = MediaPlayer.create(c, sonido);
        cancion.setVolume(volumen(c), volumen(c));
        cancion.start();
    }

    // para la cancion que suena
    public static void pararCancion() {
        if (cancion != null) {
            cancion.stop();
            cancion.release();
            cancion = null;
        }
    }

    // el boton de la musica y el volumen se guardan en la config
    public static boolean musicaActiva(Context c) {
        return c.getSharedPreferences("config", Context.MODE_PRIVATE).getBoolean("MUSICA", true);
    }

    // boton de la nota: activa o quita la musica y lo guarda
    public static void cambiarMusica(Context c) {
        SharedPreferences config = c.getSharedPreferences("config", Context.MODE_PRIVATE);
        config.edit().putBoolean("MUSICA", !musicaActiva(c)).apply();
    }

    // cuando el profe mueve la barra el volumen cambia en el momento
    public static void actualizarVolumen(Context c) {
        if (fondo != null) fondo.setVolume(volumen(c), volumen(c));
        if (cancion != null) cancion.setVolume(volumen(c), volumen(c));
    }

    // el volumen guardado (0 a 10) pasado a 0.0 - 1.0 para el MediaPlayer
    static float volumen(Context c) {
        int v = c.getSharedPreferences("config", Context.MODE_PRIVATE).getInt("VOLUMEN", 10);
        return v / 10f;
    }
}
