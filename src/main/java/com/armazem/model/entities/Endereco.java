package com.armazem.model.entities;

import java.io.Serializable;

public class Endereco implements Serializable {
    private static final long serialVersionUID = 1L;

    private String rua;
    private String numero;
    private String cidade;

    public Endereco() {
        this.rua = "Não informada";
        this.numero = "S/N";
        this.cidade = "Não informada";
    }

    public Endereco(String rua, String numero, String cidade) {
        setRua(rua);
        setNumero(numero);
        setCidade(cidade);
    }

    public String getRua() { return rua; }
    public void setRua(String rua) {
        if (rua == null || rua.trim().length() < 3) {
            throw new IllegalArgumentException("A rua deve ter no mínimo 3 caracteres.");
        }
        this.rua = rua.trim();
    }

    public String getNumero() { return numero; }
    public void setNumero(String numero) {
        if (numero == null || numero.trim().isEmpty()) {
            throw new IllegalArgumentException("O número do endereço é obrigatório.");
        }
        this.numero = numero.trim();
    }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) {
        if (cidade == null || cidade.trim().length() < 3) {
            throw new IllegalArgumentException("A cidade deve ter no mínimo 3 caracteres.");
        }
        this.cidade = cidade.trim();
    }

    @Override
    public String toString() {
        return rua + ", " + numero + " - " + cidade;
    }
}