package com.ecoregistro.app.data.local.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(@Nullable Context context) {
        super(context, DbContract.DATABASE_NAME, null, DbContract.DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(createUsuariosTable());
        db.execSQL(createTiposResiduoTable());
        db.execSQL(createRegistrosResiduosTable());
        db.execSQL(createRegistroTipoResiduoTable());

        insertarTiposResiduoIniciales(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + DbContract.RegistroTipoResiduoTable.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + DbContract.RegistroResiduoTable.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + DbContract.TipoResiduoTable.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + DbContract.UsuarioTable.TABLE_NAME);
        onCreate(db);
    }

    private String createUsuariosTable() {
        return "CREATE TABLE " + DbContract.UsuarioTable.TABLE_NAME + " ("
                + DbContract.UsuarioTable.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + DbContract.UsuarioTable.COLUMN_DNI + " TEXT NOT NULL UNIQUE, "
                + DbContract.UsuarioTable.COLUMN_NOMBRE + " TEXT NOT NULL, "
                + DbContract.UsuarioTable.COLUMN_PASSWORD + " TEXT NOT NULL, "
                + DbContract.UsuarioTable.COLUMN_ACTIVO + " INTEGER NOT NULL DEFAULT 1"
                + ");";
    }

    private String createTiposResiduoTable() {
        return "CREATE TABLE " + DbContract.TipoResiduoTable.TABLE_NAME + " ("
                + DbContract.TipoResiduoTable.COLUMN_ID + " INTEGER PRIMARY KEY, "
                + DbContract.TipoResiduoTable.COLUMN_NOMBRE + " TEXT NOT NULL, "
                + DbContract.TipoResiduoTable.COLUMN_DESCRIPCION + " TEXT"
                + ");";
    }

    private String createRegistrosResiduosTable() {
        return "CREATE TABLE " + DbContract.RegistroResiduoTable.TABLE_NAME + " ("
                + DbContract.RegistroResiduoTable.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + DbContract.RegistroResiduoTable.COLUMN_USUARIO_ID + " INTEGER NOT NULL, "
                + DbContract.RegistroResiduoTable.COLUMN_LUGAR + " TEXT NOT NULL, "
                + DbContract.RegistroResiduoTable.COLUMN_FECHA + " TEXT NOT NULL, "
                + DbContract.RegistroResiduoTable.COLUMN_PESO_TOTAL_KG + " REAL NOT NULL, "
                + DbContract.RegistroResiduoTable.COLUMN_FOTO_URI + " TEXT NOT NULL, "
                + DbContract.RegistroResiduoTable.COLUMN_ESTADO_SYNC + " INTEGER NOT NULL DEFAULT 0, "
                + DbContract.RegistroResiduoTable.COLUMN_FECHA_CREACION + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + DbContract.RegistroResiduoTable.COLUMN_USUARIO_ID + ") REFERENCES "
                + DbContract.UsuarioTable.TABLE_NAME + "(" + DbContract.UsuarioTable.COLUMN_ID + ")"
                + ");";
    }

    private String createRegistroTipoResiduoTable() {
        return "CREATE TABLE " + DbContract.RegistroTipoResiduoTable.TABLE_NAME + " ("
                + DbContract.RegistroTipoResiduoTable.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + DbContract.RegistroTipoResiduoTable.COLUMN_REGISTRO_ID + " INTEGER NOT NULL, "
                + DbContract.RegistroTipoResiduoTable.COLUMN_TIPO_RESIDUO_ID + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + DbContract.RegistroTipoResiduoTable.COLUMN_REGISTRO_ID + ") REFERENCES "
                + DbContract.RegistroResiduoTable.TABLE_NAME + "(" + DbContract.RegistroResiduoTable.COLUMN_ID + "), "
                + "FOREIGN KEY(" + DbContract.RegistroTipoResiduoTable.COLUMN_TIPO_RESIDUO_ID + ") REFERENCES "
                + DbContract.TipoResiduoTable.TABLE_NAME + "(" + DbContract.TipoResiduoTable.COLUMN_ID + ")"
                + ");";
    }

    private void insertarTiposResiduoIniciales(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + DbContract.TipoResiduoTable.TABLE_NAME + " ("
                + DbContract.TipoResiduoTable.COLUMN_ID + ", "
                + DbContract.TipoResiduoTable.COLUMN_NOMBRE + ", "
                + DbContract.TipoResiduoTable.COLUMN_DESCRIPCION + ") VALUES "
                + "(1, 'OrgÃ¡nicos', 'Restos de comida, cafÃ© y jardinerÃ­a'), "
                + "(2, 'Papel y CartÃ³n', 'PeriÃ³dicos, revistas y cajas'), "
                + "(3, 'Vidrio', 'Botellas y frascos de cristal'), "
                + "(4, 'Metales', 'Latas de aluminio y acero'), "
                + "(5, 'PlÃ¡sticos', 'Envases de todo tipo'), "
                + "(6, 'Tetrapak', 'Cartones de leche y jugos'), "
                + "(7, 'Resto / No Reciclables', 'Toallas sanitarias, colillas y paÃ±ales');");
    }
}