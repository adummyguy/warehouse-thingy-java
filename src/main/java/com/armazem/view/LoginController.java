package com.armazem.view;

import com.armazem.MainApp;
import com.armazem.model.entities.Cliente;
import com.armazem.model.entities.GerenteArmazem;
import com.armazem.model.entities.Usuario;
import com.armazem.model.persistence.SistemaRepository;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class LoginController {

    private final MainApp app;
    private final SistemaRepository repository;

    public LoginController(MainApp app, SistemaRepository repository) {
        this.app = app;
        this.repository = repository;
    }

    public Parent getView() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getTabs().addAll(criarAbaLogin(), criarAbaCadastro());
        return tabPane;
    }

    private Tab criarAbaLogin() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(25));
        box.setAlignment(Pos.CENTER_LEFT);

        Label lblTitulo = new Label("Acesso ao Sistema");
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 18));

        TextField txtEmail = new TextField();
        txtEmail.setPromptText("exemplo@email.com");

        PasswordField txtSenha = new PasswordField();
        txtSenha.setPromptText("Sua senha");

        Button btnEntrar = new Button("Entrar");
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.setStyle("-fx-background-color: #2b579a; -fx-text-fill: white; -fx-font-weight: bold;");

        btnEntrar.setOnAction(e -> {
            Usuario usuario = repository.autenticar(txtEmail.getText(), txtSenha.getText());
            if (usuario != null) {
                app.abrirAreaUsuario(usuario);
            } else {
                exibirAlerta(Alert.AlertType.ERROR, "Falha no Login", "E-mail ou senha incorretos.");
            }
        });

        Label lblDica = new Label("Padrão: gerente@armazem.com ou cliente@email.com (senha: 123456)");
        lblDica.setStyle("-fx-text-fill: #666666; -fx-font-size: 11px;");

        box.getChildren().addAll(
                lblTitulo,
                new Label("E-mail:"), txtEmail,
                new Label("Senha:"), txtSenha,
                btnEntrar, lblDica
        );

        return new Tab("Login", box);
    }

    private Tab criarAbaCadastro() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(25));
        box.setAlignment(Pos.CENTER_LEFT);

        Label lblTitulo = new Label("Novo Cadastro");
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 18));

        ComboBox<String> cmbPerfil = new ComboBox<>();
        cmbPerfil.getItems().addAll("Cliente", "Gerente do Armazém");
        cmbPerfil.setValue("Cliente");
        cmbPerfil.setMaxWidth(Double.MAX_VALUE);

        TextField txtNome = new TextField();
        txtNome.setPromptText("Mínimo 3 caracteres");

        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Deve conter @");

        PasswordField txtSenha = new PasswordField();
        txtSenha.setPromptText("Mínimo 6 caracteres");

        Button btnCadastrar = new Button("Cadastrar e Entrar");
        btnCadastrar.setMaxWidth(Double.MAX_VALUE);
        btnCadastrar.setStyle("-fx-background-color: #217346; -fx-text-fill: white; -fx-font-weight: bold;");

        btnCadastrar.setOnAction(e -> {
            try {
                Usuario novoUsuario;
                if ("Gerente do Armazém".equals(cmbPerfil.getValue())) {
                    novoUsuario = new GerenteArmazem(txtNome.getText(), txtEmail.getText(), txtSenha.getText());
                } else {
                    novoUsuario = new Cliente(txtNome.getText(), txtEmail.getText(), txtSenha.getText());
                }
                repository.cadastrarUsuario(novoUsuario);
                exibirAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Usuário cadastrado com sucesso!");
                app.abrirAreaUsuario(novoUsuario);
            } catch (IllegalArgumentException ex) {
                exibirAlerta(Alert.AlertType.WARNING, "Validação", ex.getMessage());
            }
        });

        box.getChildren().addAll(
                lblTitulo,
                new Label("Perfil:"), cmbPerfil,
                new Label("Nome:"), txtNome,
                new Label("E-mail:"), txtEmail,
                new Label("Senha:"), txtSenha,
                btnCadastrar
        );

        return new Tab("Cadastrar Usuário", box);
    }

    private void exibirAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}