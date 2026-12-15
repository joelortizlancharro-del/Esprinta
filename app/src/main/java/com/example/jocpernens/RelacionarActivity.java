package com.example.jocpernens;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// RELACIONA: sale el simbolo de la estacion y el nen toca el paisaje que va
public class RelacionarActivity extends AppCompatActivity {

    Estacion estacion;
    boolean acertado = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_relacionar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        estacion = Estacion.valueOf(getIntent().getStringExtra("estacion"));
        Cabecera.poner(this, estacion, getString(R.string.on_es, estacion.articulo));

        // el simbolo grande y el paisaje que toca
        ImageView simbolo = findViewById(R.id.imgSimbolo);
        simbolo.setImageResource(estacion.icono);
        simbolo.setBackgroundTintList(ColorStateList.valueOf(getColor(estacion.color)));

        // cada tarjeta lleva en el xml (android:tag) la estacion a la que pertenece
        findViewById(R.id.tarjetaPlaya).setOnClickListener(v -> tocar(v));
        findViewById(R.id.tarjetaJardin).setOnClickListener(v -> tocar(v));
        findViewById(R.id.tarjetaBosque).setOnClickListener(v -> tocar(v));
        findViewById(R.id.tarjetaMontana).setOnClickListener(v -> tocar(v));

        findViewById(R.id.btnFet).setOnClickListener(v -> {
            if (acertado) {
                // se guarda en el fichero que esta actividad ya esta hecha
                Archivos.marcarHecha(this, estacion, "RELACIONA");
                startActivity(new Intent(this, FelicitacionActivity.class));
            } else {
                Toast.makeText(this, R.string.falta_algo, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // mira si el paisaje tocado es el de esta estacion
    private void tocar(View tarjeta) {
        if (tarjeta.getTag().equals(estacion.name())) {
            // si ya estaba puesta la quita, asi se puede corregir
            acertado = !acertado;
            if (acertado) {
                tarjeta.setBackgroundResource(R.drawable.bg_tarjeta_bien);
                Sonidos.efecto(this, R.raw.sonido_bien);
                Toast.makeText(this, R.string.molt_be, Toast.LENGTH_SHORT).show();
            } else {
                tarjeta.setBackgroundResource(R.drawable.bg_tarjeta);
            }
        } else {
            tarjeta.setBackgroundResource(R.drawable.bg_tarjeta_mal);
            Sonidos.efecto(this, R.raw.sonido_mal);
            Toast.makeText(this, getString(R.string.error_estacio, estacion.articulo), Toast.LENGTH_SHORT).show();
            // al segundo vuelve a estar normal
            new Handler(Looper.getMainLooper()).postDelayed(() ->
                    tarjeta.setBackgroundResource(R.drawable.bg_tarjeta), 1200);
        }
    }
}
