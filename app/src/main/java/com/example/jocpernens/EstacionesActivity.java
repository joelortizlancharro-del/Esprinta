package com.example.jocpernens;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// pantalla para elegir estacion. Solo salen las que el profe tiene activadas
public class EstacionesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_estaciones);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // en esta pantalla la cabecera es blanca y sin estacion
        findViewById(R.id.cabecera).setBackgroundColor(getColor(R.color.blanco));
        findViewById(R.id.pastillaEstacion).setVisibility(View.GONE);
        findViewById(R.id.btnAtras).setVisibility(View.GONE);
        TextView titulo = findViewById(R.id.txtTitulo);
        titulo.setText(R.string.tria_estacio);

        findViewById(R.id.btnInicio).setOnClickListener(v -> finish());

        // cada tarjeta abre el menu con su estacion
        findViewById(R.id.cardPrimavera).setOnClickListener(v -> abrirMenu(Estacion.PRIMAVERA));
        findViewById(R.id.cardVerano).setOnClickListener(v -> abrirMenu(Estacion.ESTIU));
        findViewById(R.id.cardOtono).setOnClickListener(v -> abrirMenu(Estacion.TARDOR));
        findViewById(R.id.cardInvierno).setOnClickListener(v -> abrirMenu(Estacion.HIVERN));
    }

    // se mira cada vez que se vuelve a la pantalla por si el profe ha cambiado algo
    @Override
    protected void onResume() {
        super.onResume();
        Sonidos.pararFondo();
        SharedPreferences config = getSharedPreferences("config", MODE_PRIVATE);
        mostrar(R.id.cardPrimavera, config.getBoolean(Estacion.PRIMAVERA.name(), true));
        mostrar(R.id.cardVerano, config.getBoolean(Estacion.ESTIU.name(), true));
        mostrar(R.id.cardOtono, config.getBoolean(Estacion.TARDOR.name(), true));
        mostrar(R.id.cardInvierno, config.getBoolean(Estacion.HIVERN.name(), true));
    }

    // esconde la tarjeta si el profe ha quitado la estacion
    private void mostrar(int id, boolean activa) {
        if (activa) {
            findViewById(id).setVisibility(View.VISIBLE);
        } else {
            findViewById(id).setVisibility(View.GONE);
        }
    }

    // abre el menu pasando el nombre de la estacion
    private void abrirMenu(Estacion estacion) {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.putExtra("estacion", estacion.name());
        startActivity(intent);
    }
}
