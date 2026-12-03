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

    // zonas del cuerpo: cabeza, ojos, cuello, tronco, manos, pies y piernas
    ImageView[] zonas = new ImageView[7];

    // la ropa del armario y a que zona va cada prenda
    int[] ropa = {R.drawable.foto_gorro, R.drawable.foto_gorra, R.drawable.foto_gafas,
            R.drawable.foto_bufanda, R.drawable.foto_abrigo, R.drawable.foto_impermeable,
            R.drawable.foto_guantes, R.drawable.foto_botas, R.drawable.foto_sandalias,
            R.drawable.roba_samarreta, R.drawable.roba_pantalons_curts,
            R.drawable.roba_pantalons_llargs, R.drawable.roba_sabates};
    int[] nombres = {R.string.obj_gorro, R.string.obj_gorra, R.string.obj_gafas,
            R.string.obj_bufanda, R.string.obj_abrigo, R.string.obj_impermeable,
            R.string.obj_guantes, R.string.obj_botas, R.string.obj_sandalias,
            R.string.roba_samarreta, R.string.roba_pantalons_curts,
            R.string.roba_pantalons_llargs, R.string.roba_sabates};
    int[] zonaDeRopa = {0, 0, 1, 2, 3, 3, 4, 5, 5, 3, 6, 6, 5};
    // Varias prendas sirven para más de una estación; no hay una única combinación correcta.
    String[] estacionesDeRopa = {"HIVERN", "PRIMAVERA,ESTIU", "PRIMAVERA,ESTIU", "HIVERN", "HIVERN",
            "PRIMAVERA,TARDOR", "HIVERN", "PRIMAVERA,TARDOR,HIVERN", "ESTIU",
            "PRIMAVERA,ESTIU,TARDOR", "ESTIU", "PRIMAVERA,TARDOR,HIVERN", "PRIMAVERA,TARDOR,HIVERN"};
    // las fotos del armario y que prenda hay puesta en cada zona (-1 = nada)
    ImageView[] fotos = new ImageView[ropa.length];
    int[] puesta = {-1, -1, -1, -1, -1, -1, -1};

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
        zonas[6] = findViewById(R.id.zonaPiernas);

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
            for (int prenda : puesta) {
                if (prenda != -1 && !esDeEstacion(prenda)) {
                    Sonidos.efecto(this, R.raw.sonido_mal);
                    Toast.makeText(this, R.string.revisa_roba_estacio, Toast.LENGTH_LONG).show();
                    return;
                }
            }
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
        izquierda.setColumnCount(2);
        derecha.setColumnCount(2);
        int tam = (int) (115 * getResources().getDisplayMetrics().density);
        int margen = (int) (5 * getResources().getDisplayMetrics().density);

        int visibles = 0;
        for (int i = 0; i < ropa.length; i++) {
            if (!mostrarEnEstacion(i)) continue;
            int prenda = i;
            ImageView foto = new ImageView(this);
            fotos[i] = foto;
            foto.setImageResource(ropa[i]);
            foto.setContentDescription(getString(nombres[i]));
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
            // Repartimos las prendas para mantener las dos columnas de armarios equilibradas.
            if (visibles++ < 4) {
                izquierda.addView(foto);
            } else {
                derecha.addView(foto);
            }
        }
    }

    private boolean mostrarEnEstacion(int prenda) {
        // Cada armario incluye varias prendas adecuadas y otras de contraste.
        if ("PRIMAVERA".equals(estacion)) return (esDeEstacion(prenda) && prenda != 2)
                || prenda == 3 || prenda == 4;
        if ("ESTIU".equals(estacion)) return esDeEstacion(prenda) || prenda == 0 || prenda == 4 || prenda == 11;
        if ("TARDOR".equals(estacion)) return esDeEstacion(prenda) || prenda == 0 || prenda == 8 || prenda == 10;
        if ("HIVERN".equals(estacion)) return prenda == 0 || prenda == 3 || prenda == 4 || prenda == 6
                || prenda == 7 || prenda == 11 || prenda == 8 || prenda == 10;
        return false;
    }

    private boolean esDeEstacion(int prenda) {
        return estacion != null && estacionesDeRopa[prenda].contains(estacion);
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
                boolean correcta = esDeEstacion(prenda);
                zonas[zona].setBackgroundResource(correcta ? R.drawable.bg_tarjeta_bien : R.drawable.bg_tarjeta_mal);
                puesta[zona] = prenda;
                // la foto desaparece del armario porque ya esta puesta
                fotos[prenda].setVisibility(View.INVISIBLE);
                Sonidos.efecto(this, correcta ? R.raw.sonido_bien : R.raw.sonido_mal);
                if (!correcta) {
                    Toast.makeText(this, getString(R.string.pista_roba_estacio,
                            getString(nombres[prenda]).toUpperCase()), Toast.LENGTH_LONG).show();
                }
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
