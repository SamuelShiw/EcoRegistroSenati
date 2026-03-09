package com.ecoregistro.app.utils;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;

public class ImageUtils {

    private ImageUtils() {
    }

    public static File crearArchivoImagen(Context context) throws IOException {
        String fileName = "ECO_" + DateUtils.obtenerTimestampArchivo() + "_";
        File storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        if (storageDir == null) {
            throw new IOException("No se pudo acceder al directorio de imÃ¡genes");
        }

        return File.createTempFile(fileName, ".jpg", storageDir);
    }

    public static Uri obtenerUriParaArchivo(Context context, File file) {
        return FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".provider",
                file
        );
    }
}