package com.armazem.model.entities;

import com.armazem.model.interfaces.GerenciavelEstoque;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Armazem implements GerenciavelEstoque, Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    // Composição: Endereco é criado e mantido pelo próprio Armazem
    private Endereco endereco;
    private double capacidadeMaximaKg;
    // Agregação: lista de produtos armazenados
    private List<Produto> produtos;
    private int proximoCodigoProduto;

    public Armazem() {
        this.endereco = new Endereco();
        this.produtos = new ArrayList<>();
        this.proximoCodigoProduto = 1; // RN02
    }

    public Armazem(String nome, String rua, String numero, String cidade, double capacidadeMaximaKg) {
        this();
        setNome(nome);
        this.endereco = new Endereco(rua, numero, cidade); // Composição
        setCapacidadeMaximaKg(capacidadeMaximaKg);
    }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3) {
            throw new IllegalArgumentException("O nome do armazém deve ter no mínimo 3 caracteres."); // RN01
        }
        this.nome = nome.trim();
    }

    public Endereco getEndereco() { return endereco; }
    public void atualizarEndereco(String rua, String numero, String cidade) {
        this.endereco.setRua(rua);
        this.endereco.setNumero(numero);
        this.endereco.setCidade(cidade);
    }

    public double getCapacidadeMaximaKg() { return capacidadeMaximaKg; }
    public void setCapacidadeMaximaKg(double capacidadeMaximaKg) {
        if (capacidadeMaximaKg <= 0) {
            throw new IllegalArgumentException("A capacidade máxima deve ser maior que zero.");
        }
        if (capacidadeMaximaKg < getPesoOcupadoKg()) {
            throw new IllegalArgumentException("A nova capacidade não pode ser menor que o peso já ocupado (" +
                    String.format("%.2f kg", getPesoOcupadoKg()) + ").");
        }
        this.capacidadeMaximaKg = capacidadeMaximaKg;
    }

    public double getPesoOcupadoKg() {
        double total = 0;
        for (Produto p : produtos) {
            total += p.getPesoTotalEmEstoque(); // RN03
        }
        return total;
    }

    public double getCapacidadeDisponivelKg() {
        return capacidadeMaximaKg - getPesoOcupadoKg();
    }

    private void validarCapacidadeParaAlteracao(double pesoAdicionalKg) {
        double disponivel = getCapacidadeDisponivelKg();
        if (pesoAdicionalKg > disponivel + 1e-6) {
            throw new IllegalArgumentException(String.format(
                    "Capacidade máxima excedida! Espaço disponível: %.2f kg. Peso excedente: %.2f kg.",
                    disponivel, pesoAdicionalKg - disponivel)); // RN03
        }
    }

    @Override
    public void adicionarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto inválido.");
        }
        validarCapacidadeParaAlteracao(produto.getPesoTotalEmEstoque()); // RN03
        produto.setCodigo(proximoCodigoProduto++); // RN02
        produtos.add(produto);
    }

    @Override
    public void atualizarProduto(Produto produtoAtualizado) {
        Produto existente = buscarProduto(produtoAtualizado.getCodigo());
        if (existente == null) {
            throw new IllegalArgumentException("Produto não encontrado para atualização.");
        }
        double diferencaPeso = produtoAtualizado.getPesoTotalEmEstoque() - existente.getPesoTotalEmEstoque();
        if (diferencaPeso > 0) {
            validarCapacidadeParaAlteracao(diferencaPeso); // RN03
        }
        int idx = produtos.indexOf(existente);
        produtos.set(idx, produtoAtualizado);
    }

    public void reabastecerProduto(int codigoProduto, int quantidade) {
        Produto p = buscarProduto(codigoProduto);
        if (p == null) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        validarCapacidadeParaAlteracao(p.getPesoKg() * quantidade); // RN03
        p.reabastecer(quantidade);
    }

    public void reabastecerProdutoPerecivel(int codigoProduto, int quantidade, java.time.LocalDate novaValidade) {
        Produto p = buscarProduto(codigoProduto);
        if (!(p instanceof ProdutoPerecivel)) {
            throw new IllegalArgumentException("O produto selecionado não é perecível.");
        }
        validarCapacidadeParaAlteracao(p.getPesoKg() * quantidade); // RN03
        ((ProdutoPerecivel) p).reabastecer(quantidade, novaValidade); // Sobrecarga
    }

    @Override
    public boolean removerProduto(int codigoProduto) {
        Produto p = buscarProduto(codigoProduto);
        if (p != null) {
            return produtos.remove(p);
        }
        return false;
    }

    @Override
    public Produto buscarProduto(int codigoProduto) {
        for (Produto p : produtos) {
            if (p.getCodigo() == codigoProduto) {
                return p;
            }
        }
        return null;
    }

    @Override
    public List<Produto> listarProdutos() {
        return new ArrayList<>(produtos);
    }

    /**
     * Retorna apenas produtos não vencidos e com estoque > 0 para o Cliente (RN04).
     */
    public List<Produto> listarProdutosDisponiveisParaCliente() {
        List<Produto> disponiveis = new ArrayList<>();
        for (Produto p : produtos) {
            boolean vencido = (p instanceof ProdutoPerecivel) && ((ProdutoPerecivel) p).isVencido();
            if (!vencido && p.getQuantidadeEstoque() > 0) {
                disponiveis.add(p);
            }
        }
        return disponiveis;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) — Capacidade: %.1f / %.1f kg",
                nome, endereco.getCidade(), getPesoOcupadoKg(), capacidadeMaximaKg);
    }
}