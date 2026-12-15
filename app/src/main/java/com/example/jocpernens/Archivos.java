package com.example.jocpernens;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;

// guarda en ficheros de la app los dibujos, las imagenes y el progreso
public class Archivos {

    static final String PROGRESO = "progreso.txt";

    // hace una foto de una vista (el dibujo o el cuerpo vestido) y la guarda en png
    public static boolean guardarImagen(Context c, View vista, String nombre) {
        Bitmap imagen = Bitmap.createBitmap(vista.getWidth(), vista.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(imagen);
        canvas.drawColor(Color.WHITE);
        vista.draw(canvas);
        try {
            FileOutputStream fos = c.openFileOutput(nombre + "_" + System.currentTimeMillis() + ".png", Context.MODE_PRIVATE);
            imagen.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // todos los png guardados, el mas nuevo primero
    public static File[] imagenesGuardadas(Context c) {
        File[] archivos = c.getFilesDir().listFiles((dir, nombre) -> nombre.endsWith(".png"));
        if (archivos == null) return new File[0];
        Arrays.sort(archivos, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        return archivos;
    }

    // apunta que una actividad de una estacion esta hecha (ej: ESTIU-MOCHILA)
    public static void marcarHecha(Context c, Estacion estacion, String actividad) {
        String linea = estacion.name() + "-" + actividad;
        if (leerProgreso(c).contains(linea)) return;
        try {
            FileOutputStream fos = c.openFileOutput(PROGRESO, Context.MODE_APPEND);
            fos.write((linea + "\n").getBytes());
            fos.close();
        } catch (IOException e) {
            // si falla no pasa nada, solo no se guarda
        }
    }

    // true si esa actividad de esa estacion ya se ha hecho
    public static boolean estaHecha(Context c, Estacion estacion, String actividad) {
        return leerProgreso(c).contains(estacion.name() + "-" + actividad);
    }

    // cuantas actividades de una estacion estan hechas (de 0 a 5)
    public static int contarHechas(Context c, Estacion estacion) {
        // se cuentan las actividades, no las lineas, por si alguna esta repetida
        String[] actividades = {"RELACIONA", "VESTIR", "CANCIONES", "ARBOL", "MOCHILA"};
        int hechas = 0;
        for (String actividad : actividades) {
            if (estaHecha(c, estacion, actividad)) hechas++;
        }
        return hechas;
    }

    // guarda como esta una actividad a medias, para seguir donde se dejo
    // (un fichero por estacion y actividad, ej: partida_HIVERN_VESTIR.txt)
    public static void guardarPartida(Context c, Estacion estacion, String actividad, String datos) {
        try {
            FileOutputStream fos = c.openFileOutput(nombrePartida(estacion, actividad), Context.MODE_PRIVATE);
            fos.write(datos.getBytes());
            fos.close();
        } catch (IOException e) {
            // si falla solo se pierde la partida a medias
        }
    }

    // devuelve lo guardado o null si no habia partida
    public static String leerPartida(Context c, Estacion estacion, String actividad) {
        try {
            FileInputStream fis = c.openFileInput(nombrePartida(estacion, actividad));
            BufferedReader br = new BufferedReader(new InputStreamReader(fis));
            String datos = br.readLine();
            br.close();
            return datos;
        } catch (IOException e) {
            return null;
        }
    }

    // nombre del fichero de la partida, ej: partida_HIVERN_VESTIR.txt
    private static String nombrePartida(Estacion estacion, String actividad) {
        return "partida_" + estacion.name() + "_" + actividad + ".txt";
    }

    // el profe empieza de cero: borra el progreso y las partidas a medias
    // (los dibujos no, esos se quedan)
    public static void borrarProgreso(Context c) {
        c.deleteFile(PROGRESO);
        for (String nombre : c.fileList()) {
            if (nombre.startsWith("partida_")) c.deleteFile(nombre);
        }
    }

    // lee todas las lineas de progreso.txt (si no existe, lista vacia)
    static ArrayList<String> leerProgreso(Context c) {
        ArrayList<String> lineas = new ArrayList<>();
        try {
            FileInputStream fis = c.openFileInput(PROGRESO);
            BufferedReader br = new BufferedReader(new InputStreamReader(fis));
            String linea;
            while ((linea = br.readLine()) != null) {
                lineas.add(linea);
            }
            br.close();
        } catch (IOException e) {
            // la primera vez el fichero no existe todavia
        }
        return lineas;
    }
}
