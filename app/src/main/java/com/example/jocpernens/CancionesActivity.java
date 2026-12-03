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

public class CancionesActivity extends AppCompatActivity {

    String estacion;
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

        estacion = getIntent().getStringExtra("estacion");
        Cabecera.poner(this, estacion, getString(R.string.escolta_dibuixa));

        canciones[0] = findViewById(R.id.btnCancion1);
        canciones[1] = findViewById(R.id.btnCancion2);
        canciones[2] = findViewById(R.id.btnCancion3);

        // las canciones cambian segun la estacion
        String[] titulos;
        if (estacion.equals("PRIMAVERA")) {
            titulos = new String[]{"LA PRIMAVERA JA ÉS AQUÍ", "FLORS I PAPALLONES", "PLOU I FA SOL"};
            sonidos = new int[]{R.raw.cancion_primavera_1, R.raw.cancion_primavera_2, R.raw.cancion_primavera_3};
            colorEstacion = R.color.estacion_primavera;
        } else if (estacion.equals("ESTIU")) {
            titulos = new String[]{"CANÇÓ DEL SOL", "A LA PLATJA", "GELATS I MAR"};
            sonidos = new int[]{R.raw.cancion_estiu_1, R.raw.cancion_estiu_2, R.raw.cancion_estiu_3};
            colorEstacion = R.color.estacion_verano;
        } else if (estacion.equals("TARDOR")) {
            titulos = new String[]{"LA CASTANYERA", "FULLES QUE CAUEN", "BOLETS AL BOSC"};
            sonidos = new int[]{R.raw.cancion_tardor_1, R.raw.cancion_tardor_2, R.raw.cancion_tardor_3};
            colorEstacion = R.color.estacion_otono;
        } else {
            titulos = new String[]{"NEU, NEU", "FA FRED", "EL NINOT DE NEU"};
            sonidos = new int[]{R.raw.cancion_hivern_1, R.raw.cancion_hivern_2, R.raw.cancion_hivern_3};
            colorEstacion = R.color.estacion_invierno;
        }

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
