package com.example.jocpernens;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MochilaActivity extends AppCompatActivity {

    String estacion;
    GridLayout dentro;

    // las 9 tarjetas y su foto, en el mismo orden
    int[] tarjetas = {R.id.tarjetaParaguas, R.id.tarjetaImpermeable, R.id.tarjetaGafas,
            R.id.tarjetaCrema, R.id.tarjetaGorra, R.id.tarjetaBotas,
            R.id.tarjetaGuantes, R.id.tarjetaBufanda, R.id.tarjetaGorro};
    int[] fotos = {R.drawable.foto_paraguas, R.drawable.foto_impermeable, R.drawable.foto_gafas,
            R.drawable.foto_crema, R.drawable.foto_gorra, R.drawable.foto_botas,
            R.drawable.foto_guantes, R.drawable.foto_bufanda, R.drawable.foto_gorro};

    ArrayList<Integer> correctas = new ArrayList<>();
    ArrayList<Integer> dentroMochila = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mochila);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        estacion = getIntent().getStringExtra("estacion");
        Cabecera.poner(this, estacion, getString(R.string.que_portes));
        dentro = findViewById(R.id.dentroMochila);

        // lo que hay que meter segun la estacion
        if (estacion.equals("PRIMAVERA")) {
            correctas.add(R.id.tarjetaParaguas);
            correctas.add(R.id.tarjetaImpermeable);
        } else if (estacion.equals("ESTIU")) {
            correctas.add(R.id.tarjetaGafas);
            correctas.add(R.id.tarjetaCrema);
            correctas.add(R.id.tarjetaGorra);
        } else if (estacion.equals("TARDOR")) {
            correctas.add(R.id.tarjetaParaguas);
            correctas.add(R.id.tarjetaBotas);
            correctas.add(R.id.tarjetaImpermeable);
        } else {
            correctas.add(R.id.tarjetaGuantes);
            correctas.add(R.id.tarjetaBufanda);
            correctas.add(R.id.tarjetaGorro);
        }

        for (int id : tarjetas) {
            findViewById(id).setOnClickListener(v -> tocar(v));
        }

        findViewById(R.id.btnFet).setOnClickListener(v -> {
            if (dentroMochila.size() == correctas.size()) {
                // se guarda en el fichero que esta actividad ya esta hecha
                Archivos.marcarHecha(this, estacion, "MOCHILA");
                startActivity(new Intent(this, FelicitacionActivity.class));
            } else {
                Toast.makeText(this, R.string.falta_algo, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void tocar(View tarjeta) {
        int id = tarjeta.getId();
        if (correctas.contains(id)) {
            if (dentroMochila.contains(id)) {
                // si ya estaba dentro lo saca
                dentroMochila.remove(Integer.valueOf(id));
                tarjeta.setBackgroundResource(R.drawable.bg_tarjeta);
            } else {
                dentroMochila.add(id);
                tarjeta.setBackgroundResource(R.drawable.bg_tarjeta_bien);
                Sonidos.efecto(this, R.raw.sonido_bien);
                Toast.makeText(this, R.string.molt_be, Toast.LENGTH_SHORT).show();
            }
            pintarMochila();
        } else {
            tarjeta.setBackgroundResource(R.drawable.bg_tarjeta_mal);
            Sonidos.efecto(this, R.raw.sonido_mal);
            Toast.makeText(this, getString(R.string.error_estacio, Cabecera.articulo(estacion)), Toast.LENGTH_SHORT).show();
            new Handler(Looper.getMainLooper()).postDelayed(() ->
                    tarjeta.setBackgroundResource(R.drawable.bg_tarjeta), 1200);
        }
    }

    // vuelve a poner dentro de la mochila las fotos de lo que se ha metido
    private void pintarMochila() {
        dentro.removeAllViews();
        int tam = (int) (44 * getResources().getDisplayMetrics().density);
        for (int id : dentroMochila) {
            ImageView img = new ImageView(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = tam;
            params.height = tam;
            params.setMargins(4, 4, 4, 4);
            img.setLayoutParams(params);
            img.setImageResource(fotoDe(id));
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            img.setBackgroundResource(R.drawable.bg_circulo);
            img.setClipToOutline(true);
            dentro.addView(img);
        }
    }

    private int fotoDe(int idTarjeta) {
        for (int i = 0; i < tarjetas.length; i++) {
            if (tarjetas[i] == idTarjeta) return fotos[i];
        }
        return fotos[0];
    }
}
