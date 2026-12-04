package com.armazem.model.entities;

import com.armazem.model.interfaces.Fragil;

public class Eletronico extends Produto implements Fragil {
    private static final long serialVersionUID = 1L;

    private int voltagem;
    private int garantiaMeses;

    public Eletronico() {
        super();
    }

    public Eletronico(String nome, String descricao, double precoUnitario, double pesoKg,
                      int quantidadeEstoque, int estoqueMinimo, int tempoSeparacaoMinutos,
                      int voltagem, int garantiaMeses) {
        super(nome, descricao, precoUnitario, pesoKg, quantidadeEstoque, estoqueMinimo, tempoSeparacaoMinutos);
        setVoltagem(voltagem);
        setGarantiaMeses(garantiaMeses);
    }

    public int getVoltagem() { return voltagem; }
    public void setVoltagem(int voltagem) {
        if (voltagem != 110 && voltagem != 220) {
            throw new IllegalArgumentException("A voltagem deve ser 110 ou 220."); // RN01
        }
        this.voltagem = voltagem;
    }

    public int getGarantiaMeses() { return garantiaMeses; }
    public void setGarantiaMeses(int garantiaMeses) {
        if (garantiaMeses < 0 || garantiaMeses > 60) {
            throw new IllegalArgumentException("A garantia do eletrônico deve estar entre 0 e 60 meses."); // RN01
        }
        this.garantiaMeses = garantiaMeses;
    }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * 0.05; // RN05: 5%
    }

    @Override
    public double getTaxaEmbalagemEspecial() {
        return Fragil.TAXA_EMBALAGEM_PADRAO; // RN06: R$ 4,00
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Equipamento sensível: evitar quedas, umidade e empilhamento excessivo.";
    }

    @Override
    public String getTipoProduto() {
        return "Eletrônico";
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + String.format(" | Voltagem: %dV | Garantia: %d meses | Frágil",
                voltagem, garantiaMeses);
    }
}