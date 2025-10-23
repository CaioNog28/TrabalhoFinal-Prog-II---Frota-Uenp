package br.uenp.frota.controller;

import br.uenp.frota.dao.Dao;
import br.uenp.frota.model.Veiculo;
import br.uenp.frota.util.AlertUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class VeiculoController {

    @FXML private TextField txtPlaca;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private ListView<Veiculo> listVeiculos;

    private final Dao<Veiculo> dao = new Dao<>(Veiculo.class);

    @FXML
    public void initialize() {
        listar();
    }

    @FXML
    public void salvar() {
        if (txtPlaca.getText().isBlank() || txtMarca.getText().isBlank() || txtModelo.getText().isBlank()) {
            AlertUtils.erro("Preencha todos os campos!");
            return;
        }
        if (dao.buscar("placa", txtPlaca.getText()) != null) {
            AlertUtils.erro("Já existe um veículo com esta placa!");
            return;
        }
        dao.inserir(new Veiculo(txtPlaca.getText(), txtMarca.getText(), txtModelo.getText()));
        AlertUtils.info("Veículo salvo com sucesso!");
        limpar();
        listar();
    }

    @FXML
    public void excluir() {
        Veiculo v = listVeiculos.getSelectionModel().getSelectedItem();
        if (v == null) {
            AlertUtils.erro("Selecione um veículo para excluir!");
            return;
        }
        if (AlertUtils.confirmar("Excluir veículo " + v.getPlaca() + "?")) {
            dao.deletar("placa", v.getPlaca());
            listar();
        }
    }

    @FXML
    public void listar() {
        listVeiculos.setItems(FXCollections.observableArrayList(dao.listar()));
    }

    @FXML
    public void voltar() {
        try {
            Stage stage = (Stage) txtPlaca.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/br/uenp/frota/view/menu.fxml"));
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Frota UENP - Menu Principal");
        } catch (Exception ex) {
            AlertUtils.erro("Erro ao voltar: " + ex.getMessage());
        }
    }

    private void limpar() {
        txtPlaca.clear();
        txtMarca.clear();
        txtModelo.clear();
    }
}
