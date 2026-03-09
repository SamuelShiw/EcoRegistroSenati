package com.ecoregistro.app.data.local.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ecoregistro.app.data.local.db.DatabaseHelper;
import com.ecoregistro.app.data.local.db.DbContract;
import com.ecoregistro.app.data.local.entity.RegistroResiduoEntity;

import java.util.ArrayList;
import java.util.List;

public class RegistroResiduoDao {

    private final DatabaseHelper databaseHelper;

    public RegistroResiduoDao(Context context) {
        this.databaseHelper = new DatabaseHelper(context);
    }

    public long insertarRegistroConTipos(RegistroResiduoEntity registro, List<Integer> tiposResiduoIds) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        long registroId = -1;

        try {
            db.beginTransaction();

            ContentValues valuesRegistro = new ContentValues();
            valuesRegistro.put(DbContract.RegistroResiduoTable.COLUMN_USUARIO_ID, registro.getUsuarioId());
            valuesRegistro.put(DbContract.RegistroResiduoTable.COLUMN_LUGAR, registro.getLugar());
            valuesRegistro.put(DbContract.RegistroResiduoTable.COLUMN_FECHA, registro.getFecha());
            valuesRegistro.put(DbContract.RegistroResiduoTable.COLUMN_PESO_TOTAL_KG, registro.getPesoTotalKg());
            valuesRegistro.put(DbContract.RegistroResiduoTable.COLUMN_FOTO_URI, registro.getFotoUri());
            valuesRegistro.put(DbContract.RegistroResiduoTable.COLUMN_ESTADO_SYNC, registro.getEstadoSync());
            valuesRegistro.put(DbContract.RegistroResiduoTable.COLUMN_FECHA_CREACION, registro.getFechaCreacion());

            registroId = db.insert(DbContract.RegistroResiduoTable.TABLE_NAME, null, valuesRegistro);

            if (registroId == -1) {
                return -1;
            }

            for (Integer tipoId : tiposResiduoIds) {
                ContentValues valuesRelacion = new ContentValues();
                valuesRelacion.put(DbContract.RegistroTipoResiduoTable.COLUMN_REGISTRO_ID, registroId);
                valuesRelacion.put(DbContract.RegistroTipoResiduoTable.COLUMN_TIPO_RESIDUO_ID, tipoId);

                long relacionId = db.insert(DbContract.RegistroTipoResiduoTable.TABLE_NAME, null, valuesRelacion);
                if (relacionId == -1) {
                    return -1;
                }
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }

        return registroId;
    }

    public List<RegistroResiduoEntity> obtenerTodosLosRegistros() {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = null;
        List<RegistroResiduoEntity> lista = new ArrayList<>();

        try {
            cursor = db.query(
                    DbContract.RegistroResiduoTable.TABLE_NAME,
                    null,
                    null,
                    null,
                    null,
                    null,
                    DbContract.RegistroResiduoTable.COLUMN_ID + " DESC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    lista.add(mapearRegistro(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return lista;
    }

    public List<RegistroResiduoEntity> obtenerRegistrosPendientesSync() {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = null;
        List<RegistroResiduoEntity> lista = new ArrayList<>();

        try {
            cursor = db.query(
                    DbContract.RegistroResiduoTable.TABLE_NAME,
                    null,
                    DbContract.RegistroResiduoTable.COLUMN_ESTADO_SYNC + " = ?",
                    new String[]{"0"},
                    null,
                    null,
                    DbContract.RegistroResiduoTable.COLUMN_ID + " ASC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    lista.add(mapearRegistro(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return lista;
    }

    public boolean marcarRegistroComoSincronizado(int registroId) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        int filasAfectadas;

        try {
            ContentValues values = new ContentValues();
            values.put(DbContract.RegistroResiduoTable.COLUMN_ESTADO_SYNC, 1);

            filasAfectadas = db.update(
                    DbContract.RegistroResiduoTable.TABLE_NAME,
                    values,
                    DbContract.RegistroResiduoTable.COLUMN_ID + " = ?",
                    new String[]{String.valueOf(registroId)}
            );
        } finally {
            db.close();
        }

        return filasAfectadas > 0;
    }

    public List<RegistroResiduoEntity> filtrarRegistros(String fecha, String lugar, String tipoResiduo) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = null;
        List<RegistroResiduoEntity> lista = new ArrayList<>();

        StringBuilder query = new StringBuilder();
        List<String> args = new ArrayList<>();

        query.append("SELECT DISTINCT rr.* FROM ")
                .append(DbContract.RegistroResiduoTable.TABLE_NAME).append(" rr ")
                .append("LEFT JOIN ").append(DbContract.RegistroTipoResiduoTable.TABLE_NAME).append(" rtr ")
                .append("ON rr.").append(DbContract.RegistroResiduoTable.COLUMN_ID)
                .append(" = rtr.").append(DbContract.RegistroTipoResiduoTable.COLUMN_REGISTRO_ID).append(" ")
                .append("LEFT JOIN ").append(DbContract.TipoResiduoTable.TABLE_NAME).append(" tr ")
                .append("ON rtr.").append(DbContract.RegistroTipoResiduoTable.COLUMN_TIPO_RESIDUO_ID)
                .append(" = tr.").append(DbContract.TipoResiduoTable.COLUMN_ID)
                .append(" WHERE 1=1 ");

        if (fecha != null && !fecha.trim().isEmpty()) {
            query.append(" AND rr.").append(DbContract.RegistroResiduoTable.COLUMN_FECHA).append(" LIKE ? ");
            args.add("%" + fecha.trim() + "%");
        }

        if (lugar != null && !lugar.trim().isEmpty()) {
            query.append(" AND rr.").append(DbContract.RegistroResiduoTable.COLUMN_LUGAR).append(" LIKE ? ");
            args.add("%" + lugar.trim() + "%");
        }

        if (tipoResiduo != null && !tipoResiduo.trim().isEmpty()) {
            query.append(" AND tr.").append(DbContract.TipoResiduoTable.COLUMN_NOMBRE).append(" LIKE ? ");
            args.add("%" + tipoResiduo.trim() + "%");
        }

        query.append(" ORDER BY rr.").append(DbContract.RegistroResiduoTable.COLUMN_ID).append(" DESC ");

        try {
            cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    lista.add(mapearRegistro(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return lista;
    }

    public List<String> obtenerTiposPorRegistro(int registroId) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = null;
        List<String> tipos = new ArrayList<>();

        String query = "SELECT tr." + DbContract.TipoResiduoTable.COLUMN_NOMBRE +
                " FROM " + DbContract.TipoResiduoTable.TABLE_NAME + " tr " +
                "INNER JOIN " + DbContract.RegistroTipoResiduoTable.TABLE_NAME + " rtr " +
                "ON tr." + DbContract.TipoResiduoTable.COLUMN_ID + " = rtr." + DbContract.RegistroTipoResiduoTable.COLUMN_TIPO_RESIDUO_ID +
                " WHERE rtr." + DbContract.RegistroTipoResiduoTable.COLUMN_REGISTRO_ID + " = ? " +
                "ORDER BY tr." + DbContract.TipoResiduoTable.COLUMN_ID + " ASC";

        try {
            cursor = db.rawQuery(query, new String[]{String.valueOf(registroId)});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    tipos.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return tipos;
    }

    private RegistroResiduoEntity mapearRegistro(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.RegistroResiduoTable.COLUMN_ID));
        int usuarioId = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.RegistroResiduoTable.COLUMN_USUARIO_ID));
        String lugar = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.RegistroResiduoTable.COLUMN_LUGAR));
        String fecha = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.RegistroResiduoTable.COLUMN_FECHA));
        double pesoTotalKg = cursor.getDouble(cursor.getColumnIndexOrThrow(DbContract.RegistroResiduoTable.COLUMN_PESO_TOTAL_KG));
        String fotoUri = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.RegistroResiduoTable.COLUMN_FOTO_URI));
        int estadoSync = cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.RegistroResiduoTable.COLUMN_ESTADO_SYNC));
        String fechaCreacion = cursor.getString(cursor.getColumnIndexOrThrow(DbContract.RegistroResiduoTable.COLUMN_FECHA_CREACION));

        return new RegistroResiduoEntity(id, usuarioId, lugar, fecha, pesoTotalKg, fotoUri, estadoSync, fechaCreacion);
    }
}