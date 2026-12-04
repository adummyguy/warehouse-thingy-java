package com.armazem.model.entities;

import java.io.Serializable;

public abstract class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private String email;
    private String senha;

    public Usuario() {}

    public Usuario(String nome, String email, String senha) {
        setNome(nome);
        setEmail(email);
        setSenha(senha);
    }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3) {
            throw new IllegalArgumentException("O nome deve ter no mínimo 3 caracteres."); // RN01
        }
        this.nome = nome.trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !email.contains("@") || email.trim().length() < 5) {
            throw new IllegalArgumentException("E-mail inválido (deve conter '@')."); // RN01
        }
        this.email = email.trim().toLowerCase();
    }

    public String getSenha() { return senha; }
    public void setSenha(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 6 caracteres."); // RN01
        }
        this.senha = senha;
    }

    public abstract String getPerfil();

    @Override
    public String toString() {
        return nome + " (" + email + ")";
    }
}