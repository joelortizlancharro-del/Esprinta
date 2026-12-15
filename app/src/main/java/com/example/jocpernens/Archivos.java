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

    public static boolean estaHecha(Context c, Estacion estacion, String actividad) {
        return leerProgreso(c).contains(estacion.name() + "-" + actividad);
    }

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
