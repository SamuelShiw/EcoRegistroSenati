package com.ecoregistro.app.utils;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;

import com.ecoregistro.app.data.local.dao.RegistroResiduoDao;
import com.ecoregistro.app.data.local.entity.RegistroResiduoEntity;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PdfGenerator {

    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int START_X = 40;
    private static final int START_Y = 50;
    private static final int LINE_HEIGHT = 22;
    private static final int BOTTOM_MARGIN = 60;

    public File generarReportePdf(Context context,
                                  String nombreRecolector,
                                  List<RegistroResiduoEntity> registros) throws Exception {

        PdfDocument document = new PdfDocument();
        RegistroResiduoDao registroResiduoDao = new RegistroResiduoDao(context);

        Paint titlePaint = new Paint();
        titlePaint.setFakeBoldText(true);
        titlePaint.setTextSize(20f);

        Paint subtitlePaint = new Paint();
        subtitlePaint.setFakeBoldText(true);
        subtitlePaint.setTextSize(13f);

        Paint textPaint = new Paint();
        textPaint.setTextSize(11f);

        int pageNumber = 1;
        PdfDocument.Page page = iniciarPagina(document, pageNumber);
        android.graphics.Canvas canvas = page.getCanvas();

        int y = START_Y;

        canvas.drawText("EcoRegistro - Reporte de jornada", START_X, y, titlePaint);
        y += 30;

        String fechaGeneracion = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                .format(new Date());

        canvas.drawText("Recolector: " + (nombreRecolector != null ? nombreRecolector : "-"), START_X, y, textPaint);
        y += LINE_HEIGHT;
        canvas.drawText("Fecha de generaciÃ³n: " + fechaGeneracion, START_X, y, textPaint);
        y += LINE_HEIGHT;

        double pesoTotal = calcularPesoTotal(registros);
        canvas.drawText("Registros encontrados: " + registros.size(), START_X, y, textPaint);
        y += LINE_HEIGHT;
        canvas.drawText(String.format(Locale.getDefault(), "Peso total: %.2f kg", pesoTotal), START_X, y, textPaint);
        y += 30;

        canvas.drawText("Detalle de registros", START_X, y, subtitlePaint);
        y += 25;

        for (int i = 0; i < registros.size(); i++) {
            RegistroResiduoEntity registro = registros.get(i);
            List<String> tipos = registroResiduoDao.obtenerTiposPorRegistro(registro.getId());
            String tiposTexto = String.join(", ", tipos);

            String[] bloque = new String[]{
                    "Registro #" + (i + 1),
                    "Fecha: " + safeText(registro.getFecha()),
                    "Lugar: " + safeText(registro.getLugar()),
                    String.format(Locale.getDefault(), "Peso: %.2f kg", registro.getPesoTotalKg()),
                    "Tipos: " + safeText(tiposTexto),
                    "----------------------------------------"
            };

            for (String linea : bloque) {
                if (y > PAGE_HEIGHT - BOTTOM_MARGIN) {
                    document.finishPage(page);
                    pageNumber++;
                    page = iniciarPagina(document, pageNumber);
                    canvas = page.getCanvas();
                    y = START_Y;
                }

                for (String wrappedLine : wrapText(linea, 80)) {
                    if (y > PAGE_HEIGHT - BOTTOM_MARGIN) {
                        document.finishPage(page);
                        pageNumber++;
                        page = iniciarPagina(document, pageNumber);
                        canvas = page.getCanvas();
                        y = START_Y;
                    }
                    canvas.drawText(wrappedLine, START_X, y, textPaint);
                    y += LINE_HEIGHT;
                }
            }
        }

        document.finishPage(page);

        File pdfDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (pdfDir == null) {
            throw new Exception("No se pudo acceder al directorio de documentos");
        }

        if (!pdfDir.exists()) {
            boolean created = pdfDir.mkdirs();
            if (!created) {
                throw new Exception("No se pudo crear el directorio de documentos");
            }
        }

        String fileName = "Reporte_EcoRegistro_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) +
                ".pdf";

        File pdfFile = new File(pdfDir, fileName);

        FileOutputStream outputStream = new FileOutputStream(pdfFile);
        document.writeTo(outputStream);
        outputStream.flush();
        outputStream.close();
        document.close();

        return pdfFile;
    }

    private PdfDocument.Page iniciarPagina(PdfDocument document, int pageNumber) {
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                PAGE_WIDTH,
                PAGE_HEIGHT,
                pageNumber
        ).create();

        return document.startPage(pageInfo);
    }

    private double calcularPesoTotal(List<RegistroResiduoEntity> registros) {
        double total = 0.0;
        for (RegistroResiduoEntity registro : registros) {
            total += registro.getPesoTotalKg();
        }
        return total;
    }

    private String safeText(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }

    private String[] wrapText(String text, int maxChars) {
        if (text == null) {
            return new String[]{"-"};
        }

        if (text.length() <= maxChars) {
            return new String[]{text};
        }

        java.util.List<String> lines = new java.util.ArrayList<>();
        String remaining = text;

        while (remaining.length() > maxChars) {
            int breakIndex = remaining.lastIndexOf(' ', maxChars);
            if (breakIndex <= 0) {
                breakIndex = maxChars;
            }
            lines.add(remaining.substring(0, breakIndex).trim());
            remaining = remaining.substring(breakIndex).trim();
        }

        if (!remaining.isEmpty()) {
            lines.add(remaining);
        }

        return lines.toArray(new String[0]);
    }
}