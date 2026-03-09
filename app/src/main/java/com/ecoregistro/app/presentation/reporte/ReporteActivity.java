package com.ecoregistro.app.presentation.reporte;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.ecoregistro.app.R;
import com.ecoregistro.app.data.local.dao.RegistroResiduoDao;
import com.ecoregistro.app.data.local.entity.RegistroResiduoEntity;
import com.ecoregistro.app.data.remote.firebase.FirebaseRegistroDataSource;
import com.ecoregistro.app.presentation.login.LoginActivity;
import com.ecoregistro.app.utils.PdfGenerator;
import com.ecoregistro.app.utils.SessionManager;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ReporteActivity extends AppCompatActivity {

    private TextView tvUsuarioReporte;
    private TextView tvResumenCantidad;
    private TextView tvResumenPeso;
    private EditText etFiltroFecha;
    private EditText etFiltroLugar;
    private Spinner spFiltroTipo;
    private Button btnFiltrar;
    private Button btnLimpiarFiltros;
    private Button btnGenerarPdf;
    private Button btnSyncFirebase;
    private Button btnVolverReporte;
    private Button btnCerrarSesionReporte;
    private ListView lvReportes;

    private RegistroResiduoDao registroResiduoDao;
    private FirebaseRegistroDataSource firebaseRegistroDataSource;
    private RegistroResiduoAdapter adapter;
    private List<RegistroResiduoEntity> listaRegistros;
    private List<RegistroResiduoEntity> listaVisibleActual;
    private SessionManager sessionManager;

    private int usuarioId;
    private String usuarioNombre;
    private String usuarioDni;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reporte);

        obtenerDatosUsuario();
        initViews();
        initDao();
        configurarSpinnerTipo();
        initListeners();
        mostrarUsuarioActual();
        cargarRegistros();
    }

    private void obtenerDatosUsuario() {
        usuarioId = getIntent().getIntExtra("usuario_id", -1);
        usuarioNombre = getIntent().getStringExtra("usuario_nombre");
        usuarioDni = getIntent().getStringExtra("usuario_dni");
    }

    private void initViews() {
        tvUsuarioReporte = findViewById(R.id.tvUsuarioReporte);
        tvResumenCantidad = findViewById(R.id.tvResumenCantidad);
        tvResumenPeso = findViewById(R.id.tvResumenPeso);
        etFiltroFecha = findViewById(R.id.etFiltroFecha);
        etFiltroLugar = findViewById(R.id.etFiltroLugar);
        spFiltroTipo = findViewById(R.id.spFiltroTipo);
        btnFiltrar = findViewById(R.id.btnFiltrar);
        btnLimpiarFiltros = findViewById(R.id.btnLimpiarFiltros);
        btnGenerarPdf = findViewById(R.id.btnGenerarPdf);
        btnSyncFirebase = findViewById(R.id.btnSyncFirebase);
        btnVolverReporte = findViewById(R.id.btnVolverReporte);
        btnCerrarSesionReporte = findViewById(R.id.btnCerrarSesionReporte);
        lvReportes = findViewById(R.id.lvReportes);
    }

    private void initDao() {
        registroResiduoDao = new RegistroResiduoDao(this);
        firebaseRegistroDataSource = new FirebaseRegistroDataSource();
        listaRegistros = new ArrayList<>();
        listaVisibleActual = new ArrayList<>();
        sessionManager = new SessionManager(this);
    }

    private void configurarSpinnerTipo() {
        List<String> tipos = new ArrayList<>();
        tipos.add("Todos");
        tipos.add("OrgÃ¡nicos");
        tipos.add("Papel y CartÃ³n");
        tipos.add("Vidrio");
        tipos.add("Metales");
        tipos.add("PlÃ¡sticos");
        tipos.add("Tetrapak");
        tipos.add("Resto / No Reciclables");

        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                tipos
        );
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFiltroTipo.setAdapter(adapterSpinner);
    }

    private void initListeners() {
        etFiltroFecha.setOnClickListener(v -> mostrarSelectorFecha());

        btnFiltrar.setOnClickListener(v -> aplicarFiltros());

        btnLimpiarFiltros.setOnClickListener(v -> limpiarFiltros());

        btnGenerarPdf.setOnClickListener(v -> generarPdf());

        btnSyncFirebase.setOnClickListener(v -> sincronizarPendientesConFirebase());

        btnVolverReporte.setOnClickListener(v -> finish());

        btnCerrarSesionReporte.setOnClickListener(v -> mostrarDialogoCerrarSesion());
    }

    private void mostrarUsuarioActual() {
        String nombreMostrar = !TextUtils.isEmpty(usuarioNombre) ? usuarioNombre : "-";
        String dniMostrar = !TextUtils.isEmpty(usuarioDni) ? " | DNI: " + usuarioDni : "";
        tvUsuarioReporte.setText("Recolector: " + nombreMostrar + dniMostrar);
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
                    etFiltroFecha.setText(fechaSeleccionada);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void cargarRegistros() {
        listaRegistros = registroResiduoDao.obtenerTodosLosRegistros();
        actualizarListaYResumen(listaRegistros);
    }

    private void aplicarFiltros() {
        String fecha = etFiltroFecha.getText().toString().trim();
        String lugar = etFiltroLugar.getText().toString().trim();
        String tipoSeleccionado = spFiltroTipo.getSelectedItem().toString();

        String tipo = "Todos".equals(tipoSeleccionado) ? "" : tipoSeleccionado;

        List<RegistroResiduoEntity> filtrados = registroResiduoDao.filtrarRegistros(fecha, lugar, tipo);
        actualizarListaYResumen(filtrados);

        if (filtrados.isEmpty()) {
            Toast.makeText(this, "No se encontraron registros con esos filtros", Toast.LENGTH_SHORT).show();
        }
    }

    private void limpiarFiltros() {
        etFiltroFecha.setText("");
        etFiltroLugar.setText("");
        spFiltroTipo.setSelection(0);
        cargarRegistros();
        Toast.makeText(this, "Filtros limpiados", Toast.LENGTH_SHORT).show();
    }

    private void actualizarListaYResumen(List<RegistroResiduoEntity> registros) {
        listaVisibleActual = new ArrayList<>(registros);
        adapter = new RegistroResiduoAdapter(this, listaVisibleActual);
        lvReportes.setAdapter(adapter);

        tvResumenCantidad.setText("Registros encontrados: " + registros.size());
        tvResumenPeso.setText(String.format(Locale.getDefault(), "Peso total: %.2f kg", calcularPesoTotal(registros)));
    }

    private double calcularPesoTotal(List<RegistroResiduoEntity> registros) {
        double total = 0.0;
        for (RegistroResiduoEntity registro : registros) {
            total += registro.getPesoTotalKg();
        }
        return total;
    }

    private void generarPdf() {
        if (listaVisibleActual == null || listaVisibleActual.isEmpty()) {
            Toast.makeText(this, "No hay registros para exportar en PDF", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            PdfGenerator pdfGenerator = new PdfGenerator();
            File pdfFile = pdfGenerator.generarReportePdf(this, usuarioNombre, listaVisibleActual);

            Toast.makeText(this, "PDF generado correctamente", Toast.LENGTH_SHORT).show();
            abrirPdf(pdfFile);

        } catch (Exception e) {
            Toast.makeText(this, "Error al generar el PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void abrirPdf(File pdfFile) {
        try {
            Uri pdfUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    pdfFile
            );

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(pdfUri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);

            startActivity(Intent.createChooser(intent, "Abrir PDF"));
        } catch (Exception e) {
            Toast.makeText(this, "No se encontrÃ³ una app para abrir el PDF", Toast.LENGTH_LONG).show();
        }
    }

    private void sincronizarPendientesConFirebase() {
        List<RegistroResiduoEntity> pendientes = registroResiduoDao.obtenerRegistrosPendientesSync();

        if (pendientes.isEmpty()) {
            Toast.makeText(this, "No hay registros pendientes de sincronizaciÃ³n", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSyncFirebase.setEnabled(false);
        sincronizarRegistroRecursivo(pendientes, 0, 0, 0);
    }

    private void sincronizarRegistroRecursivo(List<RegistroResiduoEntity> pendientes,
                                              int index,
                                              int exitos,
                                              int errores) {

        if (index >= pendientes.size()) {
            btnSyncFirebase.setEnabled(true);
            Toast.makeText(
                    this,
                    "SincronizaciÃ³n finalizada. Ã‰xitos: " + exitos + " | Errores: " + errores,
                    Toast.LENGTH_LONG
            ).show();
            cargarRegistros();
            return;
        }

        RegistroResiduoEntity registro = pendientes.get(index);
        List<String> tipos = registroResiduoDao.obtenerTiposPorRegistro(registro.getId());

        firebaseRegistroDataSource.subirRegistro(
                registro,
                usuarioNombre,
                usuarioDni,
                tipos,
                new FirebaseRegistroDataSource.SyncCallback() {
                    @Override
                    public void onSuccess() {
                        registroResiduoDao.marcarRegistroComoSincronizado(registro.getId());
                        sincronizarRegistroRecursivo(pendientes, index + 1, exitos + 1, errores);
                    }

                    @Override
                    public void onError(Exception e) {
                        sincronizarRegistroRecursivo(pendientes, index + 1, exitos, errores + 1);
                    }
                }
        );
    }

    private void mostrarDialogoCerrarSesion() {
        new AlertDialog.Builder(this)
                .setTitle("Cerrar sesiÃ³n")
                .setMessage("Â¿Desea cerrar sesiÃ³n?")
                .setPositiveButton("SÃ­", (dialog, which) -> cerrarSesion())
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