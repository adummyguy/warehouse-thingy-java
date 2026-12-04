package com.armazem.view;

import com.armazem.MainApp;
import com.armazem.model.entities.*;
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

import java.time.LocalDate;

public class GerenteController {

    private final MainApp app;
    private final SistemaRepository repository;
    private final GerenteArmazem gerente;
    private Armazem armazemAtual;

    // Componentes da tela
    private TextField txtNomeArmazem, txtRua, txtNumero, txtCidade, txtCapacidade;
    private Label lblOcupacao;

    private ComboBox<String> cmbTipoProduto;
    private TextField txtProdNome, txtProdDesc, txtProdPreco, txtProdPeso, txtProdQtd, txtProdMin, txtProdTempo;

    // Campos dinâmicos por subclasse
    private VBox boxCamposEspecificos;
    private DatePicker dpValidade;
    private TextField txtTemperatura;
    private TextField txtCategoria;
    private CheckBox chkOrganico;
    private TextField txtVolumeMl;
    private CheckBox chkAlcoolica;
    private ComboBox<Integer> cmbVoltagem;
    private TextField txtGarantia;

    private TableView<Produto> tabelaProdutos;
    private ObservableList<Produto> listaObservavelProdutos;
    private Produto produtoEmEdicao = null;

    public GerenteController(MainApp app, SistemaRepository repository, GerenteArmazem gerente) {
        this.app = app;
        this.repository = repository;
        this.gerente = gerente;
        this.armazemAtual = gerente.getArmazemGerenciado();
        if (this.armazemAtual == null && !repository.getArmazens().isEmpty()) {
            this.armazemAtual = repository.getArmazens().get(0);
            this.gerente.setArmazemGerenciado(this.armazemAtual);
        }
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        // Cabeçalho
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 10, 0));
        Label lblBoasVindas = new Label("Painel do Gerente: " + gerente.getNome());
        lblBoasVindas.setFont(Font.font("System", FontWeight.BOLD, 16));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnSair = new Button("Sair");
        btnSair.setOnAction(e -> app.mostrarTelaLogin());
        header.getChildren().addAll(lblBoasVindas, spacer, btnSair);
        root.setTop(header);

        // Centro dividido: Esquerda (Armazém + Formulário Produto) | Direita (Tabela + Ações)
        SplitPane splitPane = new SplitPane();
        ScrollPane scrollEsquerda = new ScrollPane(criarPainelEsquerdo());
        scrollEsquerda.setFitToWidth(true);
        splitPane.getItems().addAll(scrollEsquerda, criarPainelDireito());
        splitPane.setDividerPositions(0.42);

        root.setCenter(splitPane);
        carregarDadosArmazemNaTela();
        atualizarTabela();

        return root;
    }

    private VBox criarPainelEsquerdo() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(10));

        // 1. Seção Cadastro/Edição do Armazém
        TitledPane paneArmazem = new TitledPane();
        paneArmazem.setText("Dados do Armazém");
        paneArmazem.setCollapsible(false);

        GridPane gridArm = new GridPane();
        gridArm.setHgap(8);
        gridArm.setVgap(8);

        txtNomeArmazem = new TextField();
        txtRua = new TextField();
        txtNumero = new TextField();
        txtCidade = new TextField();
        txtCapacidade = new TextField();
        lblOcupacao = new Label("Ocupação: 0.0 / 0.0 kg");
        lblOcupacao.setStyle("-fx-font-weight: bold; -fx-text-fill: #2b579a;");

        Button btnSalvarArmazem = new Button("Salvar Armazém");
        btnSalvarArmazem.setOnAction(e -> salvarArmazem());

        gridArm.addRow(0, new Label("Nome:"), txtNomeArmazem);
        gridArm.addRow(1, new Label("Rua:"), txtRua);
        gridArm.addRow(2, new Label("Número:"), txtNumero);
        gridArm.addRow(3, new Label("Cidade:"), txtCidade);
        gridArm.addRow(4, new Label("Cap. Máx (kg):"), txtCapacidade);
        gridArm.add(lblOcupacao, 0, 5, 2, 1);
        gridArm.add(btnSalvarArmazem, 1, 6);
        paneArmazem.setContent(gridArm);

        // 2. Seção Cadastro/Edição de Produto
        TitledPane paneProduto = new TitledPane();
        paneProduto.setText("Cadastro / Edição de Produto");
        paneProduto.setCollapsible(false);

        VBox vboxProd = new VBox(8);
        cmbTipoProduto = new ComboBox<>();
        cmbTipoProduto.getItems().addAll("Alimento", "Bebida", "Eletrônico");
        cmbTipoProduto.setValue("Alimento");
        cmbTipoProduto.setMaxWidth(Double.MAX_VALUE);
        cmbTipoProduto.setOnAction(e -> atualizarCamposEspecificos());

        txtProdNome = new TextField();
        txtProdDesc = new TextField();
        txtProdPreco = new TextField();
        txtProdPeso = new TextField();
        txtProdQtd = new TextField();
        txtProdMin = new TextField();
        txtProdTempo = new TextField();

        GridPane gridProd = new GridPane();
        gridProd.setHgap(8);
        gridProd.setVgap(6);
        gridProd.addRow(0, new Label("Tipo:"), cmbTipoProduto);
        gridProd.addRow(1, new Label("Nome:"), txtProdNome);
        gridProd.addRow(2, new Label("Descrição:"), txtProdDesc);
        gridProd.addRow(3, new Label("Preço (R$):"), txtProdPreco);
        gridProd.addRow(4, new Label("Peso (kg):"), txtProdPeso);
        gridProd.addRow(5, new Label("Qtd Estoque:"), txtProdQtd);
        gridProd.addRow(6, new Label("Estoque Mín:"), txtProdMin);
        gridProd.addRow(7, new Label("Separação (min):"), txtProdTempo);

        boxCamposEspecificos = new VBox(6);
        inicializarCamposEspecificos();
        atualizarCamposEspecificos();

        HBox botoesForm = new HBox(8);
        Button btnSalvarProd = new Button("Salvar Produto");
        btnSalvarProd.setStyle("-fx-background-color: #217346; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSalvarProd.setOnAction(e -> salvarProduto());

        Button btnLimparForm = new Button("Limpar / Novo");
        btnLimparForm.setOnAction(e -> limparFormularioProduto());
        botoesForm.getChildren().addAll(btnSalvarProd, btnLimparForm);

        vboxProd.getChildren().addAll(gridProd, new Separator(), boxCamposEspecificos, botoesForm);
        paneProduto.setContent(vboxProd);

        box.getChildren().addAll(paneArmazem, paneProduto);
        return box;
    }

    private void inicializarCamposEspecificos() {
        dpValidade = new DatePicker(LocalDate.now().plusMonths(3));
        txtTemperatura = new TextField("20.0");
        txtCategoria = new TextField();
        chkOrganico = new CheckBox("Produto Orgânico");
        txtVolumeMl = new TextField();
        chkAlcoolica = new CheckBox("Bebida Alcoólica");
        cmbVoltagem = new ComboBox<>();
        cmbVoltagem.getItems().addAll(110, 220);
        cmbVoltagem.setValue(110);
        txtGarantia = new TextField("12");
    }

    private void atualizarCamposEspecificos() {
        boxCamposEspecificos.getChildren().clear();
        String tipo = cmbTipoProduto.getValue();

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(6);

        if ("Alimento".equals(tipo)) {
            grid.addRow(0, new Label("Validade:"), dpValidade);
            grid.addRow(1, new Label("Temp. (°C):"), txtTemperatura);
            grid.addRow(2, new Label("Categoria:"), txtCategoria);
            grid.add(chkOrganico, 1, 3);
        } else if ("Bebida".equals(tipo)) {
            grid.addRow(0, new Label("Validade:"), dpValidade);
            grid.addRow(1, new Label("Temp. (°C):"), txtTemperatura);
            grid.addRow(2, new Label("Volume (ml):"), txtVolumeMl);
            grid.add(chkAlcoolica, 1, 3);
        } else if ("Eletrônico".equals(tipo)) {
            grid.addRow(0, new Label("Voltagem (V):"), cmbVoltagem);
            grid.addRow(1, new Label("Garantia (meses):"), txtGarantia);
        }
        boxCamposEspecificos.getChildren().add(grid);
    }

    private VBox criarPainelDireito() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        Label lblTabela = new Label("Produtos em Estoque (Alertas destacados em vermelho/laranja)");
        lblTabela.setFont(Font.font("System", FontWeight.BOLD, 14));

        tabelaProdutos = new TableView<>();
        listaObservavelProdutos = FXCollections.observableArrayList();
        tabelaProdutos.setItems(listaObservavelProdutos);
        VBox.setVgrow(tabelaProdutos, Priority.ALWAYS);

        TableColumn<Produto, String> colCod = new TableColumn<>("Cód.");
        colCod.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCodigo())));
        colCod.setPrefWidth(45);

        TableColumn<Produto, String> colNome = new TableColumn<>("Produto");
        colNome.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNome()));
        colNome.setPrefWidth(150);

        TableColumn<Produto, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoProduto()));
        colTipo.setPrefWidth(80);

        TableColumn<Produto, String> colPreco = new TableColumn<>("Preço");
        colPreco.setCellValueFactory(d -> new SimpleStringProperty(String.format("R$ %.2f", d.getValue().getPrecoUnitario())));
        colPreco.setPrefWidth(85);

        TableColumn<Produto, String> colEstoque = new TableColumn<>("Qtd / Mín");
        colEstoque.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getQuantidadeEstoque() + " / " + d.getValue().getEstoqueMinimo()));
        colEstoque.setPrefWidth(75);

        TableColumn<Produto, String> colStatus = new TableColumn<>("Status / Alertas");
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(obterTextoAlerta(d.getValue())));
        colStatus.setPrefWidth(190);

        tabelaProdutos.getColumns().addAll(colCod, colNome, colTipo, colPreco, colEstoque, colStatus);

        // Destaque visual das linhas com alerta de estoque baixo ou validade vencida (RN04)
        tabelaProdutos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Produto item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else {
                    boolean vencido = (item instanceof ProdutoPerecivel) && ((ProdutoPerecivel) item).isVencido();
                    if (vencido) {
                        setStyle("-fx-background-color: #ffcccc; -fx-font-weight: bold;");
                    } else if (item.isEstoqueBaixo()) {
                        setStyle("-fx-background-color: #ffe5b4;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        // Barra de ações sobre os produtos
        HBox barraAcoes = new HBox(10);
        Button btnEditar = new Button("Editar Selecionado");
        btnEditar.setOnAction(e -> carregarProdutoParaEdicao());

        Button btnReabastecer = new Button("Reabastecer");
        btnReabastecer.setOnAction(e -> abrirDialogoReabastecimento());

        Button btnRemover = new Button("Remover");
        btnRemover.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white;");
        btnRemover.setOnAction(e -> removerProdutoSelecionado());

        Button btnSalvarTudo = new Button("Salvar Alterações");
        btnSalvarTudo.setStyle("-fx-background-color: #2b579a; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSalvarTudo.setOnAction(e -> {
            repository.salvarTudo();
            exibirAlerta(Alert.AlertType.INFORMATION, "Salvo", "Todas as alterações foram gravadas em arquivo!");
        });

        barraAcoes.getChildren().addAll(btnEditar, btnReabastecer, btnRemover, btnSalvarTudo);
        box.getChildren().addAll(lblTabela, tabelaProdutos, barraAcoes);
        return box;
    }

    private String obterTextoAlerta(Produto p) {
        StringBuilder sb = new StringBuilder();
        if (p instanceof ProdutoPerecivel && ((ProdutoPerecivel) p).isVencido()) {
            sb.append("VENCIDO! ");
        }
        if (p.isEstoqueBaixo()) {
            sb.append("ESTOQUE BAIXO!");
        }
        return sb.length() == 0 ? "OK" : sb.toString().trim();
    }

    private void carregarDadosArmazemNaTela() {
        if (armazemAtual != null) {
            txtNomeArmazem.setText(armazemAtual.getNome());
            txtRua.setText(armazemAtual.getEndereco().getRua());
            txtNumero.setText(armazemAtual.getEndereco().getNumero());
            txtCidade.setText(armazemAtual.getEndereco().getCidade());
            txtCapacidade.setText(String.valueOf(armazemAtual.getCapacidadeMaximaKg()));
            atualizarLabelOcupacao();
        }
    }

    private void atualizarLabelOcupacao() {
        if (armazemAtual != null) {
            lblOcupacao.setText(String.format("Ocupação: %.2f / %.2f kg (Disponível: %.2f kg)",
                    armazemAtual.getPesoOcupadoKg(),
                    armazemAtual.getCapacidadeMaximaKg(),
                    armazemAtual.getCapacidadeDisponivelKg()));
        }
    }

    private void salvarArmazem() {
        try {
            double cap = Double.parseDouble(txtCapacidade.getText().replace(",", "."));
            if (armazemAtual == null) {
                armazemAtual = new Armazem(txtNomeArmazem.getText(), txtRua.getText(),
                        txtNumero.getText(), txtCidade.getText(), cap);
                gerente.setArmazemGerenciado(armazemAtual);
            } else {
                armazemAtual.setNome(txtNomeArmazem.getText());
                armazemAtual.atualizarEndereco(txtRua.getText(), txtNumero.getText(), txtCidade.getText());
                armazemAtual.setCapacidadeMaximaKg(cap);
            }
            repository.registrarArmazem(armazemAtual);
            atualizarLabelOcupacao();
            exibirAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Dados do armazém salvos!");
        } catch (NumberFormatException ex) {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", "Capacidade máxima deve ser um número válido.");
        } catch (IllegalArgumentException ex) {
            exibirAlerta(Alert.AlertType.WARNING, "Validação", ex.getMessage());
        }
    }

    private void salvarProduto() {
        if (armazemAtual == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Aviso", "Cadastre primeiro os dados do armazém.");
            return;
        }
        try {
            String nome = txtProdNome.getText();
            String desc = txtProdDesc.getText();
            double preco = Double.parseDouble(txtProdPreco.getText().replace(",", "."));
            double peso = Double.parseDouble(txtProdPeso.getText().replace(",", "."));
            int qtd = Integer.parseInt(txtProdQtd.getText());
            int min = Integer.parseInt(txtProdMin.getText());
            int tempo = Integer.parseInt(txtProdTempo.getText());

            String tipo = cmbTipoProduto.getValue();
            Produto produto;

            if ("Alimento".equals(tipo)) {
                double temp = Double.parseDouble(txtTemperatura.getText().replace(",", "."));
                produto = new Alimento(nome, desc, preco, peso, qtd, min, tempo,
                        dpValidade.getValue(), temp, txtCategoria.getText(), chkOrganico.isSelected());
            } else if ("Bebida".equals(tipo)) {
                double temp = Double.parseDouble(txtTemperatura.getText().replace(",", "."));
                int vol = Integer.parseInt(txtVolumeMl.getText());
                produto = new Bebida(nome, desc, preco, peso, qtd, min, tempo,
                        dpValidade.getValue(), temp, vol, chkAlcoolica.isSelected());
            } else {
                int volt = cmbVoltagem.getValue();
                int gar = Integer.parseInt(txtGarantia.getText());
                produto = new Eletronico(nome, desc, preco, peso, qtd, min, tempo, volt, gar);
            }

            if (produtoEmEdicao == null) {
                armazemAtual.adicionarProduto(produto);
            } else {
                produto.setCodigo(produtoEmEdicao.getCodigo());
                armazemAtual.atualizarProduto(produto);
            }

            repository.salvarTudo();
            atualizarTabela();
            atualizarLabelOcupacao();
            limparFormularioProduto();
            exibirAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Produto salvo com sucesso!");
        } catch (NumberFormatException ex) {
            exibirAlerta(Alert.AlertType.ERROR, "Formato Inválido", "Verifique os campos numéricos do produto.");
        } catch (IllegalArgumentException ex) {
            exibirAlerta(Alert.AlertType.WARNING, "Regra de Negócio", ex.getMessage());
        }
    }

    private void carregarProdutoParaEdicao() {
        Produto selecionado = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Aviso", "Selecione um produto na tabela.");
            return;
        }
        produtoEmEdicao = selecionado;
        cmbTipoProduto.setValue(selecionado.getTipoProduto());
        cmbTipoProduto.setDisable(true);
        atualizarCamposEspecificos();

        txtProdNome.setText(selecionado.getNome());
        txtProdDesc.setText(selecionado.getDescricao());
        txtProdPreco.setText(String.valueOf(selecionado.getPrecoUnitario()));
        txtProdPeso.setText(String.valueOf(selecionado.getPesoKg()));
        txtProdQtd.setText(String.valueOf(selecionado.getQuantidadeEstoque()));
        txtProdMin.setText(String.valueOf(selecionado.getEstoqueMinimo()));
        txtProdTempo.setText(String.valueOf(selecionado.getTempoSeparacaoMinutos()));

        // Downcast com instanceof apenas para acessar atributos exclusivos da subclasse
        if (selecionado instanceof ProdutoPerecivel) {
            ProdutoPerecivel pp = (ProdutoPerecivel) selecionado;
            dpValidade.setValue(pp.getDataValidade());
            txtTemperatura.setText(String.valueOf(pp.getTemperaturaConservacao()));
            if (selecionado instanceof Alimento) {
                txtCategoria.setText(((Alimento) selecionado).getCategoria());
                chkOrganico.setSelected(((Alimento) selecionado).isOrganico());
            } else if (selecionado instanceof Bebida) {
                txtVolumeMl.setText(String.valueOf(((Bebida) selecionado).getVolumeMl()));
                chkAlcoolica.setSelected(((Bebida) selecionado).isAlcoolica());
            }
        } else if (selecionado instanceof Eletronico) {
            Eletronico el = (Eletronico) selecionado;
            cmbVoltagem.setValue(el.getVoltagem());
            txtGarantia.setText(String.valueOf(el.getGarantiaMeses()));
        }
    }

    private void abrirDialogoReabastecimento() {
        Produto selecionado = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Aviso", "Selecione um produto para reabastecer.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Reabastecer Produto");
        dialog.setHeaderText("Produto: " + selecionado.getNome());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        TextField txtQtdAdd = new TextField("10");
        DatePicker dpNovaVal = new DatePicker(LocalDate.now().plusMonths(6));

        grid.addRow(0, new Label("Quantidade a adicionar:"), txtQtdAdd);
        if (selecionado instanceof ProdutoPerecivel) {
            grid.addRow(1, new Label("Nova data de validade:"), dpNovaVal);
        }

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.OK) {
                try {
                    int qtdAdd = Integer.parseInt(txtQtdAdd.getText());
                    if (selecionado instanceof ProdutoPerecivel) {
                        armazemAtual.reabastecerProdutoPerecivel(selecionado.getCodigo(), qtdAdd, dpNovaVal.getValue());
                    } else {
                        armazemAtual.reabastecerProduto(selecionado.getCodigo(), qtdAdd);
                    }
                    repository.salvarTudo();
                    atualizarTabela();
                    atualizarLabelOcupacao();
                    exibirAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Estoque reabastecido!");
                } catch (Exception ex) {
                    exibirAlerta(Alert.AlertType.WARNING, "Erro ao Reabastecer", ex.getMessage());
                }
            }
        });
    }

    private void removerProdutoSelecionado() {
        Produto selecionado = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Aviso", "Selecione um produto para remover.");
            return;
        }
        armazemAtual.removerProduto(selecionado.getCodigo());
        repository.salvarTudo();
        atualizarTabela();
        atualizarLabelOcupacao();
        limparFormularioProduto();
    }

    private void limparFormularioProduto() {
        produtoEmEdicao = null;
        cmbTipoProduto.setDisable(false);
        txtProdNome.clear();
        txtProdDesc.clear();
        txtProdPreco.clear();
        txtProdPeso.clear();
        txtProdQtd.clear();
        txtProdMin.clear();
        txtProdTempo.clear();
        txtCategoria.clear();
        txtVolumeMl.clear();
    }

    private void atualizarTabela() {
        listaObservavelProdutos.clear();
        if (armazemAtual != null) {
            listaObservavelProdutos.addAll(armazemAtual.listarProdutos());
        }
        tabelaProdutos.refresh();
    }

    private void exibirAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}