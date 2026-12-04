package com.armazem.model.entities;

import com.armazem.model.interfaces.Fragil;
import java.io.Serializable;

public class ItemPedido implements Serializable {
    private static final long serialVersionUID = 1L;

    // Agregação: referencia o produto escolhido
    private Produto produto;
    private int quantidade;

    public ItemPedido() {}

    public ItemPedido(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        this.produto = produto;
        setQuantidade(quantidade);
    }

    public Produto getProduto() { return produto; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade do item deve ser maior que zero."); // RN07
        }
        if (quantidade > produto.getQuantidadeEstoque()) {
            throw new IllegalArgumentException(String.format(
                    "Quantidade solicitada (%d) excede o estoque disponível (%d) de %s.",
                    quantidade, produto.getQuantidadeEstoque(), produto.getNome())); // RN07
        }
        this.quantidade = quantidade;
    }

    public double getTaxaEmbalagemUnitaria() {
        // Uso polimórfico da interface Fragil sem depender das classes concretas
        if (produto instanceof Fragil) {
            return ((Fragil) produto).getTaxaEmbalagemEspecial(); // RN06
        }
        return 0.0;
    }

    public double calcularSubtotal() {
        // RN07: (preço unitário + taxa de manuseio + taxa de embalagem especial) * quantidade
        double valorUnitarioComTaxas = produto.getPrecoUnitario()
                + produto.calcularTaxaManuseio()
                + getTaxaEmbalagemUnitaria();
        return valorUnitarioComTaxas * quantidade;
    }

    public int calcularTempoSeparacaoTotal() {
        // RN08: tempo de separação (por unidade) * quantidade
        return produto.getTempoSeparacaoMinutos() * quantidade;
    }
}