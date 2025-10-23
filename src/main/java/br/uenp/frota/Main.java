package br.uenp.frota;

import br.uenp.frota.dao.Dao;
import br.uenp.frota.model.Usuario;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        try {
            System.out.println("🚀 Iniciando Sistema de Controle de Frota UENP...");

            Dao<Usuario> dao = new Dao<>(Usuario.class);
            if (dao.buscar("login", "admin") == null) {
                Usuario admin = new Usuario("admin", "Administrador", "1234");
                admin.setCodigo("001");
                dao.inserir(admin);
                System.out.println("✅ Usuário admin criado com sucesso!");
            }

            var url = Main.class.getResource("/br/uenp/frota/view/login.fxml");

            if (url == null) {
                System.err.println("❌ ERRO: login.fxml não encontrado!");
                System.err.println("Verifique se a pasta resources está marcada como Resources Root no IntelliJ");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Scene scene = new Scene(loader.load());

            stage.setTitle("Frota UENP - Sistema de Controle de Veículos");
            stage.setScene(scene);
            stage.setWidth(1200);
            stage.setHeight(800);
            stage.setResizable(true);
            stage.centerOnScreen();

            System.out.println("✅ Sistema iniciado com sucesso!");
            stage.show();

        } catch (Exception e) {
            System.err.println("❌ Erro ao iniciar aplicação: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
