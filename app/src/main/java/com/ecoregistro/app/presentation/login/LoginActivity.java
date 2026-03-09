package com.ecoregistro.app.presentation.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ecoregistro.app.R;
import com.ecoregistro.app.data.local.dao.UsuarioDao;
import com.ecoregistro.app.data.local.entity.UsuarioEntity;
import com.ecoregistro.app.presentation.registro.RegistroResiduoActivity;
import com.ecoregistro.app.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etDni;
    private EditText etPassword;
    private Button btnLogin;
    private Button btnIrARegistro;

    private UsuarioDao usuarioDao;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (sessionManager.haySesionActiva()) {
            irARegistroConSesionGuardada();
            return;
        }

        setContentView(R.layout.activity_login);

        initViews();
        initDao();
        initListeners();
    }

    private void initViews() {
        etDni = findViewById(R.id.etDniLogin);
        etPassword = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        btnIrARegistro = findViewById(R.id.btnIrARegistro);
    }

    private void initDao() {
        usuarioDao = new UsuarioDao(this);
    }

    private void initListeners() {
        btnLogin.setOnClickListener(v -> iniciarSesion());

        btnIrARegistro.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistroUsuarioActivity.class);
            startActivity(intent);
        });
    }

    private void iniciarSesion() {
        String dni = etDni.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (!validarCampos(dni, password)) {
            return;
        }

        UsuarioEntity usuario = usuarioDao.iniciarSesion(dni, password);

        if (usuario != null) {
            sessionManager.guardarSesion(usuario.getId(), usuario.getNombre(), usuario.getDni());

            Toast.makeText(this, "Inicio de sesion correcto", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, RegistroResiduoActivity.class);
            intent.putExtra("usuario_id", usuario.getId());
            intent.putExtra("usuario_nombre", usuario.getNombre());
            intent.putExtra("usuario_dni", usuario.getDni());
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "DNI o contraseña incorrectos", Toast.LENGTH_SHORT).show();
        }
    }

    private void irARegistroConSesionGuardada() {
        Intent intent = new Intent(LoginActivity.this, RegistroResiduoActivity.class);
        intent.putExtra("usuario_id", sessionManager.getUsuarioId());
        intent.putExtra("usuario_nombre", sessionManager.getUsuarioNombre());
        intent.putExtra("usuario_dni", sessionManager.getUsuarioDni());
        startActivity(intent);
        finish();
    }

    private boolean validarCampos(String dni, String password) {
        if (TextUtils.isEmpty(dni)) {
            etDni.setError("Ingrese su DNI");
            etDni.requestFocus();
            return false;
        }

        if (!dni.matches("\\d+")) {
            etDni.setError("El DNI solo debe contener numeros");
            etDni.requestFocus();
            return false;
        }

        if (dni.length() != 8) {
            etDni.setError("El DNI debe tener 8 digitos");
            etDni.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Ingrese su contraseña");
            etPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            etPassword.setError("La contraseña debe tener al menos 6 caracteres");
            etPassword.requestFocus();
            return false;
        }

        return true;
    }
}