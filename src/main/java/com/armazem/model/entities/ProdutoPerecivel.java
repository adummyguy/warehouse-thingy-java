package com.armazem.model.entities;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public abstract class ProdutoPerecivel extends Produto {
    private static final long serialVersionUID = 1L;

    private LocalDate dataValidade;
    private double temperaturaConservacao;

    public ProdutoPerecivel() {
        super();
    }

    public ProdutoPerecivel(String nome, String descricao, double precoUnitario, double pesoKg,
                            int quantidadeEstoque, int estoqueMinimo, int tempoSeparacaoMinutos,
                            LocalDate dataValidade, double temperaturaConservacao) {
        super(nome, descricao, precoUnitario, pesoKg, quantidadeEstoque, estoqueMinimo, tempoSeparacaoMinutos);
        setDataValidade(dataValidade);
        setTemperaturaConservacao(temperaturaConservacao);
    }

    public LocalDate getDataValidade() { return dataValidade; }
    public void setDataValidade(LocalDate dataValidade) {
        if (dataValidade == null) {
            throw new IllegalArgumentException("A data de validade é obrigatória para perecíveis.");
        }
        if (dataValidade.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Perecíveis não podem ser cadastrados com data de validade no passado."); // RN04
        }
        this.dataValidade = dataValidade;
    }

    /**
     * Permite configurar uma data passada exclusivamente para simular/carregar itens que já venceram.
     */
    public void definirDataValidadeHistorica(LocalDate data) {
        this.dataValidade = data;
    }

    public double getTemperaturaConservacao() { return temperaturaConservacao; }
    public void setTemperaturaConservacao(double temperaturaConservacao) {
        this.temperaturaConservacao = temperaturaConservacao;
    }

    public boolean isVencido() {
        return dataValidade != null && dataValidade.isBefore(LocalDate.now()); // RN04
    }

    /**
     * Sobrecarga de método da superclasse: reabastece atualizando a validade do novo lote.
     */
    public void reabastecer(int quantidade, LocalDate novaValidade) {
        setDataValidade(novaValidade); // Valida antes de alterar estoque
        super.reabastecer(quantidade);
    }

    @Override
    public String exibirDetalhes() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String statusValidade = isVencido() ? " [VENCIDO]" : "";
        return super.exibirDetalhes() + String.format(" | Validade: %s%s | Temp: %.1f°C",
                dataValidade.format(fmt), statusValidade, temperaturaConservacao);
    }
}