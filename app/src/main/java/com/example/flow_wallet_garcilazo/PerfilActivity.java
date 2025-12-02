package com.example.flow_wallet_garcilazo;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class PerfilActivity extends AppCompatActivity {

    private EditText et_nombre_perfil, et_apellido_perfil;
    private Button button_guardar, button_eliminar_cuenta, button_volver;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        et_nombre_perfil = findViewById(R.id.et_nombre_perfil);
        et_apellido_perfil = findViewById(R.id.et_apellido_perfil);

        button_guardar = findViewById(R.id.button_guardar);
        button_eliminar_cuenta = findViewById(R.id.button_eliminar_cuenta);
        button_volver = findViewById(R.id.button_volver);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        cargarDatos();

        button_guardar.setOnClickListener(v -> guardarCambios());
        button_eliminar_cuenta.setOnClickListener(v -> confirmarEliminacion());
        button_volver.setOnClickListener(v -> finish());
    }

    private void cargarDatos() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        DocumentReference ref = db.collection("usuarios").document(user.getUid());
        ref.get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                et_nombre_perfil.setText(doc.getString("nombre"));
                et_apellido_perfil.setText(doc.getString("apellido"));
            }
        });
    }

    private void guardarCambios() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        String nombre = et_nombre_perfil.getText().toString().trim();
        String apellido = et_apellido_perfil.getText().toString().trim();

        db.collection("usuarios").document(user.getUid())
                .update("nombre", nombre, "apellido", apellido)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Datos actualizados", Toast.LENGTH_SHORT).show()
                );
    }

    private void confirmarEliminacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar cuenta")
                .setMessage("¿Seguro que querés eliminar tu cuenta?")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarCuenta())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarCuenta() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        String uid = user.getUid();
        DocumentReference refUsuario = db.collection("usuarios").document(uid);

        refUsuario.collection("movimientos")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    for (DocumentSnapshot d : querySnapshot.getDocuments()) {
                        d.getReference().delete();
                    }

                    refUsuario.delete()
                            .addOnSuccessListener(unused -> {
                                user.delete()
                                        .addOnSuccessListener(unused2 -> {
                                            Toast.makeText(PerfilActivity.this,
                                                    "Cuenta eliminada",
                                                    Toast.LENGTH_SHORT).show();
                                            startActivity(new Intent(PerfilActivity.this, LoginActivity.class));
                                            finish();
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(PerfilActivity.this,
                                                    "Error al eliminar usuario de Auth",
                                                    Toast.LENGTH_SHORT).show();
                                        });
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(PerfilActivity.this,
                                        "Error al eliminar usuario en Firestore",
                                        Toast.LENGTH_SHORT).show();
                            });

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(PerfilActivity.this,
                            "Error al obtener movimientos",
                            Toast.LENGTH_SHORT).show();
                });
    }

}
