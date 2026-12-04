package com.armazem.model.entities;

import com.armazem.model.interfaces.Fragil;
import java.time.LocalDate;

public class Bebida extends ProdutoPerecivel implements Fragil {
    private static final long serialVersionUID = 1L;

    private int volumeMl;
    private boolean alcoolica;

    public Bebida() {
        super();
    }

    public Bebida(String nome, String descricao, double precoUnitario, double pesoKg,
                  int quantidadeEstoque, int estoqueMinimo, int tempoSeparacaoMinutos,
                  LocalDate dataValidade, double temperaturaConservacao,
                  int volumeMl, boolean alcoolica) {
        super(nome, descricao, precoUnitario, pesoKg, quantidadeEstoque, estoqueMinimo,
              tempoSeparacaoMinutos, dataValidade, temperaturaConservacao);
        setVolumeMl(volumeMl);
        setAlcoolica(alcoolica);
    }

    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) {
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("O volume da bebida (ml) deve ser maior que zero."); // RN01
        }
        this.volumeMl = volumeMl;
    }

    public boolean isAlcoolica() { return alcoolica; }
    public void setAlcoolica(boolean alcoolica) {
        this.alcoolica = alcoolica;
    }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * 0.03; // RN05: 3%
    }

    @Override
    public double getTaxaEmbalagemEspecial() {
        return Fragil.TAXA_EMBALAGEM_PADRAO; // RN06: R$ 4,00
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Manter garrafas na vertical e proteger contra impactos.";
    }

    @Override
    public String getTipoProduto() {
        return "Bebida";
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + String.format(" | Volume: %d ml | Alcoólica: %s | Frágil",
                volumeMl, alcoolica ? "Sim" : "Não");
    }
}