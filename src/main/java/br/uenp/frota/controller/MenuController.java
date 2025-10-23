package br.uenp.frota.controller;

import br.uenp.frota.util.AlertUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MenuController {

    private void abrirTela(String nomeFXML, String titulo) {
        try {
            Stage stage = (Stage) javafx.stage.Window.getWindows().stream()
                    .filter(Window -> Window.isShowing())
                    .findFirst()
                    .orElse(null);
            if (stage != null) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/br/uenp/frota/view/" + nomeFXML));
                stage.setScene(new Scene(loader.load()));
                stage.setTitle(titulo);
            }
        } catch (Exception ex) {
            AlertUtils.erro("Erro ao abrir tela: " + ex.getMessage());
        }
    }

    @FXML
    public void abrirUsuarios(ActionEvent e) {
        abrirTela("usuario.fxml", "Cadastro de Usuários");
    }

    @FXML
    public void abrirMotoristas(ActionEvent e) {
        abrirTela("motorista.fxml", "Cadastro de Motoristas");
    }

    @FXML
    public void abrirVeiculos(ActionEvent e) {
        abrirTela("veiculo.fxml", "Cadastro de Veículos");
    }

    @FXML
    public void abrirUtilizacoes(ActionEvent e) {
        abrirTela("utilizacao.fxml", "Controle de Utilizações");
    }

    @FXML
    public void sair(ActionEvent e) {
        try {
            Stage stage = (Stage) javafx.stage.Window.getWindows().stream()
                    .filter(Window -> Window.isShowing())
                    .findFirst()
                    .orElse(null);
            if (stage != null) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/br/uenp/frota/view/login.fxml"));
                stage.setScene(new Scene(loader.load()));
                stage.setTitle("Frota UENP - Login");
            }
        } catch (Exception ex) {
            AlertUtils.erro("Erro ao sair: " + ex.getMessage());
        }
    }
}
