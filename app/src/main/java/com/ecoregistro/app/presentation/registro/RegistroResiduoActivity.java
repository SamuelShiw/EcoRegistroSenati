package com.ecoregistro.app.presentation.registro;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.ecoregistro.app.R;
import com.ecoregistro.app.data.local.dao.RegistroResiduoDao;
import com.ecoregistro.app.data.local.entity.RegistroResiduoEntity;
import com.ecoregistro.app.presentation.login.LoginActivity;
import com.ecoregistro.app.presentation.reporte.ReporteActivity;
import com.ecoregistro.app.utils.DateUtils;
import com.ecoregistro.app.utils.ImageUtils;
import com.ecoregistro.app.utils.SessionManager;
import com.ecoregistro.app.utils.AlertUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class RegistroResiduoActivity extends AppCompatActivity {

    private TextView tvUsuarioActual;
    private ImageView ivFotoResiduo;
    private EditText etLugar;
    private EditText etFecha;
    private EditText etPesoKg;
    private CheckBox cbOrganicos;
    private CheckBox cbPapelCarton;
    private CheckBox cbVidrio;
    private CheckBox cbMetales;
    private CheckBox cbPlasticos;
    private CheckBox cbTetrapak;
    private CheckBox cbNoReciclables;
    private Button btnTomarFoto;
    private Button btnRegistrar;
    private Button btnVerReporte;
    private Button btnCerrarSesionRegistro;

    private RegistroResiduoDao registroResiduoDao;
    private SessionManager sessionManager;

    private int usuarioId;
    private String usuarioNombre;
    private String usuarioDni;

    private Uri photoUri;
    private String photoUriString;

    private ActivityResultLauncher<String> requestCameraPermissionLauncher;
    private ActivityResultLauncher<Uri> takePictureLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_residuo);

        obtenerDatosUsuario();
        initViews();
        initDao();
        initActivityResultLaunchers();
        initListeners();
        mostrarUsuarioActual();
        colocarFechaActual();
    }

    private void obtenerDatosUsuario() {
        Intent intent = getIntent();
        usuarioId = intent.getIntExtra("usuario_id", -1);
        usuarioNombre = intent.getStringExtra("usuario_nombre");
        usuarioDni = intent.getStringExtra("usuario_dni");
    }

    private void initViews() {
        tvUsuarioActual = findViewById(R.id.tvUsuarioActual);
        ivFotoResiduo = findViewById(R.id.ivFotoResiduo);
        etLugar = findViewById(R.id.etLugar);
        etFecha = findViewById(R.id.etFecha);
        etPesoKg = findViewById(R.id.etPesoKg);

        cbOrganicos = findViewById(R.id.cbOrganicos);
        cbPapelCarton = findViewById(R.id.cbPapelCarton);
        cbVidrio = findViewById(R.id.cbVidrio);
        cbMetales = findViewById(R.id.cbMetales);
        cbPlasticos = findViewById(R.id.cbPlasticos);
        cbTetrapak = findViewById(R.id.cbTetrapak);
        cbNoReciclables = findViewById(R.id.cbNoReciclables);

        btnTomarFoto = findViewById(R.id.btnTomarFoto);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        btnVerReporte = findViewById(R.id.btnVerReporte);
        btnCerrarSesionRegistro = findViewById(R.id.btnCerrarSesionRegistro);
    }

    private void initDao() {
        registroResiduoDao = new RegistroResiduoDao(this);
        sessionManager = new SessionManager(this);
    }

    private void initActivityResultLaunchers() {
        requestCameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        abrirCamara();
                    } else {
                        Toast.makeText(this, "Debe conceder permiso de camara", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && photoUri != null) {
                        ivFotoResiduo.setImageURI(photoUri);
                        photoUriString = photoUri.toString();
                        Toast.makeText(this, "Foto capturada correctamente", Toast.LENGTH_SHORT).show();
                    } else {
                        photoUri = null;
                        photoUriString = null;
                        ivFotoResiduo.setImageResource(android.R.drawable.ic_menu_camera);
                        Toast.makeText(this, "No se pudo capturar la foto", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void initListeners() {
        btnTomarFoto.setOnClickListener(v ->
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        );

        etFecha.setOnClickListener(v -> mostrarSelectorFecha());

        btnRegistrar.setOnClickListener(v -> registrarResiduo());

        btnVerReporte.setOnClickListener(v -> abrirReporte());

        btnCerrarSesionRegistro.setOnClickListener(v -> mostrarDialogoCerrarSesion());
    }

    private void mostrarUsuarioActual() {
        String textoUsuario = "Recolector: " + (usuarioNombre != null ? usuarioNombre : "-")
                + (usuarioDni != null ? " | DNI: " + usuarioDni : "");
        tvUsuarioActual.setText(textoUsuario);
    }

    private void colocarFechaActual() {
        etFecha.setText(DateUtils.obtenerFechaActual());
    }

    private void mostrarSelectorFecha() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String fechaSeleccionada = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            dayOfMonth,
                            month + 1,
                            year
                    );
                    etFecha.setText(fechaSeleccionada);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void abrirCamara() {
        try {
            File photoFile = ImageUtils.crearArchivoImagen(this);
            photoUri = ImageUtils.obtenerUriParaArchivo(this, photoFile);
            takePictureLauncher.launch(photoUri);
        } catch (IOException e) {
            photoUri = null;
            photoUriString = null;
            Toast.makeText(this, "Error al preparar la camara", Toast.LENGTH_SHORT).show();
        }
    }

    private void registrarResiduo() {
        String lugar = etLugar.getText().toString().trim();
        String fecha = etFecha.getText().toString().trim();
        String pesoTexto = etPesoKg.getText().toString().trim();

        if (!validarCampos(lugar, fecha, pesoTexto)) {
            return;
        }

        double pesoKg = Double.parseDouble(pesoTexto);
        List<Integer> tiposSeleccionados = obtenerTiposSeleccionados();

        RegistroResiduoEntity registro = new RegistroResiduoEntity(
                usuarioId,
                lugar,
                fecha,
                pesoKg,
                photoUriString,
                0,
                DateUtils.obtenerFechaHoraActual()
        );

        long resultado = registroResiduoDao.insertarRegistroConTipos(registro, tiposSeleccionados);

        if (resultado > 0) {
            limpiarFormulario();
            AlertUtils.showSuccess(
                    this,
                    "Registro exitoso",
                    "Registro guardado correctamente"
            );
        } else {
            AlertUtils.showError(
                    this,
                    "Error",
                    "No se pudo guardar el registro"
            );
        }
    }

    private boolean validarCampos(String lugar, String fecha, String pesoTexto) {
        if (usuarioId <= 0) {
            Toast.makeText(this, "No se pudo identificar al usuario actual", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (TextUtils.isEmpty(photoUriString)) {
            Toast.makeText(this, "Debe tomar una foto del residuo", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (TextUtils.isEmpty(lugar)) {
            etLugar.setError("Ingrese el lugar o institucion");
            etLugar.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(fecha)) {
            etFecha.setError("Seleccione la fecha");
            etFecha.requestFocus();
            return false;
        }

        if (!hayAlMenosUnTipoSeleccionado()) {
            Toast.makeText(this, "Seleccione al menos un tipo de residuo", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (TextUtils.isEmpty(pesoTexto)) {
            etPesoKg.setError("Ingrese el peso total en kg");
            etPesoKg.requestFocus();
            return false;
        }

        try {
            double peso = Double.parseDouble(pesoTexto);
            if (peso <= 0) {
                etPesoKg.setError("El peso debe ser mayor a 0");
                etPesoKg.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            etPesoKg.setError("Ingrese un peso valido");
            etPesoKg.requestFocus();
            return false;
        }

        return true;
    }

    private boolean hayAlMenosUnTipoSeleccionado() {
        return cbOrganicos.isChecked()
                || cbPapelCarton.isChecked()
                || cbVidrio.isChecked()
                || cbMetales.isChecked()
                || cbPlasticos.isChecked()
                || cbTetrapak.isChecked()
                || cbNoReciclables.isChecked();
    }

    private List<Integer> obtenerTiposSeleccionados() {
        List<Integer> tipos = new ArrayList<>();

        if (cbOrganicos.isChecked()) tipos.add(1);
        if (cbPapelCarton.isChecked()) tipos.add(2);
        if (cbVidrio.isChecked()) tipos.add(3);
        if (cbMetales.isChecked()) tipos.add(4);
        if (cbPlasticos.isChecked()) tipos.add(5);
        if (cbTetrapak.isChecked()) tipos.add(6);
        if (cbNoReciclables.isChecked()) tipos.add(7);

        return tipos;
    }

    private void limpiarFormulario() {
        etLugar.setText("");
        colocarFechaActual();
        etPesoKg.setText("");

        cbOrganicos.setChecked(false);
        cbPapelCarton.setChecked(false);
        cbVidrio.setChecked(false);
        cbMetales.setChecked(false);
        cbPlasticos.setChecked(false);
        cbTetrapak.setChecked(false);
        cbNoReciclables.setChecked(false);

        ivFotoResiduo.setImageResource(android.R.drawable.ic_menu_camera);
        photoUri = null;
        photoUriString = null;
    }

    private void abrirReporte() {
        Intent intent = new Intent(this, ReporteActivity.class);
        intent.putExtra("usuario_id", usuarioId);
        intent.putExtra("usuario_nombre", usuarioNombre);
        intent.putExtra("usuario_dni", usuarioDni);
        startActivity(intent);
    }

    private void mostrarDialogoCerrarSesion() {
        new AlertDialog.Builder(this)
                .setTitle("Cerrar sesion")
                .setMessage("¿Desea cerrar sesion?")
                .setPositiveButton("SATISFACTORIO", (dialog, which) -> cerrarSesion())
                .setNegativeButton("No", null)
                .show();
    }

    private void cerrarSesion() {
        sessionManager.cerrarSesion();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}