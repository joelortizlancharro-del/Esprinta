package com.example.jocpernens;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// menu de una estacion con las 5 actividades.
// las que ya estan hechas salen con el borde verde
public class MenuActivity extends AppCompatActivity {

    Estacion estacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        estacion = Estacion.valueOf(getIntent().getStringExtra("estacion"));
        Cabecera.poner(this, estacion, getString(R.string.que_vols_fer));
        ponerFotos();

        // cada actividad se abre con un intent y le pasamos la estacion
        findViewById(R.id.actRelaciona).setOnClickListener(v -> abrir(RelacionarActivity.class));
        findViewById(R.id.actVestir).setOnClickListener(v -> abrir(VestirActivity.class));
        findViewById(R.id.actCanciones).setOnClickListener(v -> abrir(CancionesActivity.class));
        findViewById(R.id.actArbol).setOnClickListener(v -> abrir(ArbolActivity.class));
        findViewById(R.id.actMochila).setOnClickListener(v -> abrir(MochilaActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences config = getSharedPreferences("config", MODE_PRIVATE);
        mostrar(R.id.actRelaciona, config.getBoolean("RELACIONA", true));
        mostrar(R.id.actVestir, config.getBoolean("VESTIR", true));
        mostrar(R.id.actCanciones, config.getBoolean("CANCIONES", true));
        mostrar(R.id.actArbol, config.getBoolean("ARBOL", true));
        mostrar(R.id.actMochila, config.getBoolean("MOCHILA", true));

        Sonidos.empezarFondo(this, estacion.musica);

        // las actividades que ya estan hechas salen en verde (se lee del fichero)
        marcar(R.id.actRelaciona, "RELACIONA");
        marcar(R.id.actVestir, "VESTIR");
        marcar(R.id.actCanciones, "CANCIONES");
        marcar(R.id.actArbol, "ARBOL");
        marcar(R.id.actMochila, "MOCHILA");
    }

    // borde verde si la actividad ya esta hecha
    private void marcar(int id, String actividad) {
        if (Archivos.estaHecha(this, estacion, actividad)) {
            findViewById(id).setBackgroundResource(R.drawable.bg_tarjeta_bien);
        } else {
            findViewById(id).setBackgroundResource(R.drawable.bg_tarjeta);
        }
    }

    // esconde la actividad si el profe la ha quitado
    private void mostrar(int id, boolean activa) {
        if (activa) {
            findViewById(id).setVisibility(View.VISIBLE);
        } else {
            findViewById(id).setVisibility(View.GONE);
        }
    }

    // abre una actividad pasando la estacion
    private void abrir(Class<?> pantalla) {
        Intent intent = new Intent(this, pantalla);
        intent.putExtra("estacion", estacion.name());
        startActivity(intent);
    }

    // las fotos del menu cambian segun la estacion
    private void ponerFotos() {
        ImageView imgRelaciona = findViewById(R.id.imgRelaciona);
        ImageView imgArbol = findViewById(R.id.imgArbol);
        ImageView imgMochila = findViewById(R.id.imgMochila);

        imgRelaciona.setImageResource(estacion.fotoPaisaje);
        imgArbol.setImageResource(estacion.fotoArbol);
        imgMochila.setImageResource(estacion.fotoMochila);
    }
}
