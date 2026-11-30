package com.example.jocpernens;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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
}
