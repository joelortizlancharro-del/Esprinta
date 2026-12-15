package com.example.jocpernens;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// CANÇONS I DIBUIX: escucha una de las 3 canciones de la estacion
// y mientras dibuja en la pizarra
public class CancionesActivity extends AppCompatActivity {

    Estacion estacion;
    TextView[] canciones = new TextView[3];
    int[] sonidos;
    int colorEstacion;
    Pizarra pizarra;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_canciones);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        estacion = Estacion.valueOf(getIntent().getStringExtra("estacion"));
        Cabecera.poner(this, estacion, getString(R.string.escolta_dibuixa));

        canciones[0] = findViewById(R.id.btnCancion1);
        canciones[1] = findViewById(R.id.btnCancion2);
        canciones[2] = findViewById(R.id.btnCancion3);

        // las canciones cambian segun la estacion
        String[] titulos = estacion.titulosCanciones;
        sonidos = estacion.canciones;
        colorEstacion = estacion.color;

        for (int i = 0; i < 3; i++) {
            canciones[i].setText(titulos[i]);
            int num = i;
            canciones[i].setOnClickListener(v -> elegirCancion(num, titulos[num]));
        }

        // la pizarra va dentro de la zona de dibujo
        pizarra = new Pizarra(this);
        FrameLayout zona = findViewById(R.id.zonaDibujo);
        zona.addView(pizarra, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        findViewById(R.id.txtDibuja).setVisibility(View.GONE);

        // cada circulo cambia el color del pincel
        int[] colores = {R.id.color0, R.id.color1, R.id.color2, R.id.color3,
                R.id.color4, R.id.color5, R.id.color6, R.id.color7,
                R.id.color8, R.id.color9, R.id.color10, R.id.color11};
        for (int id : colores) {
            findViewById(id).setOnClickListener(v ->
                    pizarra.setColor(v.getBackgroundTintList().getDefaultColor()));
        }

        // pinzells de tres gruixos, goma, desfer y borrar todo
        findViewById(R.id.grosor1).setOnClickListener(v -> pizarra.setGrosor(8));
        findViewById(R.id.grosor2).setOnClickListener(v -> pizarra.setGrosor(18));
        findViewById(R.id.grosor3).setOnClickListener(v -> pizarra.setGrosor(36));
        // formas: pincel normal, linea, circulo y cuadrado
        findViewById(R.id.btnPincel).setOnClickListener(v -> pizarra.setForma("PINCEL"));
        findViewById(R.id.btnLinea).setOnClickListener(v -> pizarra.setForma("LINEA"));
        findViewById(R.id.btnCirculo).setOnClickListener(v -> pizarra.setForma("CIRCULO"));
        findViewById(R.id.btnCuadrado).setOnClickListener(v -> pizarra.setForma("CUADRADO"));
        findViewById(R.id.btnGoma).setOnClickListener(v -> pizarra.setGoma());
        findViewById(R.id.btnDesfer).setOnClickListener(v -> pizarra.deshacer());
        findViewById(R.id.btnEsborrar).setOnClickListener(v -> pizarra.borrarTodo());

        // guarda el dibujo en un fichero png
        findViewById(R.id.btnDesar).setOnClickListener(v -> {
            if (pizarra.estaVacia()) {
                Toast.makeText(this, R.string.falta_algo, Toast.LENGTH_SHORT).show();
            } else if (Archivos.guardarImagen(this, pizarra, "dibujo")) {
                Archivos.marcarHecha(this, estacion, "CANCIONES");
                Sonidos.efecto(this, R.raw.sonido_bien);
                Toast.makeText(this, R.string.imatge_desada, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // la cancion elegida se pinta del color de la estacion y suena
    private void elegirCancion(int num, String titulo) {
        for (View c : canciones) {
            c.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.gris_foto)));
        }
        canciones[num].setBackgroundTintList(ColorStateList.valueOf(getColor(colorEstacion)));
        Sonidos.ponerCancion(this, sonidos[num]);
        Toast.makeText(this, getString(R.string.sonant, titulo), Toast.LENGTH_SHORT).show();
    }

    // si se sale de la pantalla la cancion se para
    @Override
    protected void onPause() {
        super.onPause();
        Sonidos.pararCancion();
    }
}
