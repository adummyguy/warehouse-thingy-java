package com.armazem.model.interfaces;

import com.armazem.model.entities.Produto;
import java.util.List;

/**
 * Contrato de gerenciamento de produtos em um estoque.
 */
public interface GerenciavelEstoque {
    void adicionarProduto(Produto produto);
    void atualizarProduto(Produto produtoAtualizado);
    boolean removerProduto(int codigoProduto);
    Produto buscarProduto(int codigoProduto);
    List<Produto> listarProdutos();
}