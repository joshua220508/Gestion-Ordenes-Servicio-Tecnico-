package com.serviciotecnico.services;

import com.serviciotecnico.config.DatabaseConfig;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Genera los reportes en PDF y los abre con el visor del sistema. */
public class ReporteService {

    public File generarReporteGeneral() throws JRException, SQLException, IOException {
        return generar("/reports/reporte_general_ordenes.jrxml", new HashMap<>(), "ordenes_general_");
    }

    public File generarReportePorCliente(int idCliente) throws JRException, SQLException, IOException {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("ID_CLIENTE", idCliente);
        return generar("/reports/reporte_ordenes_por_cliente.jrxml", parametros,
                "ordenes_cliente_" + idCliente + "_");
    }

    private File generar(String recurso, Map<String, Object> parametros, String prefijo)
            throws JRException, SQLException, IOException {
        JasperReport reporte;
        try (InputStream in = ReporteService.class.getResourceAsStream(recurso)) {
            if (in == null) {
                throw new IOException("No se encontró la plantilla " + recurso);
            }
            reporte = JasperCompileManager.compileReport(in);
        }
        JasperPrint print;
        try (Connection con = DatabaseConfig.getConnection()) {
            print = JasperFillManager.fillReport(reporte, parametros, con);
        }
        File pdf = Files.createTempFile(prefijo, ".pdf").toFile();
        pdf.deleteOnExit();
        JasperExportManager.exportReportToPdfFile(print, pdf.getAbsolutePath());
        return pdf;
    }

    /**
     * Abre el PDF. En Linux se usa directamente xdg-open, porque AWT Desktop
     * puede bloquearse al convivir con JavaFX sobre GTK.
     */
    public void abrirPdf(File pdf) throws IOException {
        String so = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        boolean mac = so.contains("mac");
        boolean windows = so.contains("win");

        if (mac || windows) {
            try {
                if (Desktop.isDesktopSupported()
                        && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                    Desktop.getDesktop().open(pdf);
                    return;
                }
            } catch (IOException | RuntimeException e) {
                System.err.println("Desktop.open falló, se usa el comando del sistema: " + e);
            }
        }

        String ruta = pdf.getAbsolutePath();
        ProcessBuilder pb;
        if (mac) {
            pb = new ProcessBuilder("open", ruta);
        } else if (windows) {
            // El "" es el título de ventana que espera "start"
            pb = new ProcessBuilder("cmd", "/c", "start", "\"\"", ruta);
        } else {
            pb = new ProcessBuilder("xdg-open", ruta);
        }
        pb.redirectOutput(ProcessBuilder.Redirect.DISCARD)
          .redirectError(ProcessBuilder.Redirect.DISCARD)
          .start();
    }
}
