package br.uenp.frota.controller;

import br.uenp.frota.dao.Dao;
import br.uenp.frota.model.Usuario;
import br.uenp.frota.util.AlertUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField txtLogin;
    @FXML private PasswordField txtSenha;

    private final Dao<Usuario> dao = new Dao<>(Usuario.class);

    @FXML
    public void autenticar(ActionEvent e) {
        String login = txtLogin.getText().trim();
        String senha = txtSenha.getText().trim();

        if (login.isEmpty() || senha.isEmpty()) {
            AlertUtils.erro("Preencha todos os campos!");
            return;
        }

        Usuario u = dao.buscar("login", login);
        if (u != null && u.getSenha().equals(senha)) {
            abrirMenu();
        } else {
            AlertUtils.erro("Login ou senha incorretos!");
        }
    }

    private void abrirMenu() {
        try {
            Stage stage = (Stage) txtLogin.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/br/uenp/frota/view/menu.fxml"));
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Frota UENP - Menu Principal");
        } catch (Exception ex) {
            AlertUtils.erro("Erro ao abrir o menu: " + ex.getMessage());
        }
    }
}
