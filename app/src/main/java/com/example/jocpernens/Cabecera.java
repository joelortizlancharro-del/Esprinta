package com.example.jocpernens;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.media.AudioManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

// la cabecera es igual en todas las pantallas de juego, asi no repetimos el codigo
public class Cabecera {

    /**
     * Pone la cabecera de una pantalla de juego: colores de la estacion,
     * titulo y los botones de inicio, atras, ayuda, musica y altavoz.
     */
    public static void poner(AppCompatActivity pantalla, Estacion estacion, String titulo) {
        pantalla.findViewById(R.id.cabecera).setBackgroundColor(pantalla.getColor(estacion.color));
        pantalla.findViewById(R.id.main).setBackgroundColor(pantalla.getColor(estacion.fondo));

        ImageView imgEstacion = pantalla.findViewById(R.id.imgEstacion);
        imgEstacion.setImageResource(estacion.icono);
        imgEstacion.setBackgroundTintList(ColorStateList.valueOf(pantalla.getColor(estacion.color)));
        TextView txtEstacion = pantalla.findViewById(R.id.txtEstacion);
        txtEstacion.setText(estacion.nombre);
        TextView txtTitulo = pantalla.findViewById(R.id.txtTitulo);
        txtTitulo.setText(titulo);

        // casa: al inicio cerrando las pantallas de en medio
        pantalla.findViewById(R.id.btnInicio).setOnClickListener(v -> {
            Intent intent = new Intent(pantalla, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            pantalla.startActivity(intent);
        });
        // flecha: pantalla anterior
        pantalla.findViewById(R.id.btnAtras).setOnClickListener(v -> pantalla.finish());
        pantalla.findViewById(R.id.btnAyuda).setOnClickListener(v -> ayuda(pantalla));

        // boton musica: la quita o la vuelve a poner
        ImageView btnMusica = pantalla.findViewById(R.id.btnMusica);
        btnMusica.setAlpha(Sonidos.musicaActiva(pantalla) ? 1f : 0.4f);
        btnMusica.setOnClickListener(v -> {
            Sonidos.cambiarMusica(pantalla);
            if (Sonidos.musicaActiva(pantalla)) {
                Sonidos.empezarFondo(pantalla, estacion.musica);
                btnMusica.setAlpha(1f);
            } else {
                Sonidos.pararFondo();
                btnMusica.setAlpha(0.4f);
            }
        });

        // boton altavoz: de momento enseña el titulo de la pantalla
        pantalla.findViewById(R.id.btnEscuchar).setOnClickListener(v ->
                Toast.makeText(pantalla, titulo, Toast.LENGTH_LONG).show());
    }

    // ventana que explica como se juega
    public static void ayuda(AppCompatActivity pantalla) {
        new AlertDialog.Builder(pantalla)
                .setTitle(R.string.ayuda_titulo)
                .setMessage(R.string.ayuda_texto)
                .setPositiveButton(R.string.dacord, null)
                .show();
    }
}
