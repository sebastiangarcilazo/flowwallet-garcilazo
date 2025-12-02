package com.example.flow_wallet_garcilazo;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.flow_wallet_garcilazo.models.Movimiento;
import com.example.flow_wallet_garcilazo.models.Usuario;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EnviarActivity extends AppCompatActivity {

    private TextView tv_saldoactual_enviar;
    private EditText et_monto_enviar, et_descripcion;
    private Button button_enviar, button_volver;
    private ProgressBar progress_envio;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private double saldoActual = 0.0;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enviar);

        tv_saldoactual_enviar = findViewById(R.id.tv_saldoactual_enviar);
        et_monto_enviar = findViewById(R.id.et_monto_enviar);
        et_descripcion = findViewById(R.id.et_descripcion);
        button_enviar = findViewById(R.id.button_enviar);
        progress_envio = findViewById(R.id.progress_envio);
        button_volver = findViewById(R.id.button_back_enviar);
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        button_volver.setOnClickListener(v -> finish());

        cargarSaldoUsuario();

        button_enviar.setOnClickListener(v -> validarYEnviar());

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

        refUsuario.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                Usuario usuario = documentSnapshot.toObject(Usuario.class);
                if (usuario != null) {
                    saldoActual = usuario.getSaldo();
                    tv_saldoactual_enviar.setText("Saldo: $" + String.format("%.2f", saldoActual));
                }
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error al cargar saldo", Toast.LENGTH_SHORT).show()
        );
    }

    private void validarYEnviar() {
        String montoStr = et_monto_enviar.getText().toString().trim();
        String descripcion = et_descripcion.getText().toString().trim();

        if (TextUtils.isEmpty(montoStr)) {
            et_monto_enviar.setError("Ingresá un monto");
            return;
        }

        double monto;
        try {
            monto = Double.parseDouble(montoStr);
        } catch (NumberFormatException e) {
            et_monto_enviar.setError("Monto inválido");
            return;
        }

        if (monto <= 0) {
            et_monto_enviar.setError("El monto debe ser mayor a 0");
            return;
        }

        if (monto > saldoActual) {
            et_monto_enviar.setError("Saldo insuficiente");
            return;
        }

        if (descripcion.isEmpty()) {
            descripcion = "Envío de dinero";
        }

        ejecutarEnvioEnHiloSecundario(monto, descripcion);
    }

    private void ejecutarEnvioEnHiloSecundario(double monto, String descripcion) {
        mostrarCargando(true);
        executorService.execute(() -> {
            try {
                Thread.sleep(800);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            double nuevoSaldo = saldoActual - monto;

            runOnUiThread(() -> guardarMovimientoYActualizarSaldo(monto, descripcion, nuevoSaldo));
        });
    }

    private void guardarMovimientoYActualizarSaldo(double monto, String descripcion, double nuevoSaldo) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            mostrarCargando(false);
            Toast.makeText(this, "Sesión expirada", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();
        DocumentReference refUsuario = db.collection("usuarios").document(uid);

        refUsuario.update("saldo", nuevoSaldo)
                .addOnSuccessListener(unused -> {

                    Movimiento movimiento = new Movimiento();
                    movimiento.setTipo("ENVIO");
                    movimiento.setMonto(monto);
                    movimiento.setDescripcion(descripcion);
                    movimiento.setFecha(Timestamp.now());
                    movimiento.setSaldoPosterior(nuevoSaldo);

                    refUsuario.collection("movimientos")
                            .add(movimiento)
                            .addOnSuccessListener(unused1 -> {
                                saldoActual = nuevoSaldo;
                                tv_saldoactual_enviar.setText("Saldo: $" + String.format("%.2f", saldoActual));
                                et_monto_enviar.setText("");
                                et_descripcion.setText("");
                                mostrarCargando(false);
                                Toast.makeText(this, "Envío registrado", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                mostrarCargando(false);
                                Toast.makeText(this, "Error al guardar movimiento", Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    mostrarCargando(false);
                    Toast.makeText(this, "Error al actualizar saldo", Toast.LENGTH_SHORT).show();
                });
    }

    private void mostrarCargando(boolean cargando) {
        progress_envio.setVisibility(cargando ? View.VISIBLE : View.GONE);
        button_enviar.setEnabled(!cargando);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
