package cl.jeremy.laboratorio.controller;

import cl.jeremy.laboratorio.dao.MuestraDAO;
import cl.jeremy.laboratorio.dao.MuestraDAOMySQLImpl;
import cl.jeremy.laboratorio.model.MuestraBiologica;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<MuestraBiologica> tablaMuestras;
    @FXML private TableColumn<MuestraBiologica, String> colCodigo;
    @FXML private TableColumn<MuestraBiologica, String> colTipo;
    @FXML private TableColumn<MuestraBiologica, String> colCepa;
    @FXML private TableColumn<MuestraBiologica, String> colInvestigador;
    @FXML private TableColumn<MuestraBiologica, String> colEstado;
    @FXML private TableColumn<MuestraBiologica, Number> colRiesgo;
    @FXML private Label lblTotalMuestras;
    @FXML private Label lblSumaRiesgo;

    private final MuestraDAO dao = new MuestraDAOMySQLImpl();
    private final ObservableList<MuestraBiologica> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<MuestraBiologica> listaFiltrada;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCepa.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCepa()));
        colInvestigador.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getInvestigador().getNombreCompleto()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colRiesgo.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calcularIndiceRiesgo()));

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "MuestraViral", "MuestraMutagenica"));
        cmbFiltroTipo.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tablaMuestras.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldV, newV) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldV, newV) -> aplicarFiltros());

        cargarDatos();
    }

    private void cargarDatos() {
        listaMaestra.setAll(dao.listarTodas());
        actualizarIndicadores();
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().toLowerCase().trim();
        String tipoSel = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(m -> {
            boolean coincideTipo = "Todos".equals(tipoSel) || m.getTipo().equals(tipoSel);
            boolean coincideTexto = texto.isEmpty()
                    || m.getCodigo().toLowerCase().contains(texto)
                    || m.getInvestigador().getNombreCompleto().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
    }

    private void actualizarIndicadores() {
        lblTotalMuestras.setText("Muestras registradas: " + listaMaestra.size());
        double suma = listaMaestra.stream().mapToDouble(MuestraBiologica::calcularIndiceRiesgo).sum();
        lblSumaRiesgo.setText(String.format("Riesgo acumulado: %.1f pts", suma));
    }

    @FXML
    private void onNuevaMuestra() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarMuestra() {
        MuestraBiologica seleccionada = tablaMuestras.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Seleccione una muestra de la tabla para editar.");
            return;
        }
        if ("Neutralizada".equals(seleccionada.getEstado())) {
            mostrarAlerta("Una muestra en estado 'Neutralizada' no puede editarse.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarMuestra() {
        MuestraBiologica seleccionada = tablaMuestras.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Seleccione una muestra de la tabla para eliminar.");
            return;
        }
        if ("Neutralizada".equals(seleccionada.getEstado())) {
            mostrarAlerta("Una muestra en estado 'Neutralizada' no puede eliminarse.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar permanentemente la muestra " + seleccionada.getCodigo() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirmar eliminación biológica");
        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            dao.eliminar(seleccionada.getCodigo());
            cargarDatos();
        }
    }

    private void abrirFormulario(MuestraBiologica muestraEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/jeremy/laboratorio/form-view.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("/cl/jeremy/laboratorio/css/styles.css").toExternalForm());

            FormController controller = loader.getController();
            controller.setDatos(dao, muestraEditar);

            Stage stage = new Stage();
            stage.setTitle(muestraEditar == null ? "Registrar Muestra" : "Editar Muestra");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            cargarDatos();
        } catch (Exception e) {
            mostrarAlerta("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}