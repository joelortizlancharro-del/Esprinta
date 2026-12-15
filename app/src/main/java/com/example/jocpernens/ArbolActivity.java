package com.example.jocpernens;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// L'ARBRE: el nen toca lo que tiene el arbol en esta estacion
// (flores, hojas verdes, hojas marrones o nieve) y el arbol se decora
public class ArbolActivity extends AppCompatActivity {

    Estacion estacion;
    boolean decorado = false;
    LinearLayout decoracion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_arbol);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        estacion = Estacion.valueOf(getIntent().getStringExtra("estacion"));
        Cabecera.poner(this, estacion, getString(R.string.decora_arbre));
        decoracion = findViewById(R.id.decoracionArbol);

        // cada tarjeta lleva en el xml (android:tag) la estacion a la que pertenece
        findViewById(R.id.tarjetaFlores).setOnClickListener(v -> tocar(v));
        findViewById(R.id.tarjetaHojasVerdes).setOnClickListener(v -> tocar(v));
        findViewById(R.id.tarjetaHojasMarrones).setOnClickListener(v -> tocar(v));
        findViewById(R.id.tarjetaNieve).setOnClickListener(v -> tocar(v));

        findViewById(R.id.btnFet).setOnClickListener(v -> {
            if (decorado) {
                // se guarda en el fichero que esta actividad ya esta hecha
                Archivos.marcarHecha(this, estacion, "ARBOL");
                startActivity(new Intent(this, FelicitacionActivity.class));
            } else {
                Toast.makeText(this, R.string.falta_algo, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // mira si la tarjeta tocada es la de esta estacion
    private void tocar(View tarjeta) {
        if (tarjeta.getTag().equals(estacion.name())) {
            decorado = !decorado;
            if (decorado) {
                tarjeta.setBackgroundResource(R.drawable.bg_tarjeta_bien);
                ponerDecoracion();
                Sonidos.efecto(this, R.raw.sonido_bien);
                Toast.makeText(this, R.string.molt_be, Toast.LENGTH_SHORT).show();
            } else {
                tarjeta.setBackgroundResource(R.drawable.bg_tarjeta);
                decoracion.removeAllViews();
            }
        } else {
            tarjeta.setBackgroundResource(R.drawable.bg_tarjeta_mal);
            Sonidos.efecto(this, R.raw.sonido_mal);
            Toast.makeText(this, getString(R.string.error_estacio, estacion.articulo), Toast.LENGTH_SHORT).show();
            new Handler(Looper.getMainLooper()).postDelayed(() ->
                    tarjeta.setBackgroundResource(R.drawable.bg_tarjeta), 1200);
        }
    }

    // pone 3 fotos encima de la copa del arbol
    private void ponerDecoracion() {
        int tam = (int) (50 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < 3; i++) {
            ImageView img = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(tam, tam);
            params.setMargins(4, 4, 4, 4);
            img.setLayoutParams(params);
            img.setImageResource(estacion.fotoArbol);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            img.setBackgroundResource(R.drawable.bg_circulo);
            img.setClipToOutline(true);
            decoracion.addView(img);
        }
    }
}
