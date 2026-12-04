package com.armazem.model.entities;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String STATUS_ABERTO = "ABERTO";
    public static final String STATUS_FINALIZADO = "FINALIZADO";

    private Cliente cliente;
    private Armazem armazem;
    // Composição: lista de ItemPedido criada e gerenciada pelo próprio Pedido
    private List<ItemPedido> itens;
    private String status;
    private LocalDateTime dataHora;

    public Pedido() {
        this.itens = new ArrayList<>();
        this.status = STATUS_ABERTO;
        this.dataHora = LocalDateTime.now();
    }

    public Pedido(Cliente cliente, Armazem armazem) {
        this();
        if (cliente == null || armazem == null) {
            throw new IllegalArgumentException("Cliente e Armazém são obrigatórios para criar um pedido.");
        }
        this.cliente = cliente;
        this.armazem = armazem;
    }

    public Cliente getCliente() { return cliente; }
    public Armazem getArmazem() { return armazem; }
    public String getStatus() { return status; }
    public LocalDateTime getDataHora() { return dataHora; }

    public List<ItemPedido> getItens() {
        return new ArrayList<>(itens);
    }

    private void validarPedidoAberto() {
        if (STATUS_FINALIZADO.equals(this.status)) {
            throw new IllegalStateException("Este pedido já está FINALIZADO e não pode ser alterado."); // RN09
        }
    }

    public void adicionarItem(Produto produto, int quantidade) {
        validarPedidoAberto();
        if (produto == null) {
            throw new IllegalArgumentException("Selecione um produto válido.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        // RN07: Adicionar um produto que já está no pedido soma a quantidade ao item existente
        for (ItemPedido itemExistente : itens) {
            if (itemExistente.getProduto().getCodigo() == produto.getCodigo()) {
                itemExistente.setQuantidade(itemExistente.getQuantidade() + quantidade);
                return;
            }
        }

        // Composição: o próprio Pedido instancia o ItemPedido
        ItemPedido novoItem = new ItemPedido(produto, quantidade);
        itens.add(novoItem);
    }

    public void removerItem(ItemPedido item) {
        validarPedidoAberto();
        itens.remove(item);
    }

    public double calcularTotal() {
        double total = 0.0;
        for (ItemPedido item : itens) {
            total += item.calcularSubtotal(); // RN08
        }
        return total;
    }

    public int calcularTempoEsperaTotal() {
        int tempoTotal = 0;
        for (ItemPedido item : itens) {
            tempoTotal += item.calcularTempoSeparacaoTotal(); // RN08
        }
        return tempoTotal;
    }

    public void finalizarPedido() {
        validarPedidoAberto();
        if (itens.isEmpty()) {
            throw new IllegalStateException("Só é possível finalizar um pedido com pelo menos um item."); // RN09
        }

        // Primeiro valida se todos os itens ainda têm estoque suficiente (RN09)
        for (ItemPedido item : itens) {
            Produto p = item.getProduto();
            if (item.getQuantidade() > p.getQuantidadeEstoque()) {
                throw new IllegalStateException(String.format(
                        "Estoque insuficiente para o item '%s'. Disponível: %d, Solicitado: %d.",
                        p.getNome(), p.getQuantidadeEstoque(), item.getQuantidade()));
            }
        }

        // Efetiva a baixa no estoque de todos os produtos
        for (ItemPedido item : itens) {
            item.getProduto().baixarEstoque(item.getQuantidade());
        }

        this.status = STATUS_FINALIZADO;
        this.dataHora = LocalDateTime.now();
    }
}