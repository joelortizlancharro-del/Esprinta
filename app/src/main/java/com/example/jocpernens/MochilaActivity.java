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

// MOTXILLA: el nen mete en la mochila lo que se lleva en esta estacion
public class MochilaActivity extends AppCompatActivity {

    Estacion estacion;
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

        estacion = Estacion.valueOf(getIntent().getStringExtra("estacion"));
        Cabecera.poner(this, estacion, getString(R.string.que_portes));
        dentro = findViewById(R.id.dentroMochila);

        // lo que hay que meter: en el xml cada tarjeta lleva en android:tag
        // las estaciones en las que se usa (ej: "PRIMAVERA TARDOR")
        for (int id : tarjetas) {
            String tag = findViewById(id).getTag().toString();
            if (tag.contains(estacion.name())) {
                correctas.add(id);
            }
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

    // si es correcta la mete o la saca de la mochila, si no avisa del error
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
            Toast.makeText(this, getString(R.string.error_estacio, estacion.articulo), Toast.LENGTH_SHORT).show();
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

    // busca la foto de una tarjeta (tarjetas y fotos van en el mismo orden)
    private int fotoDe(int idTarjeta) {
        for (int i = 0; i < tarjetas.length; i++) {
            if (tarjetas[i] == idTarjeta) return fotos[i];
        }
        return fotos[0];
    }
}
