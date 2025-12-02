package com.example.flow_wallet_garcilazo;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.flow_wallet_garcilazo.models.Movimiento;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class CargarActivity extends AppCompatActivity {

    private EditText et_monto_cargar, et_descripcion_cargar;
    private Button button_cargar, button_volver;
    private ProgressBar progress_cargar;
    private TextView tv_saldoactual_cargar;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private double saldoActual = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cargar);

        et_monto_cargar = findViewById(R.id.et_monto_cargar);
        et_descripcion_cargar = findViewById(R.id.et_descripcion_cargar);
        button_cargar = findViewById(R.id.button_cargar);
        progress_cargar = findViewById(R.id.progress_cargar);
        button_volver = findViewById(R.id.button_back_cargar);
        tv_saldoactual_cargar = findViewById(R.id.tv_saldo_actual_cargar);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        button_volver.setOnClickListener(v -> finish());

        cargarSaldoUsuario();

        button_cargar.setOnClickListener(v -> {
            String montoStr = et_monto_cargar.getText().toString().trim();
            if (montoStr.isEmpty()) {
                et_monto_cargar.setError("Ingresá un monto");
                return;
            }

            double monto = Double.parseDouble(montoStr);
            if (monto <= 0) {
                et_monto_cargar.setError("El monto debe ser mayor a 0");
                return;
            }

            String descripcion = et_descripcion_cargar.getText().toString().trim();
            if (descripcion.isEmpty()) {
                descripcion = "Carga de saldo";
            }

            crearMovimientoCarga(monto, descripcion);
        });
    }

    private void cargarSaldoUsuario() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "No hay usuario logueado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String uid = user.getUid();
        DocumentReference refUsuario = db.collection("usuarios").document(uid);

        refUsuario.get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        Double saldo = snapshot.getDouble("saldo");
                        if (saldo == null) saldo = 0.0;
                        saldoActual = saldo;
                        tv_saldoactual_cargar.setText("Saldo: $" + String.format("%.2f", saldoActual));
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al cargar saldo", Toast.LENGTH_SHORT).show()
                );
    }

    private void crearMovimientoCarga(double monto, String descripcion) {
        progress_cargar.setVisibility(View.VISIBLE);
        button_cargar.setEnabled(false);

        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (uid == null) {
            Toast.makeText(this, "Usuario no logueado", Toast.LENGTH_SHORT).show();
            progress_cargar.setVisibility(View.GONE);
            button_cargar.setEnabled(true);
            return;
        }

        DocumentReference usuarioRef = db.collection("usuarios").document(uid);

        usuarioRef.get().addOnSuccessListener(snapshot -> {
            double saldoActualLocal = 0.0;
            if (snapshot.exists() && snapshot.getDouble("saldo") != null) {
                saldoActualLocal = snapshot.getDouble("saldo");
            }

            double saldoNuevo = saldoActualLocal + monto;

            Movimiento mov = new Movimiento();
            mov.setTipo("CARGA");
            mov.setMonto(monto);
            mov.setDescripcion(descripcion);
            mov.setFecha(Timestamp.now());
            mov.setSaldoPosterior(saldoNuevo);

            usuarioRef.collection("movimientos")
                    .add(mov)
                    .addOnSuccessListener(documentReference -> {
                        usuarioRef.update("saldo", saldoNuevo)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(CargarActivity.this,
                                            "Saldo cargado correctamente",
                                            Toast.LENGTH_SHORT).show();
                                    progress_cargar.setVisibility(View.GONE);
                                    button_cargar.setEnabled(true);

                                    saldoActual = saldoNuevo;
                                    tv_saldoactual_cargar.setText("Saldo: $" + String.format("%.2f", saldoActual));

                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    progress_cargar.setVisibility(View.GONE);
                                    button_cargar.setEnabled(true);
                                    Toast.makeText(CargarActivity.this,
                                            "Error al actualizar saldo",
                                            Toast.LENGTH_SHORT).show();
                                });
                    })
                    .addOnFailureListener(e -> {
                        progress_cargar.setVisibility(View.GONE);
                        button_cargar.setEnabled(true);
                        Toast.makeText(CargarActivity.this,
                                "Error al crear el movimiento",
                                Toast.LENGTH_SHORT).show();
                    });

        }).addOnFailureListener(e -> {
            progress_cargar.setVisibility(View.GONE);
            button_cargar.setEnabled(true);
            Toast.makeText(this,
                    "Error al leer datos del usuario",
                    Toast.LENGTH_SHORT).show();
        });
    }
}
