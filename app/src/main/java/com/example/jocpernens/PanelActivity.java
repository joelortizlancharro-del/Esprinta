package com.example.jocpernens;

import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;

// panel del profe: activar estaciones y actividades, volumen,
// ver los dibujos guardados y el progreso, y borrar el progreso
public class PanelActivity extends AppCompatActivity {

    SharedPreferences config;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_panel);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        config = getSharedPreferences("config", MODE_PRIVATE);
        findViewById(R.id.btnInicio).setOnClickListener(v -> finish());

        prepararSwitch(R.id.swPrimavera, "PRIMAVERA");
        prepararSwitch(R.id.swVerano, "ESTIU");
        prepararSwitch(R.id.swOtono, "TARDOR");
        prepararSwitch(R.id.swInvierno, "HIVERN");

        prepararSwitch(R.id.swRelaciona, "RELACIONA");
        prepararSwitch(R.id.swVestir, "VESTIR");
        prepararSwitch(R.id.swCanciones, "CANCIONES");
        prepararSwitch(R.id.swArbol, "ARBOL");
        prepararSwitch(R.id.swMochila, "MOCHILA");

        // volumen de 0 a 10
        SeekBar barra = findViewById(R.id.barraVolumen);
        barra.setProgress(config.getInt("VOLUMEN", 10));
        barra.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                config.edit().putInt("VOLUMEN", progress).apply();
                Sonidos.actualizarVolumen(PanelActivity.this);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // suena un ding para probar como de alto esta
                Sonidos.efecto(PanelActivity.this, R.raw.sonido_bien);
            }
        });

        mostrarDibujos();
        mostrarProgreso();

        // pregunta antes de borrar, por si se toca sin querer
        findViewById(R.id.btnBorrarProgreso).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setMessage(R.string.esborrar_pregunta)
                        .setPositiveButton(R.string.si_esborrar, (dialogo, boton) -> {
                            Archivos.borrarProgreso(this);
                            mostrarProgreso();
                            Toast.makeText(this, R.string.progres_esborrat, Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(R.string.cancelar, null)
                        .show());
    }

    // cuantas actividades lleva hechas cada estacion (se lee de progreso.txt)
    private void mostrarProgreso() {
        String texto = "";
        for (Estacion e : Estacion.values()) {
            if (!texto.isEmpty()) texto += "\n";
            texto += getString(R.string.progres_estacio, getString(e.nombre), Archivos.contarHechas(this, e));
        }
        TextView txt = findViewById(R.id.txtProgreso);
        txt.setText(texto);
    }

    // carga como estaba y guarda cada vez que se cambia
    private void prepararSwitch(int id, String clave) {
        SwitchCompat sw = findViewById(id);
        sw.setChecked(config.getBoolean(clave, true));
        sw.setOnCheckedChangeListener((boton, activo) -> {
            SharedPreferences.Editor editor = config.edit();
            editor.putBoolean(clave, activo);
            editor.apply();
        });
    }

    // enseña los ultimos dibujos e imagenes guardados en los ficheros
    private void mostrarDibujos() {
        LinearLayout lista = findViewById(R.id.listaDibujos);
        File[] imagenes = Archivos.imagenesGuardadas(this);
        int ancho = (int) (90 * getResources().getDisplayMetrics().density);
        int alto = (int) (68 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < imagenes.length && i < 3; i++) {
            ImageView img = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ancho, alto);
            params.setMargins(0, 0, 8, 0);
            img.setLayoutParams(params);
            img.setImageBitmap(BitmapFactory.decodeFile(imagenes[i].getAbsolutePath()));
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            img.setBackgroundResource(R.drawable.bg_foto);
            img.setClipToOutline(true);
            lista.addView(img);
        }
    }
}
