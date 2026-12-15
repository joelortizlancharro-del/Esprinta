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

    // la ropa del armario: foto, nombre, zona del cuerpo y estaciones en las que se lleva.
    // varias prendas sirven para mas de una estacion, no hay una unica combinacion correcta
    Prenda[] ropa = {
            new Prenda(R.drawable.foto_gorro, R.string.obj_gorro, ZonaCuerpo.CABEZA, "HIVERN"),
            new Prenda(R.drawable.foto_gorra, R.string.obj_gorra, ZonaCuerpo.CABEZA, "PRIMAVERA ESTIU"),
            new Prenda(R.drawable.foto_gafas, R.string.obj_gafas, ZonaCuerpo.OJOS, "PRIMAVERA ESTIU"),
            new Prenda(R.drawable.foto_bufanda, R.string.obj_bufanda, ZonaCuerpo.CUELLO, "HIVERN"),
            new Prenda(R.drawable.foto_abrigo, R.string.obj_abrigo, ZonaCuerpo.TRONCO, "HIVERN"),
            new Prenda(R.drawable.foto_impermeable, R.string.obj_impermeable, ZonaCuerpo.TRONCO, "PRIMAVERA TARDOR"),
            new Prenda(R.drawable.foto_guantes, R.string.obj_guantes, ZonaCuerpo.MANOS, "HIVERN"),
            new Prenda(R.drawable.foto_botas, R.string.obj_botas, ZonaCuerpo.PIES, "PRIMAVERA TARDOR HIVERN"),
            new Prenda(R.drawable.foto_sandalias, R.string.obj_sandalias, ZonaCuerpo.PIES, "ESTIU"),
            new Prenda(R.drawable.roba_samarreta, R.string.roba_samarreta, ZonaCuerpo.TRONCO, "PRIMAVERA ESTIU TARDOR"),
            new Prenda(R.drawable.roba_pantalons_curts, R.string.roba_pantalons_curts, ZonaCuerpo.PIERNAS, "ESTIU"),
            new Prenda(R.drawable.roba_pantalons_llargs, R.string.roba_pantalons_llargs, ZonaCuerpo.PIERNAS, "PRIMAVERA TARDOR HIVERN"),
            new Prenda(R.drawable.roba_sabates, R.string.roba_sabates, ZonaCuerpo.PIES, "PRIMAVERA TARDOR HIVERN")
    };
    // las fotos del armario y que prenda hay puesta en cada zona (-1 = nada)
    ImageView[] fotos = new ImageView[ropa.length];
    int[] puesta = {-1, -1, -1, -1, -1, -1, -1};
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
        zonas[6] = findViewById(R.id.zonaPiernas);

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
            // si hay ropa de otra estacion no deja guardar, la tiene que cambiar
            for (int prenda : puesta) {
                if (prenda != -1 && !ropa[prenda].esDe(estacion)) {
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
        int tam = (int) (115 * getResources().getDisplayMetrics().density);
        int margen = (int) (5 * getResources().getDisplayMetrics().density);
        izquierda.setColumnCount(2);
        derecha.setColumnCount(2);

        int visibles = 0;
        for (int i = 0; i < ropa.length; i++) {
            if (!mostrarEnEstacion(i)) continue;
            int prenda = i;
            ImageView foto = new ImageView(this);
            fotos[i] = foto;
            foto.setImageResource(ropa[i].foto);
            foto.setContentDescription(getString(ropa[i].nombre));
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
            if (visibles++ < 4) {
                izquierda.addView(foto);
            } else {
                derecha.addView(foto);
            }
        }
    }

    // en cada armario salen las prendas de la estacion y algunas de otras para que pueda equivocarse
    private boolean mostrarEnEstacion(int prenda) {
        if (estacion == Estacion.PRIMAVERA) return (ropa[prenda].esDe(estacion) && prenda != 2) || prenda == 3 || prenda == 4;
        if (estacion == Estacion.ESTIU) return ropa[prenda].esDe(estacion) || prenda == 0 || prenda == 4 || prenda == 11;
        if (estacion == Estacion.TARDOR) return ropa[prenda].esDe(estacion) || prenda == 0 || prenda == 8 || prenda == 10;
        return prenda == 0 || prenda == 3 || prenda == 4 || prenda == 6 || prenda == 7 || prenda == 8 || prenda == 10 || prenda == 11;
    }

    // cuando sueltan una prenda encima de una zona
    private boolean soltar(int zona, DragEvent event) {
        if (event.getAction() == DragEvent.ACTION_DROP) {
            int prenda = (int) event.getLocalState();
            if (ropa[prenda].vaEn(ZonaCuerpo.values()[zona])) {
                ponerPrenda(zona, prenda);
                guardarPartida();
                if (ropa[prenda].esDe(estacion)) {
                    Sonidos.efecto(this, R.raw.sonido_bien);
                } else {
                    // se puede poner, pero avisa que es de otra estacion
                    Sonidos.efecto(this, R.raw.sonido_mal);
                    Toast.makeText(this, getString(R.string.pista_roba_estacio,
                            getString(ropa[prenda].nombre).toUpperCase()), Toast.LENGTH_LONG).show();
                }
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
        // borde verde si es de la estacion y rojo si no
        if (ropa[prenda].esDe(estacion)) {
            zonas[zona].setBackgroundResource(R.drawable.bg_tarjeta_bien);
        } else {
            zonas[zona].setBackgroundResource(R.drawable.bg_tarjeta_mal);
        }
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
            // si la prenda no sale en el armario de esta estacion no se pone
            if (prenda != -1 && fotos[prenda] != null) ponerPrenda(zona, prenda);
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
