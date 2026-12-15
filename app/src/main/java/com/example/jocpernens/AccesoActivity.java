package com.example.jocpernens;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// pantalla para entrar al panel del profe: hay que contestar 3 + 2
// (un nen de 5 anys no lo sabe hacer solo, un adulto si)
public class AccesoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_acceso);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnInicio).setOnClickListener(v -> finish());

        // 3 + 2 = 5, solo el 5 deja entrar al panel
        findViewById(R.id.btn5).setOnClickListener(v -> {
            Intent intent = new Intent(this, PanelActivity.class);
            startActivity(intent);
            finish();
        });
        findViewById(R.id.btn4).setOnClickListener(v -> mal());
        findViewById(R.id.btn6).setOnClickListener(v -> mal());
    }

    // respuesta mal, no deja entrar
    private void mal() {
        Toast.makeText(this, R.string.no_correcte, Toast.LENGTH_SHORT).show();
    }
}
