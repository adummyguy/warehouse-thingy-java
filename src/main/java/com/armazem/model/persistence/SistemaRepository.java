package com.armazem.model.persistence;

import com.armazem.model.entities.*;
import com.armazem.model.interfaces.Persistivel;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Gerencia todos os dados do sistema e realiza serialização em arquivo (RN10).
 */
public class SistemaRepository implements Persistivel<SistemaRepository.DadosSistema> {

    private static final String ARQUIVO_DADOS = "dados_armazem.dat";
    private DadosSistema dados;

    public static class DadosSistema implements Serializable {
        private static final long serialVersionUID = 1L;
        public List<Usuario> usuarios = new ArrayList<>();
        public List<Armazem> armazens = new ArrayList<>();
        public List<Pedido> pedidos = new ArrayList<>();
    }

    public SistemaRepository() {
        this.dados = carregar();
        if (this.dados.usuarios.isEmpty() && this.dados.armazens.isEmpty()) {
            popularDadosIniciais();
            salvar(this.dados);
        }
    }

    @Override
    public void salvar(DadosSistema dadosParaSalvar) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARQUIVO_DADOS))) {
            oos.writeObject(dadosParaSalvar);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar dados no arquivo: " + e.getMessage(), e);
        }
    }

    public void salvarTudo() {
        salvar(this.dados);
    }

    @Override
    public DadosSistema carregar() {
        File arquivo = new File(ARQUIVO_DADOS);
        if (!arquivo.exists()) {
            return new DadosSistema();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            return (DadosSistema) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new DadosSistema();
        }
    }

    private void popularDadosIniciais() {
        Armazem armazemCentral = new Armazem("Centro Logístico Norte", "Av. Principal", "1000", "Belém", 5000.0);

        // Produtos iniciais (inclusive com os valores do exemplo do enunciado para conferência!)
        Alimento arroz = new Alimento("Arroz 5 kg", "Arroz branco tipo 1", 25.00, 5.0,
                50, 10, 2, LocalDate.now().plusMonths(8), 22.0, "Grãos", false);
        Eletronico monitor = new Eletronico("Monitor 24 pol.", "Monitor Full HD IPS", 800.00, 3.5,
                15, 3, 5, 110, 12);
        Bebida suco = new Bebida("Suco de Uva Integral", "Garrafa de vidro", 18.00, 1.5,
                4, 5, 2, LocalDate.now().plusMonths(4), 6.0, 1000, false); // Estoque baixo para alerta

        armazemCentral.adicionarProduto(arroz);
        armazemCentral.adicionarProduto(monitor);
        armazemCentral.adicionarProduto(suco);

        GerenteArmazem gerente = new GerenteArmazem("Carlos Silva", "gerente@armazem.com", "123456", armazemCentral);
        Cliente cliente = new Cliente("Ana Souza", "cliente@email.com", "123456");

        dados.armazens.add(armazemCentral);
        dados.usuarios.add(gerente);
        dados.usuarios.add(cliente);
    }

    public Usuario autenticar(String email, String senha) {
        if (email == null || senha == null) return null;
        for (Usuario u : dados.usuarios) {
            if (u.getEmail().equalsIgnoreCase(email.trim()) && u.getSenha().equals(senha)) {
                return u;
            }
        }
        return null;
    }

    public void cadastrarUsuario(Usuario novoUsuario) {
        for (Usuario u : dados.usuarios) {
            if (u.getEmail().equalsIgnoreCase(novoUsuario.getEmail())) {
                throw new IllegalArgumentException("Já existe um usuário cadastrado com este e-mail.");
            }
        }
        dados.usuarios.add(novoUsuario);
        salvarTudo();
    }

    public List<Armazem> getArmazens() { return dados.armazens; }
    public List<Pedido> getPedidos() { return dados.pedidos; }

    public void registrarArmazem(Armazem armazem) {
        if (!dados.armazens.contains(armazem)) {
            dados.armazens.add(armazem);
        }
        salvarTudo();
    }

    public void registrarPedido(Pedido pedido) {
        if (!dados.pedidos.contains(pedido)) {
            dados.pedidos.add(pedido);
        }
        salvarTudo();
    }
}