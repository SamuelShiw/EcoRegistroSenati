package com.ecoregistro.app.data.local.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ecoregistro.app.data.local.db.DatabaseHelper;
import com.ecoregistro.app.data.local.db.DbContract;
import com.ecoregistro.app.data.local.entity.UsuarioEntity;

public class UsuarioDao {

    private final DatabaseHelper databaseHelper;

    public UsuarioDao(Context context) {
        this.databaseHelper = new DatabaseHelper(context);
    }

    public long insertarUsuario(UsuarioEntity usuario) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        long resultado;

        try {
            ContentValues values = new ContentValues();
            values.put(DbContract.UsuarioTable.COLUMN_DNI, usuario.getDni());
            values.put(DbContract.UsuarioTable.COLUMN_NOMBRE, usuario.getNombre());
            values.put(DbContract.UsuarioTable.COLUMN_PASSWORD, usuario.getPassword());
            values.put(DbContract.UsuarioTable.COLUMN_ACTIVO, usuario.getActivo());

            resultado = db.insert(DbContract.UsuarioTable.TABLE_NAME, null, values);
        } finally {
            db.close();
        }

        return resultado;
    }

    public boolean existeUsuarioPorDni(String dni) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = null;
        boolean existe = false;

        try {
            cursor = db.query(
                    DbContract.UsuarioTable.TABLE_NAME,
                    new String[]{DbContract.UsuarioTable.COLUMN_ID},
                    DbContract.UsuarioTable.COLUMN_DNI + " = ?",
                    new String[]{dni},
                    null,
                    null,
                    null
            );

            if (cursor != null && cursor.moveToFirst()) {
                existe = true;
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return existe;
    }

    public UsuarioEntity iniciarSesion(String dni, String password) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = null;
        UsuarioEntity usuario = null;

        try {
            cursor = db.query(
                    DbContract.UsuarioTable.TABLE_NAME,
                    null,
                    DbContract.UsuarioTable.COLUMN_DNI + " = ? AND "
                            + DbContract.UsuarioTable.COLUMN_PASSWORD + " = ? AND "
                            + DbContract.UsuarioTable.COLUMN_ACTIVO + " = 1",
                    new String[]{dni, password},
                    null,
                    null,
                    null
            );

            if (cursor != null && cursor.moveToFirst()) {
                usuario = mapearUsuario(cursor);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return usuario;
    }

    public UsuarioEntity obtenerUsuarioPorDni(String dni) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = null;
        UsuarioEntity usuario = null;

        try {
            cursor = db.query(
                    DbContract.UsuarioTable.TABLE_NAME,
                    null,
                    DbContract.UsuarioTable.COLUMN_DNI + " = ?",
                    new String[]{dni},
                    null,
                    null,
                    null
            );

            if (cursor != null && cursor.moveToFirst()) {
                usuario = mapearUsuario(cursor);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return usuario;
    }

    private UsuarioEntity mapearUsuario(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.UsuarioTable.COLUMN_ID));
        String dni = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.UsuarioTable.COLUMN_DNI));
        String nombre = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.UsuarioTable.COLUMN_NOMBRE));
        String password = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.UsuarioTable.COLUMN_PASSWORD));
        int activo = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.UsuarioTable.COLUMN_ACTIVO));

        return new UsuarioEntity(id, dni, nombre, password, activo);
    }
}