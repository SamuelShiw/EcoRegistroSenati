package com.ecoregistro.app.data.local.db;

public final class DbContract {

    private DbContract() {
    }

    public static final String DATABASE_NAME = "ecoregistro.db";
    public static final int DATABASE_VERSION = 1;

    public static final class UsuarioTable {
        public static final String TABLE_NAME = "usuarios";

        public static final String COLUMN_ID = "id";
        public static final String COLUMN_DNI = "dni";
        public static final String COLUMN_NOMBRE = "nombre";
        public static final String COLUMN_PASSWORD = "password";
        public static final String COLUMN_ACTIVO = "activo";

        private UsuarioTable() {
        }
    }

    public static final class RegistroResiduoTable {
        public static final String TABLE_NAME = "registros_residuos";

        public static final String COLUMN_ID = "id";
        public static final String COLUMN_USUARIO_ID = "usuario_id";
        public static final String COLUMN_LUGAR = "lugar";
        public static final String COLUMN_FECHA = "fecha";
        public static final String COLUMN_PESO_TOTAL_KG = "peso_total_kg";
        public static final String COLUMN_FOTO_URI = "foto_uri";
        public static final String COLUMN_ESTADO_SYNC = "estado_sync";
        public static final String COLUMN_FECHA_CREACION = "fecha_creacion";

        private RegistroResiduoTable() {
        }
    }

    public static final class TipoResiduoTable {
        public static final String TABLE_NAME = "tipos_residuo";

        public static final String COLUMN_ID = "id";
        public static final String COLUMN_NOMBRE = "nombre";
        public static final String COLUMN_DESCRIPCION = "descripcion";

        private TipoResiduoTable() {
        }
    }

    public static final class RegistroTipoResiduoTable {
        public static final String TABLE_NAME = "registro_tipo_residuo";

        public static final String COLUMN_ID = "id";
        public static final String COLUMN_REGISTRO_ID = "registro_id";
        public static final String COLUMN_TIPO_RESIDUO_ID = "tipo_residuo_id";

        private RegistroTipoResiduoTable() {
        }
    }
}