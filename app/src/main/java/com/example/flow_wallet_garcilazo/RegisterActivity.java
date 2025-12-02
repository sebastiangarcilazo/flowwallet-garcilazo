package com.example.flow_wallet_garcilazo;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.example.flow_wallet_garcilazo.models.Usuario;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText et_name_register, et_email_register, et_password_register, et_password_confirm_register;
    private Button button_register, button_back_register;
    private ProgressBar progress_register;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        et_name_register = findViewById(R.id.et_name_register);
        et_email_register = findViewById(R.id.et_email_register);
        et_password_register = findViewById(R.id.et_password_register);
        et_password_confirm_register = findViewById(R.id.et_password_confirm_register);
        button_register = findViewById(R.id.button_register);
        button_back_register = findViewById(R.id.button_back_register);
        progress_register = findViewById(R.id.progress_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (button_back_register != null) {
            button_back_register.setOnClickListener(v -> finish());
        }

        button_register.setOnClickListener(v -> validarYRegistrar());
    }

    private void validarYRegistrar() {

        String nombre = et_name_register.getText().toString().trim();
        String email = et_email_register.getText().toString().trim();
        String pass = et_password_register.getText().toString().trim();
        String pass2 = et_password_confirm_register.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            et_name_register.setError("Ingresá un nombre");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            et_email_register.setError("Ingresá un email");
            return;
        }
        if (TextUtils.isEmpty(pass)) {
            et_password_register.setError("Ingresá una contraseña");
            return;
        }
        if (!pass.equals(pass2)) {
            et_password_confirm_register.setError("Las contraseñas no coinciden");
            return;
        }

        mostrarCargando(true);

        auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> {

                    FirebaseUser user = authResult.getUser();
                    if (user != null) {
                        crearDocumentoUsuarioEnFirestore(user, nombre);
                    } else {
                        mostrarCargando(false);
                        Toast.makeText(this, "Error al obtener usuario.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    mostrarCargando(false);
                    Toast.makeText(this, "Error al registrar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void crearDocumentoUsuarioEnFirestore(FirebaseUser user, String nombre) {

        final String uidFinal = user.getUid();
        final String emailFinal = user.getEmail();

        Usuario nuevo = new Usuario(
                uidFinal,
                nombre,
                emailFinal,
                2000.0
        );

        DocumentReference refUsuario = db.collection("usuarios").document(uidFinal);

        refUsuario.set(nuevo)
                .addOnSuccessListener(unused -> {
                    crearMovimientoInicial(uidFinal);
                })
                .addOnFailureListener(e -> {
                    mostrarCargando(false);
                    Toast.makeText(this, "Error al guardar usuario en Firestore", Toast.LENGTH_SHORT).show();
                });
    }

    private void crearMovimientoInicial(String uid) {
        Map<String, Object> movInit = new HashMap<>();
        movInit.put("tipo", "INICIAL");
        movInit.put("monto", 0.0);
        movInit.put("descripcion", "Cuenta creada");
        movInit.put("fecha", com.google.firebase.Timestamp.now());

        db.collection("usuarios")
                .document(uid)
                .collection("movimientos")
                .add(movInit)
                .addOnSuccessListener(docRef -> {
                    mostrarCargando(false);
                    Toast.makeText(this, "Cuenta creada correctamente", Toast.LENGTH_SHORT).show();
                    irAlHome();
                })
                .addOnFailureListener(e -> {
                    mostrarCargando(false);
                    Toast.makeText(this,
                            "Usuario creado, pero hubo un error al iniciar los movimientos",
                            Toast.LENGTH_SHORT).show();
                    irAlHome();
                });
    }

    private void mostrarCargando(boolean cargando) {
        progress_register.setVisibility(cargando ? View.VISIBLE : View.GONE);
        button_register.setEnabled(!cargando);
    }

    private void irAlHome() {
        Intent i = new Intent(RegisterActivity.this, HomeActivity.class);
        startActivity(i);
        finish();
    }
}



