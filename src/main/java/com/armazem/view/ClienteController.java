package com.armazem.view;

import com.armazem.MainApp;
import com.armazem.model.entities.*;
import com.armazem.model.interfaces.Fragil;
import com.armazem.model.persistence.SistemaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ClienteController {

    private final MainApp app;
    private final SistemaRepository repository;
    private final Cliente cliente;

    private ComboBox<Armazem> cmbArmazens;
    private TableView<Produto> tabelaCatalogo;
    private ObservableList<Produto> obsCatalogo;

    private TableView<ItemPedido> tabelaPedido;
    private ObservableList<ItemPedido> obsPedido;

    private TextField txtQtdPedido;
    private Label lblTotalPedido;
    private Label lblTempoEspera;
    private Pedido pedidoAtual;

    public ClienteController(MainApp app, SistemaRepository repository, Cliente cliente) {
        this.app = app;
        this.repository = repository;
        this.cliente = cliente;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        // Topo
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 10, 0));

        Label lblTitulo = new Label("Área do Cliente: " + cliente.getNome());
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 16));

        cmbArmazens = new ComboBox<>();
        cmbArmazens.getItems().addAll(repository.getArmazens());
        cmbArmazens.setPromptText("Selecione um armazém");
        cmbArmazens.setOnAction(e -> selecionarArmazem());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnSair = new Button("Sair");
        btnSair.setOnAction(e -> app.mostrarTelaLogin());

        header.getChildren().addAll(lblTitulo, new Label("Armazém:"), cmbArmazens, spacer, btnSair);
        root.setTop(header);

        // Centro
        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(criarPainelCatalogo(), criarPainelPedido());
        splitPane.setDividerPositions(0.55);
        root.setCenter(splitPane);

        if (!cmbArmazens.getItems().isEmpty()) {
            cmbArmazens.getSelectionModel().selectFirst();
            selecionarArmazem();
        }

        return root;
    }

    private VBox criarPainelCatalogo() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        Label lbl = new Label("Produtos Disponíveis no Armazém");
        lbl.setFont(Font.font("System", FontWeight.BOLD, 14));

        tabelaCatalogo = new TableView<>();
        obsCatalogo = FXCollections.observableArrayList();
        tabelaCatalogo.setItems(obsCatalogo);
        VBox.setVgrow(tabelaCatalogo, Priority.ALWAYS);

        TableColumn<Produto, String> colNome = new TableColumn<>("Produto");
        colNome.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNome()));
        colNome.setPrefWidth(140);

        TableColumn<Produto, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoProduto()));
        colTipo.setPrefWidth(80);

        TableColumn<Produto, String> colPreco = new TableColumn<>("Preço Un.");
        colPreco.setCellValueFactory(d -> new SimpleStringProperty(String.format("R$ %.2f", d.getValue().getPrecoUnitario())));
        colPreco.setPrefWidth(80);

        TableColumn<Produto, String> colTaxas = new TableColumn<>("Manuseio + Emb.");
        colTaxas.setCellValueFactory(d -> {
            Produto p = d.getValue();
            double emb = (p instanceof Fragil) ? ((Fragil) p).getTaxaEmbalagemEspecial() : 0.0;
            return new SimpleStringProperty(String.format("R$ %.2f + R$ %.2f", p.calcularTaxaManuseio(), emb));
        });
        colTaxas.setPrefWidth(125);

        TableColumn<Produto, String> colDisp = new TableColumn<>("Disp.");
        colDisp.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getQuantidadeEstoque())));
        colDisp.setPrefWidth(55);

        tabelaCatalogo.getColumns().addAll(colNome, colTipo, colPreco, colTaxas, colDisp);

        HBox barraAdicionar = new HBox(10);
        barraAdicionar.setAlignment(Pos.CENTER_LEFT);
        txtQtdPedido = new TextField("1");
        txtQtdPedido.setPrefWidth(60);

        Button btnAdicionar = new Button("Adicionar ao Pedido");
        btnAdicionar.setStyle("-fx-background-color: #217346; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAdicionar.setOnAction(e -> adicionarAoPedido());

        barraAdicionar.getChildren().addAll(new Label("Quantidade:"), txtQtdPedido, btnAdicionar);
        box.getChildren().addAll(lbl, tabelaCatalogo, barraAdicionar);
        return box;
    }

    private VBox criarPainelPedido() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        Label lbl = new Label("Meu Pedido Atual");
        lbl.setFont(Font.font("System", FontWeight.BOLD, 14));

        tabelaPedido = new TableView<>();
        obsPedido = FXCollections.observableArrayList();
        tabelaPedido.setItems(obsPedido);
        VBox.setVgrow(tabelaPedido, Priority.ALWAYS);

        TableColumn<ItemPedido, String> colItem = new TableColumn<>("Item");
        colItem.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduto().getNome()));
        colItem.setPrefWidth(140);

        TableColumn<ItemPedido, String> colQtd = new TableColumn<>("Qtd");
        colQtd.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getQuantidade())));
        colQtd.setPrefWidth(50);

        TableColumn<ItemPedido, String> colSub = new TableColumn<>("Subtotal");
        colSub.setCellValueFactory(d -> new SimpleStringProperty(String.format("R$ %.2f", d.getValue().calcularSubtotal())));
        colSub.setPrefWidth(95);

        tabelaPedido.getColumns().addAll(colItem, colQtd, colSub);

        lblTotalPedido = new Label("Total do Pedido: R$ 0,00");
        lblTotalPedido.setFont(Font.font("System", FontWeight.BOLD, 15));

        lblTempoEspera = new Label("Tempo Estimado de Separação: 0 minutos");
        lblTempoEspera.setStyle("-fx-text-fill: #2b579a; -fx-font-weight: bold;");

        HBox botoesPedido = new HBox(10);
        Button btnRemoverItem = new Button("Remover Item");
        btnRemoverItem.setOnAction(e -> removerItemPedido());

        Button btnFinalizar = new Button("Finalizar Pedido");
        btnFinalizar.setStyle("-fx-background-color: #2b579a; -fx-text-fill: white; -fx-font-weight: bold;");
        btnFinalizar.setOnAction(e -> finalizarPedido());

        botoesPedido.getChildren().addAll(btnRemoverItem, btnFinalizar);
        box.getChildren().addAll(lbl, tabelaPedido, lblTotalPedido, lblTempoEspera, botoesPedido);
        return box;
    }

    private void selecionarArmazem() {
        Armazem armazem = cmbArmazens.getValue();
        if (armazem != null) {
            pedidoAtual = new Pedido(cliente, armazem);
            atualizarCatalogo();
            atualizarResumoPedido();
        }
    }

    private void atualizarCatalogo() {
        obsCatalogo.clear();
        Armazem armazem = cmbArmazens.getValue();
        if (armazem != null) {
            obsCatalogo.addAll(armazem.listarProdutosDisponiveisParaCliente());
        }
        tabelaCatalogo.refresh();
    }

    private void adicionarAoPedido() {
        if (pedidoAtual == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Aviso", "Selecione um armazém primeiro.");
            return;
        }
        Produto selecionado = tabelaCatalogo.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Aviso", "Selecione um produto disponível.");
            return;
        }
        try {
            int qtd = Integer.parseInt(txtQtdPedido.getText());
            pedidoAtual.adicionarItem(selecionado, qtd);
            atualizarResumoPedido();
        } catch (NumberFormatException ex) {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", "Digite uma quantidade inteira válida.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            exibirAlerta(Alert.AlertType.WARNING, "Aviso", ex.getMessage());
        }
    }

    private void removerItemPedido() {
        ItemPedido item = tabelaPedido.getSelectionModel().getSelectedItem();
        if (item != null && pedidoAtual != null) {
            pedidoAtual.removerItem(item);
            atualizarResumoPedido();
        }
    }

    private void atualizarResumoPedido() {
        obsPedido.clear();
        if (pedidoAtual != null) {
            obsPedido.addAll(pedidoAtual.getItens());
            lblTotalPedido.setText(String.format("Total do Pedido: R$ %.2f", pedidoAtual.calcularTotal()));
            lblTempoEspera.setText("Tempo Estimado de Separação: " + pedidoAtual.calcularTempoEsperaTotal() + " minutos");
        }
        tabelaPedido.refresh();
    }

    private void finalizarPedido() {
        if (pedidoAtual == null) return;
        try {
            double totalFinal = pedidoAtual.calcularTotal();
            int tempoFinal = pedidoAtual.calcularTempoEsperaTotal();

            pedidoAtual.finalizarPedido();
            repository.registrarPedido(pedidoAtual);

            exibirAlerta(Alert.AlertType.INFORMATION, "Pedido Finalizado!",
                    String.format("Pedido concluído com sucesso!\nValor Total: R$ %.2f\nTempo de Separação: %d min\nO estoque do armazém foi atualizado.",
                            totalFinal, tempoFinal));

            // Inicia um novo pedido aberto no mesmo armazém e atualiza o catálogo
            selecionarArmazem();
        } catch (IllegalStateException ex) {
            exibirAlerta(Alert.AlertType.WARNING, "Não foi possível finalizar", ex.getMessage());
        }
    }

    private void exibirAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}