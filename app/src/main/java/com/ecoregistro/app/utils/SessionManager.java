package com.ecoregistro.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "ecoregistro_session";
    private static final String KEY_SESION_ACTIVA = "sesion_activa";
    private static final String KEY_USUARIO_ID = "usuario_id";
    private static final String KEY_USUARIO_NOMBRE = "usuario_nombre";
    private static final String KEY_USUARIO_DNI = "usuario_dni";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void guardarSesion(int usuarioId, String usuarioNombre, String usuarioDni) {
        preferences.edit()
                .putBoolean(KEY_SESION_ACTIVA, true)
                .putInt(KEY_USUARIO_ID, usuarioId)
                .putString(KEY_USUARIO_NOMBRE, usuarioNombre)
                .putString(KEY_USUARIO_DNI, usuarioDni)
                .apply();
    }

    public boolean haySesionActiva() {
        return preferences.getBoolean(KEY_SESION_ACTIVA, false);
    }

    public int getUsuarioId() {
        return preferences.getInt(KEY_USUARIO_ID, -1);
    }

    public String getUsuarioNombre() {
        return preferences.getString(KEY_USUARIO_NOMBRE, "");
    }

    public String getUsuarioDni() {
        return preferences.getString(KEY_USUARIO_DNI, "");
    }

    public void cerrarSesion() {
        preferences.edit().clear().apply();
    }
}