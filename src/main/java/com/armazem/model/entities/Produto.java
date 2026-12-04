package com.armazem.model.entities;

import java.io.Serializable;

public abstract class Produto implements Serializable {
    private static final long serialVersionUID = 1L;

    private int codigo;
    private String nome;
    private String descricao;
    private double precoUnitario;
    private double pesoKg;
    private int quantidadeEstoque;
    private int estoqueMinimo;
    private int tempoSeparacaoMinutos;

    public Produto() {}

    public Produto(String nome, String descricao, double precoUnitario, double pesoKg,
                   int quantidadeEstoque, int estoqueMinimo, int tempoSeparacaoMinutos) {
        setNome(nome);
        setDescricao(descricao);
        setPrecoUnitario(precoUnitario);
        setPesoKg(pesoKg);
        setQuantidadeEstoque(quantidadeEstoque);
        setEstoqueMinimo(estoqueMinimo);
        setTempoSeparacaoMinutos(tempoSeparacaoMinutos);
    }

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) {
        if (codigo < 0) {
            throw new IllegalArgumentException("Código inválido.");
        }
        this.codigo = codigo;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3) {
            throw new IllegalArgumentException("O nome do produto deve ter no mínimo 3 caracteres."); // RN01
        }
        this.nome = nome.trim();
    }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) {
        this.descricao = (descricao == null) ? "" : descricao.trim();
    }

    public double getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(double precoUnitario) {
        if (precoUnitario <= 0) {
            throw new IllegalArgumentException("O preço unitário deve ser maior que zero."); // RN01
        }
        this.precoUnitario = precoUnitario;
    }

    public double getPesoKg() { return pesoKg; }
    public void setPesoKg(double pesoKg) {
        if (pesoKg <= 0) {
            throw new IllegalArgumentException("O peso (kg) deve ser maior que zero."); // RN01
        }
        this.pesoKg = pesoKg;
    }

    public int getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(int quantidadeEstoque) {
        if (quantidadeEstoque < 0) {
            throw new IllegalArgumentException("A quantidade em estoque não pode ser negativa."); // RN01
        }
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public int getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(int estoqueMinimo) {
        if (estoqueMinimo < 0) {
            throw new IllegalArgumentException("O estoque mínimo não pode ser negativo."); // RN01
        }
        this.estoqueMinimo = estoqueMinimo;
    }

    public int getTempoSeparacaoMinutos() { return tempoSeparacaoMinutos; }
    public void setTempoSeparacaoMinutos(int tempoSeparacaoMinutos) {
        if (tempoSeparacaoMinutos <= 0) {
            throw new IllegalArgumentException("O tempo de separação deve ser maior que zero."); // RN01
        }
        this.tempoSeparacaoMinutos = tempoSeparacaoMinutos;
    }

    public double getPesoTotalEmEstoque() {
        return pesoKg * quantidadeEstoque;
    }

    public boolean isEstoqueBaixo() {
        return quantidadeEstoque <= estoqueMinimo; // RN04
    }

    /**
     * Reabastece o estoque com novas unidades.
     */
    public void reabastecer(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade de reabastecimento deve ser maior que zero.");
        }
        this.quantidadeEstoque += quantidade;
    }

    /**
     * Dá baixa no estoque após finalização de pedido.
     */
    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0 || quantidade > this.quantidadeEstoque) {
            throw new IllegalArgumentException("Estoque insuficiente para o produto: " + nome);
        }
        this.quantidadeEstoque -= quantidade;
    }

    // Métodos polimórficos obrigatórios
    public abstract double calcularTaxaManuseio();
    public abstract String getTipoProduto();

    public String exibirDetalhes() {
        return String.format("[%d] %s (%s) - R$ %.2f | Peso: %.2f kg | Estoque: %d (Mín: %d) | Separação: %d min/un",
                codigo, nome, getTipoProduto(), precoUnitario, pesoKg, quantidadeEstoque, estoqueMinimo, tempoSeparacaoMinutos);
    }

    @Override
    public String toString() {
        return exibirDetalhes();
    }
}