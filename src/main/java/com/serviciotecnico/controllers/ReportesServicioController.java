package com.serviciotecnico.controllers;

import com.serviciotecnico.dao.ClienteDAO;
import com.serviciotecnico.dao.OrdenServicioDAO;
import com.serviciotecnico.models.Cliente;
import com.serviciotecnico.models.OrdenServicio;
import com.serviciotecnico.services.ReporteService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class ReportesServicioController {

    @FXML private TextField txtIdCliente;
    @FXML private Button btnReporteGeneral;
    @FXML private Button btnReporteCliente;
    @FXML private ProgressIndicator progreso;
    @FXML private Label lblEstado;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final OrdenServicioDAO ordenDAO = new OrdenServicioDAO();
    private final ReporteService reporteService = new ReporteService();

    private enum EstadoReporteCliente {
        NO_EXISTE,
        SIN_ORDENES,
        GENERADO
    }

    private record ResultadoReporteCliente(EstadoReporteCliente estado, String mensaje) {}

    @FXML
    private void initialize() {
        // Permite presionar Enter dentro del campo ID para disparar el reporte por cliente
        txtIdCliente.setOnAction(e -> generarReporteCliente());
        lblEstado.setText("Listo.");
    }

    @FXML
    private void generarReporteGeneral() {
        // Funciona independientemente de lo que esté escrito en txtIdCliente
        ejecutar("Generando reporte general...", () -> {
            File pdf = reporteService.generarReporteGeneral();
            return abrir(pdf);
        }, this::reporteListo);
    }

    @FXML
    private void generarReporteCliente() {
        String entrada = txtIdCliente.getText() == null ? "" : txtIdCliente.getText().trim();

        // 1. Validar entrada vacía
        if (entrada.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "ID requerido",
                    "Debe ingresar el ID del cliente antes de generar el reporte.");
            txtIdCliente.requestFocus();
            return;
        }

        // 2. Validar que sea un número entero positivo
        final int idCliente;
        try {
            idCliente = Integer.parseInt(entrada);
            if (idCliente <= 0) {
                alerta(Alert.AlertType.WARNING, "ID inválido",
                        "El ID del cliente debe ser un número entero positivo mayor que cero.");
                txtIdCliente.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            alerta(Alert.AlertType.WARNING, "ID inválido",
                    "El ID del cliente debe ser un valor numérico entero (sin letras ni decimales).");
            txtIdCliente.requestFocus();
            return;
        }

        // 3. Verificar existencia en BD, verificar órdenes y generar reporte
        ejecutar("Consultando cliente y generando reporte...", () -> {
            Optional<Cliente> clienteOpt = clienteDAO.listarTodos().stream()
                    .filter(c -> Integer.valueOf(idCliente).equals(c.getIdCliente()))
                    .findFirst();

            if (clienteOpt.isEmpty()) {
                return new ResultadoReporteCliente(
                        EstadoReporteCliente.NO_EXISTE,
                        "No existe ningún cliente registrado con el ID " + idCliente + "."
                );
            }

            Cliente cliente = clienteOpt.get();
            List<OrdenServicio> ordenes = ordenDAO.listarPorCliente(idCliente);

            if (ordenes.isEmpty()) {
                return new ResultadoReporteCliente(
                        EstadoReporteCliente.SIN_ORDENES,
                        "El cliente " + cliente.getNombre() + " (ID " + idCliente
                                + ") no tiene órdenes de servicio registradas."
                );
            }

            File pdf = reporteService.generarReportePorCliente(idCliente);
            return new ResultadoReporteCliente(EstadoReporteCliente.GENERADO, abrir(pdf));

        }, resultado -> {
            switch (resultado.estado()) {
                case NO_EXISTE -> {
                    lblEstado.setText("Cliente no encontrado.");
                    alerta(Alert.AlertType.WARNING, "Cliente no encontrado", resultado.mensaje());
                }
                case SIN_ORDENES -> {
                    lblEstado.setText("Cliente sin órdenes registradas.");
                    alerta(Alert.AlertType.INFORMATION, "Cliente sin órdenes", resultado.mensaje());
                }
                case GENERADO -> reporteListo(resultado.mensaje());
            }
        });
    }

    /** Abre el PDF; si el visor falla, informa dónde quedó el archivo. */
    private String abrir(File pdf) {
        try {
            reporteService.abrirPdf(pdf);
            return "Reporte generado: " + pdf.getAbsolutePath();
        } catch (IOException e) {
            return "Reporte generado, pero no se pudo abrir. Ábralo manualmente: "
                    + pdf.getAbsolutePath();
        }
    }

    private void reporteListo(String mensaje) {
        lblEstado.setText(mensaje);
        alerta(Alert.AlertType.INFORMATION, "Reporte generado", mensaje);
    }

    /** Ejecuta el trabajo en segundo plano; los handlers corren en el hilo de JavaFX. */
    private <T> void ejecutar(String estado, Callable<T> trabajo, Consumer<T> alTerminar) {
        Task<T> tarea = new Task<>() {
            @Override
            protected T call() throws Exception {
                return trabajo.call();
            }
        };
        tarea.setOnSucceeded(e -> {
            ocupado(false);
            alTerminar.accept(tarea.getValue());
        });
        tarea.setOnFailed(e -> {
            ocupado(false);
            Throwable error = tarea.getException();
            error.printStackTrace();
            lblEstado.setText("Ocurrió un error.");
            String detalle = (error.getMessage() != null && !error.getMessage().isBlank())
                    ? error.getMessage()
                    : error.getClass().getSimpleName();
            alerta(Alert.AlertType.ERROR, "Error", detalle);
        });
        ocupado(true);
        lblEstado.setText(estado);
        Thread hilo = new Thread(tarea, "tarea-reportes");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void ocupado(boolean valor) {
        progreso.setVisible(valor);
        txtIdCliente.setDisable(valor);
        btnReporteGeneral.setDisable(valor);
        btnReporteCliente.setDisable(valor);
    }

    private void alerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}