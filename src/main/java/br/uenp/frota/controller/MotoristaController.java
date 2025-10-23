package br.uenp.frota.controller;

import br.uenp.frota.dao.Dao;
import br.uenp.frota.model.Motorista;
import br.uenp.frota.util.AlertUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class MotoristaController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNome;
    @FXML private TextField txtEndereco;
    @FXML private TextField txtCnh;
    @FXML private TextField txtSetor;
    @FXML private ListView<Motorista> listMotoristas;

    private final Dao<Motorista> dao = new Dao<>(Motorista.class);

    @FXML
    public void initialize() {
        listar();
    }

    @FXML
    public void salvar() {
        if (txtCodigo.getText().isBlank() || txtNome.getText().isBlank() || 
            txtEndereco.getText().isBlank() || txtCnh.getText().isBlank() || txtSetor.getText().isBlank()) {
            AlertUtils.erro("Preencha todos os campos!");
            return;
        }
        if (dao.buscar("codigo", txtCodigo.getText()) != null) {
            AlertUtils.erro("Já existe um motorista com este código!");
            return;
        }
        dao.inserir(new Motorista(txtCodigo.getText(), txtNome.getText(), txtEndereco.getText(), txtCnh.getText(), txtSetor.getText()));
        AlertUtils.info("Motorista salvo com sucesso!");
        limpar();
        listar();
    }

    @FXML
    public void excluir() {
        Motorista m = listMotoristas.getSelectionModel().getSelectedItem();
        if (m == null) {
            AlertUtils.erro("Selecione um motorista para excluir!");
            return;
        }
        if (AlertUtils.confirmar("Excluir motorista " + m.getNome() + "?")) {
            dao.deletar("codigo", m.getCodigo());
            listar();
        }
    }

    @FXML
    public void listar() {
        listMotoristas.setItems(FXCollections.observableArrayList(dao.listar()));
    }

    @FXML
    public void voltar() {
        try {
            Stage stage = (Stage) txtCodigo.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/br/uenp/frota/view/menu.fxml"));
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Frota UENP - Menu Principal");
        } catch (Exception ex) {
            AlertUtils.erro("Erro ao voltar: " + ex.getMessage());
        }
    }

    private void limpar() {
        txtCodigo.clear();
        txtNome.clear();
        txtEndereco.clear();
        txtCnh.clear();
        txtSetor.clear();
    }
}
