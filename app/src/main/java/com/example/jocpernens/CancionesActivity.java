package com.example.jocpernens;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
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
    TextView txtDibuja;
    int colorEstacion;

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
        txtDibuja = findViewById(R.id.txtDibuja);

        canciones[0] = findViewById(R.id.btnCancion1);
        canciones[1] = findViewById(R.id.btnCancion2);
        canciones[2] = findViewById(R.id.btnCancion3);

        // las canciones cambian segun la estacion
        String[] titulos;
        if (estacion.equals("PRIMAVERA")) {
            titulos = new String[]{"LA PRIMAVERA JA ÉS AQUÍ", "FLORS I PAPALLONES", "PLOU I FA SOL"};
            colorEstacion = R.color.estacion_primavera;
        } else if (estacion.equals("ESTIU")) {
            titulos = new String[]{"CANÇÓ DEL SOL", "A LA PLATJA", "GELATS I MAR"};
            colorEstacion = R.color.estacion_verano;
        } else if (estacion.equals("TARDOR")) {
            titulos = new String[]{"LA CASTANYERA", "FULLES QUE CAUEN", "BOLETS AL BOSC"};
            colorEstacion = R.color.estacion_otono;
        } else {
            titulos = new String[]{"NEU, NEU", "FA FRED", "EL NINOT DE NEU"};
            colorEstacion = R.color.estacion_invierno;
        }

        for (int i = 0; i < 3; i++) {
            canciones[i].setText(titulos[i]);
            String titulo = titulos[i];
            canciones[i].setOnClickListener(v -> elegirCancion((TextView) v, titulo));
        }

        // de momento al tocar un color solo cambia el color del texto
        int[] colores = {R.id.color0, R.id.color1, R.id.color2, R.id.color3,
                R.id.color4, R.id.color5, R.id.color6, R.id.color7};
        for (int id : colores) {
            findViewById(id).setOnClickListener(v -> txtDibuja.setTextColor(v.getBackgroundTintList()));
        }

        findViewById(R.id.btnDesar).setOnClickListener(v ->
                Toast.makeText(this, R.string.imatge_desada, Toast.LENGTH_SHORT).show());
    }

    // la cancion elegida se pinta del color de la estacion
    private void elegirCancion(TextView elegida, String titulo) {
        for (View c : canciones) {
            c.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.gris_foto)));
        }
        elegida.setBackgroundTintList(ColorStateList.valueOf(getColor(colorEstacion)));
        Toast.makeText(this, getString(R.string.sonant, titulo), Toast.LENGTH_SHORT).show();
    }
}
