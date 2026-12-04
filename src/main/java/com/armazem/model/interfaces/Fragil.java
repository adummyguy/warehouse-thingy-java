package com.armazem.model.interfaces;

public interface Fragil {
    double TAXA_EMBALAGEM_PADRAO = 4.00; // RN06

    double getTaxaEmbalagemEspecial();
    String getInstrucoesManuseio();
}