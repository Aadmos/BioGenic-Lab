package cl.jeremy.laboratorio.controller;

import cl.jeremy.laboratorio.dao.MuestraDAO;
import cl.jeremy.laboratorio.model.Investigador;
import cl.jeremy.laboratorio.model.MuestraBiologica;
import cl.jeremy.laboratorio.model.MuestraMutagenica;
import cl.jeremy.laboratorio.model.MuestraViral;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtCepa;
    @FXML private TextField txtNivel;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<Investigador> cmbInvestigador;

    @FXML private CheckBox chkNuevoInv;
    @FXML private VBox boxNuevoInv;
    @FXML private TextField txtInvId;
    @FXML private TextField txtInvNombre;
    @FXML private TextField txtInvEsp;

    @FXML private VBox boxViral;
    @FXML private TextField txtTasaContagio;
    @FXML private CheckBox chkCrio;

    @FXML private VBox boxMutagenica;
    @FXML private TextField txtMasaOrganica;
    @FXML private ComboBox<String> cmbTejido;

    private MuestraDAO dao;
    private MuestraBiologica muestraEditar;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("MuestraViral", "MuestraMutagenica"));
        cmbTipo.setValue("MuestraViral");

        cmbTejido.setItems(FXCollections.observableArrayList(MuestraMutagenica.TEJIDOS_VALIDOS));
        cmbTejido.setValue("Dérmico");

        cmbTipo.valueProperty().addListener((obs, o, n) -> actualizarCamposPorTipo());
        chkNuevoInv.selectedProperty().addListener((obs, o, n) -> {
            boxNuevoInv.setDisable(!n);
            cmbInvestigador.setDisable(n);
        });

        actualizarCamposPorTipo();
    }

    public void setDatos(MuestraDAO dao, MuestraBiologica muestraEditar) {
        this.dao = dao;
        this.muestraEditar = muestraEditar;
        cmbInvestigador.setItems(FXCollections.observableArrayList(dao.listarInvestigadores()));

        if (muestraEditar == null) {
            cmbEstado.setItems(FXCollections.observableArrayList("Cuarentena"));
            cmbEstado.setValue("Cuarentena");
            cmbEstado.setDisable(true);
        } else {
            txtCodigo.setText(muestraEditar.getCodigo());
            txtCodigo.setDisable(true);
            cmbTipo.setValue(muestraEditar.getTipo());
            cmbTipo.setDisable(true);

            txtCepa.setText(muestraEditar.getNombreCepa());
            txtNivel.setText(String.valueOf(muestraEditar.getNivelPeligro()));
            cmbInvestigador.setValue(muestraEditar.getInvestigador());

            int idxActual = MuestraBiologica.ESTADOS_VALIDOS.indexOf(muestraEditar.getEstado());
            if (idxActual + 1 < MuestraBiologica.ESTADOS_VALIDOS.size()) {
                cmbEstado.setItems(FXCollections.observableArrayList(
                        muestraEditar.getEstado(),
                        MuestraBiologica.ESTADOS_VALIDOS.get(idxActual + 1)
                ));
            } else {
                cmbEstado.setItems(FXCollections.observableArrayList(muestraEditar.getEstado()));
            }
            cmbEstado.setValue(muestraEditar.getEstado());

            if (muestraEditar instanceof MuestraViral mv) {
                txtTasaContagio.setText(String.valueOf(mv.getTasaContagio()));
                chkCrio.setSelected(mv.isRequiereCrio());
            } else if (muestraEditar instanceof MuestraMutagenica mm) {
                txtMasaOrganica.setText(String.valueOf(mm.getMasaOrganica()));
                cmbTejido.setValue(mm.getTipoTejido());
            }
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esViral = "MuestraViral".equals(cmbTipo.getValue());
        boxViral.setDisable(!esViral);
        boxMutagenica.setDisable(esViral);
    }

    @FXML
    private void onGuardar() {
        try {
            Investigador inv;
            if (chkNuevoInv.isSelected()) {
                inv = new Investigador(txtInvId.getText(), txtInvNombre.getText(), txtInvEsp.getText());
                dao.guardarInvestigador(inv);
            } else {
                inv = cmbInvestigador.getValue();
            }

            String codigo = txtCodigo.getText();
            if (muestraEditar == null && dao.existeCodigo(codigo)) {
                throw new IllegalArgumentException("Ya existe una muestra con el código " + codigo);
            }

            int nivel = Integer.parseInt(txtNivel.getText().trim());
            MuestraBiologica muestra;

            if ("MuestraViral".equals(cmbTipo.getValue())) {
                double tasa = Double.parseDouble(txtTasaContagio.getText().trim());
                muestra = new MuestraViral(codigo, txtCepa.getText(), nivel,
                        cmbEstado.getValue(), inv, tasa, chkCrio.isSelected());
            } else {
                double masa = Double.parseDouble(txtMasaOrganica.getText().trim());
                muestra = new MuestraMutagenica(codigo, txtCepa.getText(), nivel,
                        cmbEstado.getValue(), inv, masa, cmbTejido.getValue());
            }

            if (muestraEditar == null) {
                dao.guardar(muestra);
            } else {
                dao.actualizar(muestra);
            }

            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarError("Verifique que nivel, tasa o masa contengan números válidos.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR, mensaje, ButtonType.OK);
        alert.setHeaderText("Error de validación");
        alert.showAndWait();
    }
}