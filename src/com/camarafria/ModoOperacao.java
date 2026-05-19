package com.camarafria;

/**
 * Enum que representa os modos de operação da Câmara Fria.
 *
 * <p>Define os estados operacionais disponíveis para o sistema térmico,
 * cada um com uma descrição legível para logs e relatórios.</p>
 *
 * @author Sistema Câmara Fria Inteligente
 * @version 1.0
 */
public enum ModoOperacao {

    /** Modo padrão de refrigeração contínua. */
    REFRIGERACAO("Refrigeração Contínua"),

    /** Modo de congelamento rápido para cargas recém-chegadas. */
    CONGELAMENTO_RAPIDO("Congelamento Rápido"),

    /** Modo econômico com ciclos intermitentes de compressor. */
    ECONOMIA("Economia de Energia"),

    /** Modo de degelo programado para manutenção do evaporador. */
    DEGELO("Degelo Programado"),

    /** Modo de emergência – mantém temperatura mínima segura. */
    EMERGENCIA("Emergência Térmica");

    private final String descricao;

    ModoOperacao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Retorna a descrição legível do modo de operação.
     *
     * @return descrição textual do modo
     */
    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
