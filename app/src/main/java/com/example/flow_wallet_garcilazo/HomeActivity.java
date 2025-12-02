package com.example.flow_wallet_garcilazo;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flow_wallet_garcilazo.models.Movimiento;
import com.example.flow_wallet_garcilazo.models.MovimientoAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private TextView tv_home_title, tv_saldo, tv_ultimos_mov;
    private Button button_logout_home, button_cargar, button_enviar, button_qr, button_movimientos, button_perfil;
    private RecyclerView recycler_movimientos;

    private MovimientoAdapter adapter;
    private List<Movimiento> listaMovimientos = new ArrayList<>();

    private ExecutorService executor;
    private Handler mainHandler;
    private ActivityResultLauncher<Intent> camaraLauncher;
    private ActivityResultLauncher<String> permisoCamaraLauncher;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        tv_home_title = findViewById(R.id.tv_home_title);
        tv_saldo = findViewById(R.id.tv_saldo);
        tv_ultimos_mov = findViewById(R.id.tv_ultimos_mov);

        button_logout_home = findViewById(R.id.button_logout_home);
        button_cargar = findViewById(R.id.button_cargar);
        button_enviar = findViewById(R.id.button_enviar);
        button_qr = findViewById(R.id.button_qr);
        button_movimientos = findViewById(R.id.button_movimientos);
        button_perfil = findViewById(R.id.button_perfil);

        recycler_movimientos = findViewById(R.id.recycler_movimientos);
        recycler_movimientos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MovimientoAdapter(listaMovimientos);
        recycler_movimientos.setAdapter(adapter);


        configurarCamara();

        button_logout_home.setOnClickListener(v -> finish());

        button_cargar.setOnClickListener(v -> {
                Intent i = new Intent(HomeActivity.this, CargarActivity.class);
            startActivity(i);
        });

        button_enviar.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, EnviarActivity.class);
            startActivity(i);
        });

        button_perfil.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, PerfilActivity.class);
            startActivity(i);
        });

        button_qr.setOnClickListener(v -> chequearPermisoYAbrirCamara());

        button_movimientos.setOnClickListener(v -> cargarDatosUsuarioYMovimientos());

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        cargarDatosUsuarioYMovimientos();
    }

    private void cargarDatosUsuarioYMovimientos() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        String uid = user.getUid();
        DocumentReference refUsuario = db.collection("usuarios").document(uid);

        tv_ultimos_mov.setText("Cargando movimientos...");

        refUsuario.get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String nombre = doc.getString("nombre");
                        Double saldo = doc.getDouble("saldo");
                        if (saldo == null) saldo = 0.0;

                        String titulo = (nombre != null && !nombre.isEmpty())
                                ? "Hola, " + nombre
                                : "Flow Wallet";

                        tv_home_title.setText(titulo);
                        tv_saldo.setText("$ " + String.format("%.2f", saldo));
                    }

                    cargarMovimientos(uid);

                })
                .addOnFailureListener(e -> {
                    tv_ultimos_mov.setText("Error cargando datos...");
                    Log.e("HOME", "Error usuario", e);
                });
    }

    private void cargarMovimientos(String uid) {
        db.collection("usuarios")
                .document(uid)
                .collection("movimientos")
                .orderBy("fecha", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    executor.execute(() -> {
                        List<Movimiento> temp = new ArrayList<>();
                        for (DocumentSnapshot d : queryDocumentSnapshots) {
                            Movimiento m = d.toObject(Movimiento.class);
                            if (m != null) temp.add(m);
                        }

                        try {
                            Thread.sleep(400);
                        } catch (InterruptedException ignore) {}

                        mainHandler.post(() -> {
                            listaMovimientos.clear();
                            listaMovimientos.addAll(temp);
                            adapter.notifyDataSetChanged();
                            tv_ultimos_mov.setText("Últimos movimientos");
                        });
                    });

                })
                .addOnFailureListener(e -> {
                    tv_ultimos_mov.setText("No se pudo cargar movimientos");
                    Log.e("HOME", "Error movimientos", e);
                });
    }

    private void configurarCamara() {
        camaraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Toast.makeText(this, "Cámara abierta correctamente (simulando Pago QR)", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        permisoCamaraLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        abrirCamara();
                    } else {
                        Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void chequearPermisoYAbrirCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            abrirCamara();
        } else {
            permisoCamaraLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void abrirCamara() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        camaraLauncher.launch(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}

