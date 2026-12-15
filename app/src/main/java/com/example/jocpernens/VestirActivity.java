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

// VESTEIX EL COS: el nen arrastra la ropa del armario a su sitio del cuerpo.
// se guarda la partida para seguir donde lo dejo
public class VestirActivity extends AppCompatActivity {

    Estacion estacion;
    ImageView imgCuerpo;
    TextView btnNena, btnNen;

    // las zonas del cuerpo, en el mismo orden que el enum ZonaCuerpo
    ImageView[] zonas = new ImageView[ZonaCuerpo.values().length];

    // la ropa del armario, cada prenda con la zona del cuerpo donde va
    Prenda[] ropa = {
            new Prenda(R.drawable.foto_gorro, ZonaCuerpo.CABEZA),
            new Prenda(R.drawable.foto_gorra, ZonaCuerpo.CABEZA),
            new Prenda(R.drawable.foto_gafas, ZonaCuerpo.OJOS),
            new Prenda(R.drawable.foto_bufanda, ZonaCuerpo.CUELLO),
            new Prenda(R.drawable.foto_abrigo, ZonaCuerpo.TRONCO),
            new Prenda(R.drawable.foto_impermeable, ZonaCuerpo.TRONCO),
            new Prenda(R.drawable.foto_guantes, ZonaCuerpo.MANOS),
            new Prenda(R.drawable.foto_botas, ZonaCuerpo.PIES),
            new Prenda(R.drawable.foto_sandalias, ZonaCuerpo.PIES)
    };
    // las fotos del armario y que prenda hay puesta en cada zona (-1 = nada)
    ImageView[] fotos = new ImageView[ropa.length];
    int[] puesta = {-1, -1, -1, -1, -1, -1};
    boolean esNena = false;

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

        estacion = Estacion.valueOf(getIntent().getStringExtra("estacion"));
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

        // si se habia dejado a medias, se pone la ropa como estaba
        cargarPartida();

        btnNena.setOnClickListener(v -> {
            elegir(true);
            guardarPartida();
        });
        btnNen.setOnClickListener(v -> {
            elegir(false);
            guardarPartida();
        });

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
            foto.setImageResource(ropa[i].foto);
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
            if (ropa[prenda].vaEn(ZonaCuerpo.values()[zona])) {
                ponerPrenda(zona, prenda);
                guardarPartida();
                Sonidos.efecto(this, R.raw.sonido_bien);
            } else {
                Sonidos.efecto(this, R.raw.sonido_mal);
                Toast.makeText(this, R.string.aqui_no, Toast.LENGTH_SHORT).show();
            }
        }
        // true para que siga recibiendo el arrastre
        return true;
    }

    // pone una prenda en una zona del cuerpo
    private void ponerPrenda(int zona, int prenda) {
        // si ya habia otra prenda, vuelve al armario
        if (puesta[zona] != -1) {
            fotos[puesta[zona]].setVisibility(View.VISIBLE);
        }
        zonas[zona].setImageResource(ropa[prenda].foto);
        zonas[zona].setBackgroundResource(R.drawable.bg_pastilla);
        puesta[zona] = prenda;
        // la foto desaparece del armario porque ya esta puesta
        fotos[prenda].setVisibility(View.INVISIBLE);
    }

    // guarda en una linea si es nena y que prenda hay en cada zona
    // ej: "NENA;0,-1,-1,4,-1,7" (gorro en la cabeza, abrigo en el tronco y botas)
    private void guardarPartida() {
        String datos = esNena ? "NENA" : "NEN";
        datos += ";";
        for (int i = 0; i < puesta.length; i++) {
            if (i > 0) datos += ",";
            datos += puesta[i];
        }
        Archivos.guardarPartida(this, estacion, "VESTIR", datos);
    }

    // lee la linea guardada y vuelve a poner el cuerpo y la ropa
    private void cargarPartida() {
        String datos = Archivos.leerPartida(this, estacion, "VESTIR");
        if (datos == null) return;
        String[] partes = datos.split(";");
        elegir(partes[0].equals("NENA"));
        String[] prendas = partes[1].split(",");
        for (int zona = 0; zona < prendas.length && zona < zonas.length; zona++) {
            int prenda = Integer.parseInt(prendas[zona]);
            if (prenda != -1) ponerPrenda(zona, prenda);
        }
    }

    // al quitarla del cuerpo vuelve a salir en el armario
    private void quitar(int zona) {
        if (puesta[zona] != -1) {
            fotos[puesta[zona]].setVisibility(View.VISIBLE);
            puesta[zona] = -1;
        }
        zonas[zona].setImageDrawable(null);
        zonas[zona].setBackgroundResource(R.drawable.bg_zona_vacia);
        guardarPartida();
    }

    // la elegida se pone en gris oscuro (ni rosa ni azul)
    private void elegir(boolean nena) {
        esNena = nena;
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
