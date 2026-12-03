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

    public static void poner(AppCompatActivity pantalla, String estacion, String titulo) {
        int color, fondo, icono, nombre, musica;

        if (estacion.equals("PRIMAVERA")) {
            color = R.color.estacion_primavera;
            fondo = R.color.fondo_primavera;
            icono = R.drawable.ic_primavera;
            nombre = R.string.primavera;
            musica = R.raw.musica_primavera;
        } else if (estacion.equals("ESTIU")) {
            color = R.color.estacion_verano;
            fondo = R.color.fondo_verano;
            icono = R.drawable.ic_verano;
            nombre = R.string.estiu;
            musica = R.raw.musica_estiu;
        } else if (estacion.equals("TARDOR")) {
            color = R.color.estacion_otono;
            fondo = R.color.fondo_otono;
            icono = R.drawable.ic_otono;
            nombre = R.string.tardor;
            musica = R.raw.musica_tardor;
        } else {
            color = R.color.estacion_invierno;
            fondo = R.color.fondo_invierno;
            icono = R.drawable.ic_invierno;
            nombre = R.string.hivern;
            musica = R.raw.musica_hivern;
        }

        // los botones de volumen de la tablet suben la musica del juego
        pantalla.setVolumeControlStream(AudioManager.STREAM_MUSIC);

        pantalla.findViewById(R.id.cabecera).setBackgroundColor(pantalla.getColor(color));
        pantalla.findViewById(R.id.main).setBackgroundColor(pantalla.getColor(fondo));

        ImageView imgEstacion = pantalla.findViewById(R.id.imgEstacion);
        imgEstacion.setImageResource(icono);
        imgEstacion.setBackgroundTintList(ColorStateList.valueOf(pantalla.getColor(color)));
        TextView txtEstacion = pantalla.findViewById(R.id.txtEstacion);
        txtEstacion.setText(nombre);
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
                Sonidos.empezarFondo(pantalla, musica);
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

    // la musica de fondo de cada estacion
    public static int musica(String estacion) {
        if (estacion.equals("PRIMAVERA")) return R.raw.musica_primavera;
        if (estacion.equals("ESTIU")) return R.raw.musica_estiu;
        if (estacion.equals("TARDOR")) return R.raw.musica_tardor;
        return R.raw.musica_hivern;
    }

    // ventana que explica como se juega
    public static void ayuda(AppCompatActivity pantalla) {
        new AlertDialog.Builder(pantalla)
                .setTitle(R.string.ayuda_titulo)
                .setMessage(R.string.ayuda_texto)
                .setPositiveButton(R.string.dacord, null)
                .show();
    }

    // LA PRIMAVERA, L'ESTIU... para los titulos y los errores
    public static String articulo(String estacion) {
        if (estacion.equals("PRIMAVERA")) return "LA PRIMAVERA";
        if (estacion.equals("ESTIU")) return "L'ESTIU";
        if (estacion.equals("TARDOR")) return "LA TARDOR";
        return "L'HIVERN";
    }
}
