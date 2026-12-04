package com.armazem.model.entities;

import java.time.LocalDate;

public class Alimento extends ProdutoPerecivel {
    private static final long serialVersionUID = 1L;

    private String categoria;
    private boolean organico;

    public Alimento() {
        super();
    }

    public Alimento(String nome, String descricao, double precoUnitario, double pesoKg,
                    int quantidadeEstoque, int estoqueMinimo, int tempoSeparacaoMinutos,
                    LocalDate dataValidade, double temperaturaConservacao,
                    String categoria, boolean organico) {
        super(nome, descricao, precoUnitario, pesoKg, quantidadeEstoque, estoqueMinimo,
              tempoSeparacaoMinutos, dataValidade, temperaturaConservacao);
        setCategoria(categoria);
        setOrganico(organico);
    }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().length() < 3) {
            throw new IllegalArgumentException("A categoria do alimento deve ter no mínimo 3 caracteres.");
        }
        this.categoria = categoria.trim();
    }

    public boolean isOrganico() { return organico; }
    public void setOrganico(boolean organico) {
        this.organico = organico;
    }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * 0.02; // RN05: 2%
    }

    @Override
    public String getTipoProduto() {
        return "Alimento";
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + String.format(" | Categoria: %s | Orgânico: %s",
                categoria, organico ? "Sim" : "Não");
    }
}