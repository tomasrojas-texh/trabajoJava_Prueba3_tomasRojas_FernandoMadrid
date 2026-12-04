package com.taller.controller;

import com.taller.dao.RepuestoDAOImpl;
import com.taller.exception.RepuestoException;
import com.taller.model.Filtro;
import com.taller.model.Neumatico;
import com.taller.model.Repuesto;
import com.taller.repository.RepuestoRepository;
import com.taller.repository.RepuestoRepositoryImpl;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.time.Year;
import java.util.Optional;

public class RepuestoController {

    private static final String TIPO_FILTRO = "Filtro";
    private static final String TIPO_NEUMATICO = "Neumatico";

    // Formulario
    @FXML private TextField txtId;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPrecio;
    @FXML private CheckBox chkOriginal;
    @FXML private VBox boxFiltro;
    @FXML private CheckBox chkReutilizable;
    @FXML private ComboBox<String> cmbTipoFiltro;
    @FXML private VBox boxNeumatico;
    @FXML private CheckBox chkRadial;
    @FXML private ComboBox<String> cmbRodado;
    @FXML private TextField txtBuscarId;

    // Botones
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;

    // Tabla
    @FXML private TableView<Repuesto> tablaRepuestos;
    @FXML private TableColumn<Repuesto, String> colId;
    @FXML private TableColumn<Repuesto, String> colTipo;
    @FXML private TableColumn<Repuesto, String> colDescripcion;
    @FXML private TableColumn<Repuesto, String> colOriginal;
    @FXML private TableColumn<Repuesto, String> colAnio;
    @FXML private TableColumn<Repuesto, String> colPrecio;
    @FXML private TableColumn<Repuesto, String> colDetalle;
    @FXML private TableColumn<Repuesto, String> colCompatibilidad;

    private final RepuestoRepository repository =
            new RepuestoRepositoryImpl(new RepuestoDAOImpl());

    private final ObservableList<Repuesto> datos = FXCollections.observableArrayList();
    private Repuesto seleccionado;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_FILTRO, TIPO_NEUMATICO));
        cmbTipoFiltro.setItems(FXCollections.observableArrayList(Filtro.TIPOS_FILTRO));
        cmbRodado.setItems(FXCollections.observableArrayList(Neumatico.RODADOS));
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposSegunTipo());

        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colOriginal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEsOriginal() ? "Sí" : "No"));
        colAnio.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getAnioModeloCompatible())));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getPrecio())));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        // Campo calculado: NO se persiste en la base de datos
        colCompatibilidad.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAnioModeloCompatible() < 2010 ? "Vehículo Antiguo" : "Vehículo Moderno"));

        tablaRepuestos.setItems(datos);
        tablaRepuestos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                seleccionar(nuevo);
            }
        });

        cargarTabla();
    }

    // ------------------------------------------------------------------ acciones

    @FXML
    private void onCrear() {
        try {
            Repuesto nuevo = leerFormulario(null);
            repository.crear(nuevo);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Repuesto creado", "Se creó el repuesto con ID " + nuevo.getId() + ".");
            limpiarFormulario();
            cargarTabla();
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (RepuestoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        if (seleccionado == null) {
            return;
        }
        try {
            Repuesto modificado = leerFormulario(seleccionado.getId());
            if (!confirmar("Actualizar", "¿Desea guardar los cambios del repuesto " + seleccionado.getId() + "?")) {
                return;
            }
            repository.actualizar(modificado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Repuesto actualizado", "Los cambios se guardaron correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (RepuestoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        if (seleccionado == null) {
            return;
        }
        if (!confirmar("Eliminar", "¿Está seguro de eliminar el repuesto " + seleccionado.getId() + "?")) {
            return;
        }
        try {
            repository.eliminarPorId(seleccionado.getId());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Repuesto eliminado", "El repuesto fue eliminado.");
            limpiarFormulario();
            cargarTabla();
        } catch (RepuestoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
    }

    @FXML
    private void onListar() {
        cargarTabla();
    }

    @FXML
    private void onBuscar() {
        String texto = txtBuscarId.getText() == null ? "" : txtBuscarId.getText().trim();
        long id;
        try {
            id = Long.parseLong(texto);
            if (id <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "ID inválido", "Ingrese un ID numérico mayor que 0.");
            return;
        }
        try {
            Optional<Repuesto> encontrado = repository.mostrarPorId(id);
            if (encontrado.isPresent()) {
                tablaRepuestos.getSelectionModel().clearSelection();
                seleccionar(encontrado.get());
            } else {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Sin resultados", "No existe un repuesto con ID " + id + ".");
            }
        } catch (RepuestoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    // ------------------------------------------------------------------ formulario

    /** Valida los campos del formulario y construye el objeto (el modelo vuelve a validar en sus setters). */
    private Repuesto leerFormulario(Long id) {
        StringBuilder errores = new StringBuilder();

        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            errores.append("- Seleccione el tipo de repuesto.\n");
        }

        String descripcion = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            errores.append("- La descripción es obligatoria.\n");
        } else if (descripcion.length() > Repuesto.LARGO_MAX_DESCRIPCION) {
            errores.append("- La descripción no puede superar los ").append(Repuesto.LARGO_MAX_DESCRIPCION).append(" caracteres.\n");
        }

        Integer anio = null;
        try {
            anio = Integer.parseInt(txtAnio.getText().trim());
            int maximo = Year.now().getValue() + 1;
            if (anio < Repuesto.ANIO_MINIMO || anio > maximo) {
                errores.append("- El año debe estar entre ").append(Repuesto.ANIO_MINIMO).append(" y ").append(maximo).append(".\n");
            }
        } catch (NumberFormatException | NullPointerException e) {
            errores.append("- El año debe ser un número entero.\n");
        }

        Double precio = null;
        try {
            precio = Double.parseDouble(txtPrecio.getText().trim().replace(',', '.'));
            if (precio <= 0) {
                errores.append("- El precio debe ser mayor que 0.\n");
            }
        } catch (NumberFormatException | NullPointerException e) {
            errores.append("- El precio debe ser un número.\n");
        }

        if (TIPO_FILTRO.equals(tipo)) {
            String tipoFiltro = cmbTipoFiltro.getValue();
            if (tipoFiltro == null || !Filtro.TIPOS_FILTRO.contains(tipoFiltro)) {
                errores.append("- Seleccione un tipo de filtro válido.\n");
            }
        } else if (TIPO_NEUMATICO.equals(tipo)) {
            String rodado = cmbRodado.getValue();
            if (rodado == null || !Neumatico.RODADOS.contains(rodado)) {
                errores.append("- Seleccione un rodado válido.\n");
            }
        }

        if (errores.length() > 0) {
            throw new IllegalArgumentException(errores.toString().trim());
        }

        if (TIPO_FILTRO.equals(tipo)) {
            return new Filtro(id, chkOriginal.isSelected(), descripcion, anio, precio,
                    chkReutilizable.isSelected(), cmbTipoFiltro.getValue());
        }
        return new Neumatico(id, chkOriginal.isSelected(), descripcion, anio, precio,
                chkRadial.isSelected(), cmbRodado.getValue());
    }

    private void seleccionar(Repuesto r) {
        seleccionado = r;
        txtId.setText(String.valueOf(r.getId()));
        txtDescripcion.setText(r.getDescripcion());
        txtAnio.setText(String.valueOf(r.getAnioModeloCompatible()));
        txtPrecio.setText(String.valueOf(r.getPrecio()));
        chkOriginal.setSelected(r.getEsOriginal());

        if (r instanceof Filtro f) {
            cmbTipo.setValue(TIPO_FILTRO);
            chkReutilizable.setSelected(f.getEsReutilizable());
            cmbTipoFiltro.setValue(f.getTipoFiltro());
        } else if (r instanceof Neumatico n) {
            cmbTipo.setValue(TIPO_NEUMATICO);
            chkRadial.setSelected(n.getEsRadial());
            cmbRodado.setValue(n.getRodado());
        }
        btnActualizar.setDisable(false);
        btnEliminar.setDisable(false);
    }

    private void limpiarFormulario() {
        seleccionado = null;
        tablaRepuestos.getSelectionModel().clearSelection();
        txtId.clear();
        txtDescripcion.clear();
        txtAnio.clear();
        txtPrecio.clear();
        txtBuscarId.clear();
        chkOriginal.setSelected(false);
        chkReutilizable.setSelected(false);
        chkRadial.setSelected(false);
        cmbTipo.setValue(null);
        cmbTipoFiltro.setValue(null);
        cmbRodado.setValue(null);
        btnActualizar.setDisable(true);
        btnEliminar.setDisable(true);
    }

    private void actualizarCamposSegunTipo() {
        boolean esFiltro = TIPO_FILTRO.equals(cmbTipo.getValue());
        boolean esNeumatico = TIPO_NEUMATICO.equals(cmbTipo.getValue());
        boxFiltro.setVisible(esFiltro);
        boxFiltro.setManaged(esFiltro);
        boxNeumatico.setVisible(esNeumatico);
        boxNeumatico.setManaged(esNeumatico);
    }

    private void cargarTabla() {
        try {
            datos.setAll(repository.listar());
        } catch (RepuestoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    // ------------------------------------------------------------------ alertas

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private boolean confirmar(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }
}
