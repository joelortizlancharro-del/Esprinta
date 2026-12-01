package com.example.jocpernens;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class VestirActivity extends AppCompatActivity {

    String estacion;
    ImageView imgCuerpo;
    TextView btnNena, btnNen;

    // zonas del cuerpo y la ropa que se puede poner en cada una
    ImageView[] zonas = new ImageView[6];
    int[][] ropa = {
            {R.drawable.foto_gorro, R.drawable.foto_gorra},          // cabeza
            {R.drawable.foto_gafas},                                 // ojos
            {R.drawable.foto_bufanda},                               // cuello
            {R.drawable.foto_abrigo, R.drawable.foto_impermeable},   // tronco
            {R.drawable.foto_guantes},                               // manos
            {R.drawable.foto_botas, R.drawable.foto_sandalias}       // pies
    };
    // -1 quiere decir que la zona esta vacia
    int[] puesta = {-1, -1, -1, -1, -1, -1};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vestir);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        estacion = getIntent().getStringExtra("estacion");
        Cabecera.poner(this, estacion, getString(R.string.vesteix_cos));

        imgCuerpo = findViewById(R.id.imgCuerpo);
        btnNena = findViewById(R.id.btnNena);
        btnNen = findViewById(R.id.btnNen);

        zonas[0] = findViewById(R.id.zonaCabeza);
        zonas[1] = findViewById(R.id.zonaOjos);
        zonas[2] = findViewById(R.id.zonaCuello);
        zonas[3] = findViewById(R.id.zonaTronco);
        zonas[4] = findViewById(R.id.zonaManos);
        zonas[5] = findViewById(R.id.zonaPies);

        for (int i = 0; i < zonas.length; i++) {
            int zona = i;
            zonas[i].setClipToOutline(true);
            zonas[i].setOnClickListener(v -> cambiarRopa(zona));
        }

        btnNena.setOnClickListener(v -> elegir(true));
        btnNen.setOnClickListener(v -> elegir(false));

        // guarda una imagen del cuerpo vestido
        findViewById(R.id.btnDesar).setOnClickListener(v -> {
            if (Archivos.guardarImagen(this, findViewById(R.id.zonaCuerpo), "vestir")) {
                Archivos.marcarHecha(this, estacion, "VESTIR");
                Sonidos.efecto(this, R.raw.sonido_bien);
                Toast.makeText(this, R.string.imatge_desada, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // cada vez que se toca pasa a la siguiente prenda, y despues de la ultima se queda vacia
    private void cambiarRopa(int zona) {
        puesta[zona]++;
        if (puesta[zona] >= ropa[zona].length) {
            puesta[zona] = -1;
        }

        if (puesta[zona] == -1) {
            zonas[zona].setImageDrawable(null);
            zonas[zona].setBackgroundResource(R.drawable.bg_zona_vacia);
        } else {
            zonas[zona].setImageResource(ropa[zona][puesta[zona]]);
            zonas[zona].setBackgroundResource(R.drawable.bg_pastilla);
        }
    }

    // la elegida se pone en gris oscuro (ni rosa ni azul)
    private void elegir(boolean nena) {
        if (nena) {
            imgCuerpo.setImageResource(R.drawable.cuerpo_nina);
            btnNena.setBackgroundResource(R.drawable.bg_boton_oscuro);
            btnNena.setTextColor(getColor(R.color.blanco));
            btnNen.setBackground(null);
            btnNen.setTextColor(getColor(R.color.texto_oscuro));
        } else {
            imgCuerpo.setImageResource(R.drawable.cuerpo_nino);
            btnNen.setBackgroundResource(R.drawable.bg_boton_oscuro);
            btnNen.setTextColor(getColor(R.color.blanco));
            btnNena.setBackground(null);
            btnNena.setTextColor(getColor(R.color.texto_oscuro));
        }
    }
}
