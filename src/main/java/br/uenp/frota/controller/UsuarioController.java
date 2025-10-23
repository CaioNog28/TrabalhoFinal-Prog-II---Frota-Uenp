package br.uenp.frota.controller;

import br.uenp.frota.dao.Dao;
import br.uenp.frota.model.Usuario;
import br.uenp.frota.util.AlertUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class UsuarioController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtLogin;
    @FXML private TextField txtNome;
    @FXML private PasswordField txtSenha;
    @FXML private ListView<Usuario> listUsuarios;

    private final Dao<Usuario> dao = new Dao<>(Usuario.class);

    @FXML
    public void initialize() {
        listar();
    }

    @FXML
    public void salvar() {
        try {
            if (txtCodigo.getText().isBlank() || txtLogin.getText().isBlank() || txtNome.getText().isBlank() || txtSenha.getText().isBlank()) {
                AlertUtils.erro("Preencha todos os campos!");
                return;
            }
            if (dao.buscar("codigo", txtCodigo.getText()) != null) {
                AlertUtils.erro("Já existe um usuário com este código!");
                return;
            }
            if (dao.buscar("login", txtLogin.getText()) != null) {
                AlertUtils.erro("Já existe um usuário com este login!");
                return;
            }
            Usuario u = new Usuario(txtCodigo.getText(), txtLogin.getText(), txtNome.getText(), txtSenha.getText());
            dao.inserir(u);
            AlertUtils.info("Usuário salvo com sucesso!");
            limpar();
            listar();
        } catch (Exception e) {
            AlertUtils.erro("Erro ao salvar: " + e.getMessage());
        }
    }

    @FXML
    public void excluir() {
        Usuario u = listUsuarios.getSelectionModel().getSelectedItem();
        if (u == null) {
            AlertUtils.erro("Selecione um usuário para excluir!");
            return;
        }
        if (AlertUtils.confirmar("Excluir usuário " + u.getNome() + "?")) {
            dao.deletar("login", u.getLogin());
            listar();
        }
    }

    @FXML
    public void listar() {
        listUsuarios.setItems(FXCollections.observableArrayList(dao.listar()));
    }

    @FXML
    public void voltar() {
        try {
            Stage stage = (Stage) txtLogin.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/br/uenp/frota/view/menu.fxml"));
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Frota UENP - Menu Principal");
        } catch (Exception ex) {
            AlertUtils.erro("Erro ao voltar: " + ex.getMessage());
        }
    }

    private void limpar() {
        txtCodigo.clear();
        txtLogin.clear();
        txtNome.clear();
        txtSenha.clear();
    }
}
