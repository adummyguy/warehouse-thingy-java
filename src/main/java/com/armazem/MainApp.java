package com.armazem;

import com.armazem.model.entities.Cliente;
import com.armazem.model.entities.GerenteArmazem;
import com.armazem.model.entities.Usuario;
import com.armazem.model.persistence.SistemaRepository;
import com.armazem.view.ClienteController;
import com.armazem.view.GerenteController;
import com.armazem.view.LoginController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage primaryStage;
    private SistemaRepository repository;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.repository = new SistemaRepository();

        primaryStage.setTitle("Sistema de Gestão de Armazém");
        mostrarTelaLogin();
        primaryStage.show();
    }

    public void mostrarTelaLogin() {
        LoginController loginView = new LoginController(this, repository);
        Scene scene = new Scene(loginView.getView(), 480, 440);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public void abrirAreaUsuario(Usuario usuario) {
        if (usuario instanceof GerenteArmazem) {
            GerenteController gerenteView = new GerenteController(this, repository, (GerenteArmazem) usuario);
            Scene scene = new Scene(gerenteView.getView(), 1050, 720);
            primaryStage.setScene(scene);
        } else if (usuario instanceof Cliente) {
            ClienteController clienteView = new ClienteController(this, repository, (Cliente) usuario);
            Scene scene = new Scene(clienteView.getView(), 1000, 680);
            primaryStage.setScene(scene);
        }
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}