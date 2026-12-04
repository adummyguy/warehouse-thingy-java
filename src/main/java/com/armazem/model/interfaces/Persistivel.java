package com.armazem.model.interfaces;

/**
 * Contrato opcional para persistência de dados do sistema.
 */
public interface Persistivel<T> {
    void salvar(T dados);
    T carregar();
}