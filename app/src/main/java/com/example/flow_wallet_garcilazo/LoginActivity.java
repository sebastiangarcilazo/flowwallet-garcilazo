package com.example.flow_wallet_garcilazo;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.flow_wallet_garcilazo.models.Usuario;

public class LoginActivity extends AppCompatActivity {

    private EditText et_email_login, et_password_login;
    private Button button_login, button_back_login;
    private ProgressBar progress_login;

    private Button button_google_login;
    private GoogleSignInClient googleSignInClient;
    private static final int RC_SIGN_IN = 1001;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        et_email_login = findViewById(R.id.et_email_login);
        et_password_login = findViewById(R.id.et_passwd_login);
        button_login = findViewById(R.id.button_login);
        button_back_login = findViewById(R.id.button_back_login);
        progress_login = findViewById(R.id.progress_login);

        button_google_login = findViewById(R.id.button_google_login);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        configurarGoogleSignIn();

        if (button_back_login != null) {
            button_back_login.setOnClickListener(v -> finish());
        }

        button_login.setOnClickListener(v -> validarYLoguear());

        button_google_login.setOnClickListener(v -> signInWithGoogle());
    }

    private void validarYLoguear() {
        String email = et_email_login.getText().toString().trim();
        String pass = et_password_login.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            et_email_login.setError("Ingresá un email");
            return;
        }
        if (TextUtils.isEmpty(pass)) {
            et_password_login.setError("Ingresá una contraseña");
            return;
        }

        mostrarCargando(true);

        auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    mostrarCargando(false);
                    if (user != null) {
                        irAlHome();
                    } else {
                        Toast.makeText(this, "Error al obtener usuario", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    mostrarCargando(false);
                    Toast.makeText(this,
                            "Error al iniciar sesión: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void configurarGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void signInWithGoogle() {
        mostrarCargando(true);
        Intent signInIntent = googleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleGoogleSignInResult(task);
        }
    }

    private void handleGoogleSignInResult(Task<GoogleSignInAccount> task) {
        try {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            if (account != null) {
                firebaseAuthWithGoogle(account);
            } else {
                mostrarCargando(false);
                Toast.makeText(this, "Cuenta de Google inválida", Toast.LENGTH_SHORT).show();
            }
        } catch (ApiException e) {
            mostrarCargando(false);
            Toast.makeText(this, "Error al iniciar con Google: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void firebaseAuthWithGoogle(GoogleSignInAccount acct) {
        AuthCredential credential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);

        auth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        if (user != null) {
                            crearUsuarioSiNoExiste(user);
                        } else {
                            mostrarCargando(false);
                            Toast.makeText(this, "Error al obtener usuario de Firebase", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        mostrarCargando(false);
                        Toast.makeText(this, "Falló la autenticación con Google", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void crearUsuarioSiNoExiste(@NonNull FirebaseUser user) {
        final String uidFinal = user.getUid();
        final String emailFinal = user.getEmail();
        String nombre = user.getDisplayName();
        if (nombre == null || nombre.isEmpty()) {
            nombre = "Usuario";
        }
        final String nombreFinal = nombre;

        DocumentReference refUsuario = db.collection("usuarios").document(uidFinal);

        refUsuario.get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        Usuario nuevo = new Usuario(
                                uidFinal,
                                nombreFinal,
                                emailFinal,
                                0.0
                        );

                        refUsuario.set(nuevo)
                                .addOnSuccessListener(unused -> {
                                    mostrarCargando(false);
                                    irAlHome();
                                })
                                .addOnFailureListener(e -> {
                                    mostrarCargando(false);
                                    Toast.makeText(this, "Error al guardar usuario en Firestore", Toast.LENGTH_SHORT).show();
                                });

                    } else {
                        mostrarCargando(false);
                        irAlHome();
                    }
                })
                .addOnFailureListener(e -> {
                    mostrarCargando(false);
                    Toast.makeText(this, "Error al consultar Firestore", Toast.LENGTH_SHORT).show();
                });
    }

    private void mostrarCargando(boolean cargando) {
        progress_login.setVisibility(cargando ? View.VISIBLE : View.GONE);
        button_login.setEnabled(!cargando);
        button_google_login.setEnabled(!cargando);
        if (button_back_login != null) button_back_login.setEnabled(!cargando);
    }

    private void irAlHome() {
        Intent i = new Intent(LoginActivity.this, HomeActivity.class);
        startActivity(i);
        finish();
    }
}





