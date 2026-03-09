package com.ecoregistro.app.presentation.login;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ecoregistro.app.R;
import com.ecoregistro.app.data.local.dao.UsuarioDao;
import com.ecoregistro.app.data.local.entity.UsuarioEntity;
import com.ecoregistro.app.utils.AlertUtils;

public class RegistroUsuarioActivity extends AppCompatActivity {

    private EditText etNombre;
    private EditText etDni;
    private EditText etPassword;
    private EditText etConfirmarPassword;
    private Button btnRegistrarUsuario;
    private ImageButton btnVolver;

    private UsuarioDao usuarioDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_usuario);

        initViews();
        initDao();
        initListeners();
    }

    private void initViews() {
        etNombre = findViewById(R.id.etNombreRegistro);
        etDni = findViewById(R.id.etDniRegistro);
        etPassword = findViewById(R.id.etPasswordRegistro);
        etConfirmarPassword = findViewById(R.id.etConfirmarPasswordRegistro);
        btnRegistrarUsuario = findViewById(R.id.btnRegistrarUsuario);
        btnVolver = findViewById(R.id.btnVolverRegistro);
    }

    private void initDao() {
        usuarioDao = new UsuarioDao(this);
    }

    private void initListeners() {
        btnVolver.setOnClickListener(v -> finish());

        btnRegistrarUsuario.setOnClickListener(v -> registrarUsuario());
    }

    private void registrarUsuario() {
        String nombre = etNombre.getText().toString().trim();
        String dni = etDni.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmarPassword = etConfirmarPassword.getText().toString().trim();

        if (!validarCampos(nombre, dni, password, confirmarPassword)) {
            return;
        }

        if (usuarioDao.existeUsuarioPorDni(dni)) {
            etDni.setError("Este DNI ya esta¡ registrado");
            etDni.requestFocus();
            return;
        }

        UsuarioEntity usuario = new UsuarioEntity(dni, nombre, password, 1);
        long resultado = usuarioDao.insertarUsuario(usuario);

        if (resultado > 0) {
            limpiarCampos();
            AlertUtils.showSuccess(
                    this,
                    "Registro exitoso",
                    "Usuario registrado correctamente"
            );
            finish();
        } else {
            AlertUtils.showError(
                    this,
                    "Error",
                    "No se pudo registrar el usuario"
            );
        }
    }

    private boolean validarCampos(String nombre, String dni, String password, String confirmarPassword) {
        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("Ingrese su nombre");
            etNombre.requestFocus();
            return false;
        }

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
            etDni.setError("El DNI debe tener 8 digito");
            etDni.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Ingrese una contraseña");
            etPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            etPassword.setError("La contraseña debe tener al menos 6 caracteres");
            etPassword.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(confirmarPassword)) {
            etConfirmarPassword.setError("Confirme su contraseña");
            etConfirmarPassword.requestFocus();
            return false;
        }

        if (!password.equals(confirmarPassword)) {
            etConfirmarPassword.setError("Las contraseñas no coinciden");
            etConfirmarPassword.requestFocus();
            return false;
        }

        return true;
    }

    private void limpiarCampos() {
        etNombre.setText("");
        etDni.setText("");
        etPassword.setText("");
        etConfirmarPassword.setText("");
    }
}