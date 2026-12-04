package com.armazem.model.entities;

public class GerenteArmazem extends Usuario {
    private static final long serialVersionUID = 1L;

    // Agregação: referencia o armazém que gerencia
    private Armazem armazemGerenciado;

    public GerenteArmazem() {
        super();
    }

    public GerenteArmazem(String nome, String email, String senha) {
        super(nome, email, senha);
    }

    public GerenteArmazem(String nome, String email, String senha, Armazem armazemGerenciado) {
        super(nome, email, senha);
        this.armazemGerenciado = armazemGerenciado;
    }

    public Armazem getArmazemGerenciado() { return armazemGerenciado; }
    public void setArmazemGerenciado(Armazem armazemGerenciado) {
        this.armazemGerenciado = armazemGerenciado;
    }

    @Override
    public String getPerfil() {
        return "Gerente do Armazém";
    }
}