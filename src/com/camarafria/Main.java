package com.camarafria;

/**
 * Classe principal de demonstracao do padrao Memento.
 *
 * <p>Simula um fluxo real de operacao da Camara Fria Inteligente onde
 * o operador altera parametros termicos, salva estados seguros e
 * executa rollback quando o teste de estabilidade falha.</p>
 *
 * <h3>Cenarios de Teste:</h3>
 * <ol>
 *   <li>Configuracao inicial segura (Refrigeracao Continua).</li>
 *   <li>Ajuste valido para Congelamento Rapido – snapshot salvo.</li>
 *   <li>Ajuste valido para Economia de Energia – snapshot salvo.</li>
 *   <li>Alteracao INVALIDA (limites invertidos) – teste falha, undo executado.</li>
 *   <li>Alteracao INVALIDA (margem insuficiente) – teste falha, undo executado.</li>
 *   <li>Multiplos undos consecutivos para demonstrar a pilha LIFO.</li>
 * </ol>
 *
 * @author Sistema Camara Fria Inteligente
 * @version 1.0
 */
public class Main {

    // ──────────────────── Utilitarios de Formatacao ─────────────────────────

    private static final String SEPARADOR =
            "=".repeat(70);
    private static final String SEPARADOR_LEVE =
            "-".repeat(70);

    private static void titulo(String texto) {
        System.out.println();
        System.out.println(SEPARADOR);
        System.out.printf("  %s%n", texto);
        System.out.println(SEPARADOR);
    }

    private static void subtitulo(String texto) {
        System.out.println();
        System.out.println(SEPARADOR_LEVE);
        System.out.printf("  %s%n", texto);
        System.out.println(SEPARADOR_LEVE);
    }

    private static void exibirEstadoAtual(ConfiguracaoCamara camara) {
        System.out.println();
        System.out.println("   Estado atual: " + camara);
        System.out.println();
    }

    // ──────────────────────── Metodo Principal ──────────────────────────────

    public static void main(String[] args) {

        // ──────────────────── Instanciar os participantes ──────────────────
        titulo("PADRAO MEMENTO - Configuracao Segura de Parametros Termicos");
        System.out.println("   Sistema: Camara Fria Inteligente (TCC)");
        System.out.println("   Objetivo: Demonstrar Undo seguro com snapshots imutaveis");

        ConfiguracaoCamara camara = new ConfiguracaoCamara(
                -18.0, -25.0, -5.0, ModoOperacao.REFRIGERACAO
        );
        HistoricoConfiguracoes historico = new HistoricoConfiguracoes();

        // ─────────── Cenario 1: Configuracao Inicial ───────────────────────
        subtitulo("CENARIO 1 - Configuracao Inicial (estado base seguro)");
        exibirEstadoAtual(camara);

        System.out.println("   >> Salvando configuracao inicial como ponto de restauracao...");
        historico.salvar(camara.criarSnapshot());

        // ─────────── Cenario 2: Ajuste Valido – Congelamento Rapido ────────
        subtitulo("CENARIO 2 - Ajuste: Congelamento Rapido (valido)");

        camara.configurar(-30.0, -40.0, -15.0, ModoOperacao.CONGELAMENTO_RAPIDO);
        exibirEstadoAtual(camara);

        if (camara.testarEstabilidade()) {
            System.out.println("   >> Teste aprovado! Salvando snapshot...");
            historico.salvar(camara.criarSnapshot());
        }

        // ─────────── Cenario 3: Ajuste Valido – Economia ──────────────────
        subtitulo("CENARIO 3 - Ajuste: Economia de Energia (valido)");

        camara.configurar(-10.0, -20.0, 0.0, ModoOperacao.ECONOMIA);
        exibirEstadoAtual(camara);

        if (camara.testarEstabilidade()) {
            System.out.println("   >> Teste aprovado! Salvando snapshot...");
            historico.salvar(camara.criarSnapshot());
        }

        // ─────────── Cenario 4: Alteracao INVALIDA – Limites Invertidos ────
        subtitulo("CENARIO 4 - Alteracao INVALIDA (limites invertidos)");

        System.out.println("   >> Operador tenta configurar limites invertidos...");
        camara.configurar(-5.0, 10.0, -20.0, ModoOperacao.DEGELO);
        exibirEstadoAtual(camara);

        if (!camara.testarEstabilidade()) {
            System.out.println();
            System.out.println("   ** FALHA DETECTADA! Executando UNDO... **");
            CamaraMemento ultimoSeguro = historico.desfazer();
            camara.restaurar(ultimoSeguro);
            exibirEstadoAtual(camara);
        }

        // ─────────── Cenario 5: Alteracao INVALIDA – Margem Insuficiente ───
        subtitulo("CENARIO 5 - Alteracao INVALIDA (margem insuficiente)");

        System.out.println("   >> Operador configura setpoint proximo demais do limite...");
        camara.configurar(-9.5, -10.0, 0.0, ModoOperacao.ECONOMIA);
        exibirEstadoAtual(camara);

        if (!camara.testarEstabilidade()) {
            System.out.println();
            System.out.println("   ** FALHA DETECTADA! Executando UNDO... **");
            CamaraMemento ultimoSeguro = historico.desfazer();
            camara.restaurar(ultimoSeguro);
            exibirEstadoAtual(camara);
        }

        // ─────────── Cenario 6: Multiplos Undos Consecutivos ───────────────
        subtitulo("CENARIO 6 - Demonstracao de multiplos Undos (pilha LIFO)");

        historico.exibirHistorico();
        System.out.println();

        System.out.println("   >> Executando undos consecutivos ate esvaziar a pilha...");
        int contador = 1;
        while (historico.possuiHistorico()) {
            System.out.printf("%n   --- Undo #%d ---%n", contador);
            CamaraMemento anterior = historico.desfazer();
            camara.restaurar(anterior);
            exibirEstadoAtual(camara);
            contador++;
        }

        // Tentativa de undo com pilha vazia
        System.out.println("   >> Tentando undo com pilha vazia...");
        CamaraMemento resultado = historico.desfazer();
        camara.restaurar(resultado);

        // ─────────── Resumo Final ──────────────────────────────────────────
        titulo("EXECUCAO FINALIZADA");
        System.out.println("   Todos os cenarios foram executados com sucesso.");
        System.out.println("   O padrao Memento garantiu rollback seguro em caso de falha.");
        System.out.println("   Estado final: " + camara);
        System.out.println(SEPARADOR);
        System.out.println();
    }
}
