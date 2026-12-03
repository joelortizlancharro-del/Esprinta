package com.example.jocpernens;

import android.os.Bundle;
import android.view.DragEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.GridLayout;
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

    // zonas del cuerpo: 0 cabeza, 1 ojos, 2 cuello, 3 tronco, 4 manos, 5 pies
    ImageView[] zonas = new ImageView[6];

    // la ropa del armario y a que zona va cada prenda
    int[] ropa = {R.drawable.foto_gorro, R.drawable.foto_gorra, R.drawable.foto_gafas,
            R.drawable.foto_bufanda, R.drawable.foto_abrigo, R.drawable.foto_impermeable,
            R.drawable.foto_guantes, R.drawable.foto_botas, R.drawable.foto_sandalias};
    int[] zonaDeRopa = {0, 0, 1, 2, 3, 3, 4, 5, 5};
    // las fotos del armario y que prenda hay puesta en cada zona (-1 = nada)
    ImageView[] fotos = new ImageView[9];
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

        // cada zona recibe la ropa que le sueltan encima, y si la tocas se quita
        for (int i = 0; i < zonas.length; i++) {
            int zona = i;
            zonas[i].setClipToOutline(true);
            zonas[i].setOnDragListener((v, event) -> soltar(zona, event));
            zonas[i].setOnClickListener(v -> quitar(zona));
        }

        ponerArmario();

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

    // mete las fotos de la ropa a los dos lados del cuerpo y hace que se puedan arrastrar
    private void ponerArmario() {
        GridLayout izquierda = findViewById(R.id.armario);
        GridLayout derecha = findViewById(R.id.armario2);
        int tam = (int) (115 * getResources().getDisplayMetrics().density);
        int margen = (int) (5 * getResources().getDisplayMetrics().density);

        for (int i = 0; i < ropa.length; i++) {
            int prenda = i;
            ImageView foto = new ImageView(this);
            fotos[i] = foto;
            foto.setImageResource(ropa[i]);
            foto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            foto.setBackgroundResource(R.drawable.bg_foto);
            foto.setClipToOutline(true);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = tam;
            params.height = tam;
            params.setMargins(margen, margen, margen, margen);
            foto.setLayoutParams(params);

            // al poner el dedo empieza a arrastrar, y la prenda viaja con el dedo
            foto.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    v.startDragAndDrop(null, new View.DragShadowBuilder(v), prenda, 0);
                    return true;
                }
                return false;
            });
            // las 4 primeras a la izquierda y el resto a la derecha
            if (i < 4) {
                izquierda.addView(foto);
            } else {
                derecha.addView(foto);
            }
        }
    }

    // cuando sueltan una prenda encima de una zona
    private boolean soltar(int zona, DragEvent event) {
        if (event.getAction() == DragEvent.ACTION_DROP) {
            int prenda = (int) event.getLocalState();
            if (zonaDeRopa[prenda] == zona) {
                // si ya habia otra prenda, vuelve al armario
                if (puesta[zona] != -1) {
                    fotos[puesta[zona]].setVisibility(View.VISIBLE);
                }
                zonas[zona].setImageResource(ropa[prenda]);
                zonas[zona].setBackgroundResource(R.drawable.bg_pastilla);
                puesta[zona] = prenda;
                // la foto desaparece del armario porque ya esta puesta
                fotos[prenda].setVisibility(View.INVISIBLE);
                Sonidos.efecto(this, R.raw.sonido_bien);
            } else {
                Sonidos.efecto(this, R.raw.sonido_mal);
                Toast.makeText(this, R.string.aqui_no, Toast.LENGTH_SHORT).show();
            }
        }
        // true para que siga recibiendo el arrastre
        return true;
    }

    // al quitarla del cuerpo vuelve a salir en el armario
    private void quitar(int zona) {
        if (puesta[zona] != -1) {
            fotos[puesta[zona]].setVisibility(View.VISIBLE);
            puesta[zona] = -1;
        }
        zonas[zona].setImageDrawable(null);
        zonas[zona].setBackgroundResource(R.drawable.bg_zona_vacia);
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
