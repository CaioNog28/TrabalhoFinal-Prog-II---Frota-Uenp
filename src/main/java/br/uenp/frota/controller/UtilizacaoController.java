package br.uenp.frota.controller;

import br.uenp.frota.dao.Dao;
import br.uenp.frota.model.*;
import br.uenp.frota.util.AlertUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class UtilizacaoController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Veiculo> cbVeiculo;
    @FXML private ComboBox<Motorista> cbMotorista;
    @FXML private DatePicker dpRetirada;
    @FXML private DatePicker dpDevolucao;
    @FXML private ListView<String> listUtilizacoes;
    @FXML private TextField txtBuscaPlaca;
    @FXML private DatePicker dpBuscaData;

    private final Dao<Utilizacao> dao = new Dao<>(Utilizacao.class);
    private final Dao<Veiculo> daoVeiculo = new Dao<>(Veiculo.class);
    private final Dao<Motorista> daoMotorista = new Dao<>(Motorista.class);

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        cbVeiculo.setItems(FXCollections.observableArrayList(daoVeiculo.listar()));
        cbMotorista.setItems(FXCollections.observableArrayList(daoMotorista.listar()));
        configurarListView();
        System.out.println("🟢 Controller Utilizacao carregado com sucesso!");
        listar();
    }

    @FXML
    public void salvar() {
        if (txtCodigo.getText().isBlank() || cbVeiculo.getValue() == null ||
                cbMotorista.getValue() == null || dpRetirada.getValue() == null) {
            AlertUtils.erro("Preencha todos os campos obrigatórios!");
            return;
        }

        if (dao.buscar("codigo", txtCodigo.getText()) != null) {
            AlertUtils.erro("Já existe uma utilização com este código!");
            return;
        }

        Utilizacao u = new Utilizacao(
                txtCodigo.getText(),
                cbVeiculo.getValue(),
                cbMotorista.getValue(),
                dpRetirada.getValue().atStartOfDay(),
                dpDevolucao.getValue() != null ? dpDevolucao.getValue().atStartOfDay() : null
        );

        dao.inserir(u);
        AlertUtils.info("Utilização registrada com sucesso!");
        limpar();
        listar();
    }

    @FXML
    public void excluir() {
        String itemSelecionado = listUtilizacoes.getSelectionModel().getSelectedItem();
        if (itemSelecionado == null) {
            AlertUtils.erro("Selecione uma utilização para excluir!");
            return;
        }

        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            AlertUtils.erro("Informe o código da utilização para excluir.");
            return;
        }

        if (AlertUtils.confirmar("Excluir utilização " + codigo + "?")) {
            dao.deletar("codigo", codigo);
            listar();
        }
    }

    @FXML
    public void listar() {
        List<Utilizacao> utilizacoes = dao.listar();

        List<String> textos = utilizacoes.stream()
                .map(u -> String.format(
                        "🚗 Placa: %s%n" +
                                "👤 Motorista: %s%n" +
                                "🪪 CNH: %s%n" +
                                "📅 Retirada: %s%n" +
                                "📅 Devolução: %s%n" +
                                "───────────────────────────────",
                        u.getVeiculo() != null ? u.getVeiculo().getPlaca() : "N/A",
                        u.getMotorista() != null ? u.getMotorista().getNome() : "N/A",
                        u.getMotorista() != null ? u.getMotorista().getCnh() : "N/A",
                        u.getDataRetirada() != null ? u.getDataRetirada().format(fmt) : "—",
                        u.getDataDevolucao() != null ? u.getDataDevolucao().format(fmt) : "Em uso"
                ))
                .collect(Collectors.toList());

        listUtilizacoes.setItems(FXCollections.observableArrayList(textos));
    }

    @FXML
    public void buscarPorPlaca() {
        String placa = txtBuscaPlaca.getText().trim();
        if (placa.isEmpty()) {
            AlertUtils.erro("Digite uma placa para buscar!");
            return;
        }

        List<Utilizacao> todas = dao.listar();

        List<Utilizacao> filtradas = todas.stream()
                .filter(u -> u.getVeiculo() != null &&
                        u.getVeiculo().getPlaca().equalsIgnoreCase(placa))
                .sorted(Comparator.comparing(Utilizacao::getDataRetirada))
                .collect(Collectors.toList());

        if (filtradas.isEmpty()) {
            AlertUtils.info("Nenhuma utilização encontrada para a placa: " + placa);
            listUtilizacoes.getItems().clear();
            return;
        }

        List<String> detalhes = filtradas.stream()
                .map(u -> String.format(
                        "🚗 Placa: %s%n" +
                                "👤 Motorista: %s%n" +
                                "🪪 CNH: %s%n" +
                                "📅 Retirada: %s%n" +
                                "📅 Devolução: %s%n" +
                                "───────────────────────────────",
                        u.getVeiculo() != null ? u.getVeiculo().getPlaca() : "N/A",
                        u.getMotorista() != null ? u.getMotorista().getNome() : "N/A",
                        u.getMotorista() != null ? u.getMotorista().getCnh() : "N/A",
                        u.getDataRetirada() != null ? u.getDataRetirada().format(fmt) : "—",
                        u.getDataDevolucao() != null ? u.getDataDevolucao().format(fmt) : "Em uso"
                ))
                .collect(Collectors.toList());

        listUtilizacoes.getItems().clear();
        listUtilizacoes.setItems(FXCollections.observableArrayList(detalhes));
        listUtilizacoes.refresh();

        javafx.application.Platform.runLater(() -> {
            AlertUtils.info("Foram encontradas " + filtradas.size() + " utilizações da placa " + placa + ".");
        });
    }

    @FXML
    public void buscarPorData() {
        LocalDate data = dpBuscaData.getValue();
        if (data == null) {
            AlertUtils.erro("Selecione uma data para buscar!");
            return;
        }

        List<Utilizacao> todas = dao.listar();

        List<Utilizacao> filtradas = todas.stream()
                .filter(u -> {
                    if (u.getDataRetirada() == null) return false;
                    LocalDate inicio = u.getDataRetirada().toLocalDate();
                    LocalDate fim = (u.getDataDevolucao() != null)
                            ? u.getDataDevolucao().toLocalDate()
                            : LocalDate.now();
                    return !data.isBefore(inicio) && !data.isAfter(fim);
                })
                .sorted(Comparator.comparing(Utilizacao::getDataRetirada))
                .collect(Collectors.toList());

        if (filtradas.isEmpty()) {
            AlertUtils.info("Nenhuma utilização encontrada para a data: " + data);
            listUtilizacoes.getItems().clear();
            return;
        }

        List<String> detalhes = filtradas.stream()
                .map(u -> String.format(
                        "📅 Data pesquisada: %s%n" +
                                "🚗 Veículo: %s%n" +
                                "👤 Motorista: %s%n" +
                                "🪪 CNH: %s%n" +
                                "📅 Retirada: %s%n" +
                                "📅 Devolução: %s%n" +
                                "───────────────────────────────",
                        data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                        u.getVeiculo() != null ? u.getVeiculo().getPlaca() : "N/A",
                        u.getMotorista() != null ? u.getMotorista().getNome() : "N/A",
                        u.getMotorista() != null ? u.getMotorista().getCnh() : "N/A",
                        u.getDataRetirada() != null ? u.getDataRetirada().format(fmt) : "—",
                        u.getDataDevolucao() != null ? u.getDataDevolucao().format(fmt) : "Em uso"
                ))
                .collect(Collectors.toList());

        listUtilizacoes.getItems().clear();
        listUtilizacoes.setItems(FXCollections.observableArrayList(detalhes));
        listUtilizacoes.refresh();

        javafx.application.Platform.runLater(() -> {
            AlertUtils.info("Foram encontradas " + filtradas.size() + " utilizações na data " + data + ".");
        });
    }

    private void configurarListView() {
        listUtilizacoes.setCellFactory(param -> new ListCell<>() {
            private final Label label = new Label();

            {
                label.setWrapText(true);
                label.setStyle(
                        "-fx-font-family: 'Consolas', 'Courier New', monospace;" +
                                "-fx-font-size: 13px;" +
                                "-fx-padding: 10px;" +
                                "-fx-background-color: #f9f9f9;" +
                                "-fx-border-color: #ccc;" +
                                "-fx-border-width: 1px;" +
                                "-fx-border-radius: 5px;" +
                                "-fx-background-radius: 5px;"
                );
                label.setMaxWidth(Double.MAX_VALUE);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    label.setText(item);
                    setGraphic(label);
                    setText(null);
                }
            }
        });

        listUtilizacoes.setFixedCellSize(-1);
        listUtilizacoes.setEditable(false);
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
        cbVeiculo.setValue(null);
        cbMotorista.setValue(null);
        dpRetirada.setValue(null);
        dpDevolucao.setValue(null);
    }
}
