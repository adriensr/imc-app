import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class IMCApp extends Application {

    private final ObservableList<Pessoa> listaPessoas = FXCollections.observableArrayList();

    private TextField tfNome;
    private TextField tfAltura;
    private TextField tfPeso;

    private Label lblImcValor;
    private Label lblClassificacao;
    private Label lblMensagem;

    private TableView<Pessoa> tabela;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Calculadora de IMC");

        Label titulo = new Label("Calculadora de IMC");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titulo.setTextFill(Color.web("#2c3e50"));

        tfNome   = new TextField(); tfNome.setPromptText("Ex: João Silva");
        tfAltura = new TextField(); tfAltura.setPromptText("Ex: 1.75");
        tfPeso   = new TextField(); tfPeso.setPromptText("Ex: 70.5");
        tfNome.setPrefWidth(220);
        tfAltura.setPrefWidth(220);
        tfPeso.setPrefWidth(220);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.setPadding(new Insets(10));
        form.add(criarLabelForm("Nome:"),       0, 0); form.add(tfNome,   1, 0);
        form.add(criarLabelForm("Altura (m):"), 0, 1); form.add(tfAltura, 1, 1);
        form.add(criarLabelForm("Peso (kg):"),  0, 2); form.add(tfPeso,   1, 2);

        lblImcValor = new Label("—");
        lblImcValor.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        lblImcValor.setTextFill(Color.web("#16a085"));

        lblClassificacao = new Label("");
        lblClassificacao.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 14));

        VBox painelResultado = new VBox(4,
                criarLabelForm("IMC Calculado:"), lblImcValor,
                criarLabelForm("Classificação:"), lblClassificacao);
        painelResultado.setPadding(new Insets(10, 14, 10, 14));
        painelResultado.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");

        Button btnCalcular  = criarBotao("Calcular IMC", "#2980b9");
        Button btnAdicionar = criarBotao("Adicionar",    "#16a085");
        Button btnSalvar    = criarBotao("Salvar",       "#27ae60");
        Button btnCarregar  = criarBotao("Carregar",     "#8e44ad");
        Button btnLimpar    = criarBotao("Limpar",       "#e67e22");

        btnCalcular .setOnAction(e -> calcularIMC());
        btnAdicionar.setOnAction(e -> adicionarPessoa());
        btnSalvar   .setOnAction(e -> salvarDados());
        btnCarregar .setOnAction(e -> carregarDados());
        btnLimpar   .setOnAction(e -> limparFormulario());

        HBox botoes = new HBox(10, btnCalcular, btnAdicionar, btnSalvar, btnCarregar, btnLimpar);
        botoes.setAlignment(Pos.CENTER_LEFT);

        lblMensagem = new Label("");
        lblMensagem.setFont(Font.font("Arial", 12));

        tabela = criarTabela();
        tabela.setItems(listaPessoas);
        tabela.setPrefHeight(230);

        Label lblTabela = new Label("Pessoas Cadastradas");
        lblTabela.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        lblTabela.setTextFill(Color.web("#2c3e50"));

        VBox raiz = new VBox(14,
                titulo, new Separator(),
                form, painelResultado,
                botoes, lblMensagem,
                new Separator(), lblTabela, tabela);
        raiz.setPadding(new Insets(20));
        raiz.setStyle("-fx-background-color: #ffffff;");

        Scene scene = new Scene(raiz, 720, 660);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private void calcularIMC() {
        try {
            String nome   = tfNome.getText().trim();
            double altura = Double.parseDouble(tfAltura.getText().trim().replace(',', '.'));
            double peso   = Double.parseDouble(tfPeso.getText().trim().replace(',', '.'));

            if (nome.isEmpty())           { mostrarMensagem("⚠ Informe o nome.", "#e74c3c"); return; }
            if (altura <= 0 || peso <= 0) { mostrarMensagem("⚠ Altura e peso devem ser positivos.", "#e74c3c"); return; }

            Pessoa p = new Pessoa(nome, altura, peso);
            lblImcValor.setText(String.format("%.2f", p.getImc()));
            lblClassificacao.setText(p.getClassificacaoIMC());
            lblClassificacao.setTextFill(corClassificacao(p.getImc()));
            mostrarMensagem("IMC calculado com sucesso!", "#27ae60");

        } catch (NumberFormatException ex) {
            mostrarMensagem("⚠ Altura e peso devem ser números válidos.", "#e74c3c");
        }
    }

    private void adicionarPessoa() {
        try {
            String nome   = tfNome.getText().trim();
            double altura = Double.parseDouble(tfAltura.getText().trim().replace(',', '.'));
            double peso   = Double.parseDouble(tfPeso.getText().trim().replace(',', '.'));

            if (nome.isEmpty())           { mostrarMensagem("⚠ Informe o nome.", "#e74c3c"); return; }
            if (altura <= 0 || peso <= 0) { mostrarMensagem("⚠ Altura e peso devem ser positivos.", "#e74c3c"); return; }

            Pessoa p = new Pessoa(nome, altura, peso);
            listaPessoas.add(p);
            lblImcValor.setText(String.format("%.2f", p.getImc()));
            lblClassificacao.setText(p.getClassificacaoIMC());
            lblClassificacao.setTextFill(corClassificacao(p.getImc()));
            mostrarMensagem("✔ Pessoa adicionada à tabela.", "#27ae60");
            limparFormulario();

        } catch (NumberFormatException ex) {
            mostrarMensagem("⚠ Altura e peso devem ser números válidos.", "#e74c3c");
        }
    }

    private void salvarDados() {
        if (listaPessoas.isEmpty()) { mostrarMensagem("⚠ Nenhuma pessoa para salvar.", "#e67e22"); return; }
        try {
            ArquivoUtil.salvar(listaPessoas);
            mostrarMensagem("✔ Dados salvos em \"" + ArquivoUtil.getNomeArquivo() + "\".", "#27ae60");
        } catch (IOException ex) {
            mostrarMensagem("✖ Erro ao salvar: " + ex.getMessage(), "#e74c3c");
        }
    }

    private void carregarDados() {
        try {
            List<Pessoa> carregados = ArquivoUtil.carregar();
            if (carregados.isEmpty()) { mostrarMensagem("⚠ Nenhum dado encontrado.", "#e67e22"); return; }
            listaPessoas.setAll(carregados);
            mostrarMensagem("✔ " + carregados.size() + " registro(s) carregado(s).", "#27ae60");
        } catch (IOException ex) {
            mostrarMensagem("✖ Erro ao carregar: " + ex.getMessage(), "#e74c3c");
        }
    }

    private void limparFormulario() {
        tfNome.clear();
        tfAltura.clear();
        tfPeso.clear();
        lblImcValor.setText("—");
        lblClassificacao.setText("");
    }

    private TableView<Pessoa> criarTabela() {
        TableView<Pessoa> tv = new TableView<Pessoa>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setPlaceholder(new Label("Nenhuma pessoa cadastrada."));

        TableColumn<Pessoa, String> colNome = new TableColumn<Pessoa, String>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<Pessoa, String>("nome"));

        TableColumn<Pessoa, Double> colAltura = new TableColumn<Pessoa, Double>("Altura (m)");
        colAltura.setCellValueFactory(new PropertyValueFactory<Pessoa, Double>("altura"));
        colAltura.setCellFactory(col -> new TableCell<Pessoa, Double>() {
            @Override
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.2f", v));
            }
        });

        TableColumn<Pessoa, Double> colPeso = new TableColumn<Pessoa, Double>("Peso (kg)");
        colPeso.setCellValueFactory(new PropertyValueFactory<Pessoa, Double>("peso"));
        colPeso.setCellFactory(col -> new TableCell<Pessoa, Double>() {
            @Override
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.1f", v));
            }
        });

        TableColumn<Pessoa, Double> colImc = new TableColumn<Pessoa, Double>("IMC");
        colImc.setCellValueFactory(new PropertyValueFactory<Pessoa, Double>("imc"));
        colImc.setCellFactory(col -> new TableCell<Pessoa, Double>() {
            @Override
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.2f", v));
            }
        });

        TableColumn<Pessoa, String> colClass = new TableColumn<Pessoa, String>("Classificação");
        colClass.setCellValueFactory(new PropertyValueFactory<Pessoa, String>("classificacaoIMC"));

        tv.getColumns().add(colNome);
        tv.getColumns().add(colAltura);
        tv.getColumns().add(colPeso);
        tv.getColumns().add(colImc);
        tv.getColumns().add(colClass);

        return tv;
    }

    private Label criarLabelForm(String texto) {
        Label l = new Label(texto);
        l.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        return l;
    }

    private Button criarBotao(String texto, String cor) {
        Button b = new Button(texto);
        b.setStyle("-fx-background-color: " + cor + "; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");
        b.setPrefHeight(34);
        return b;
    }

    private void mostrarMensagem(String msg, String cor) {
        lblMensagem.setText(msg);
        lblMensagem.setTextFill(Color.web(cor));
    }

    private Color corClassificacao(double imc) {
        if (imc < 18.5) return Color.web("#3498db");
        if (imc < 24.9) return Color.web("#27ae60");
        if (imc < 29.9) return Color.web("#f39c12");
        if (imc < 34.9) return Color.web("#e67e22");
        if (imc < 39.9) return Color.web("#e74c3c");
        return Color.web("#922b21");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
