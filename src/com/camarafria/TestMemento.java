package com.camarafria;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Classe de testes unitarios para validacao do padrao Memento.
 *
 * <p>Utiliza captura de {@code System.out} para verificar saidas e
 * assertions manuais para validar o comportamento de cada componente.</p>
 *
 * @author Sistema Camara Fria Inteligente
 * @version 1.0
 */
public class TestMemento {

    // ──────────────────── Contadores de Teste ───────────────────────────────

    private static int totalTestes = 0;
    private static int testesPassaram = 0;
    private static int testesFalharam = 0;

    // ──────────────────── Captura de System.out ─────────────────────────────

    private static final PrintStream STDOUT_ORIGINAL = System.out;
    private static ByteArrayOutputStream bufferCaptura;

    private static void iniciarCaptura() {
        bufferCaptura = new ByteArrayOutputStream();
        System.setOut(new PrintStream(bufferCaptura));
    }

    private static String pararCaptura() {
        System.setOut(STDOUT_ORIGINAL);
        return bufferCaptura.toString();
    }

    // ──────────────────── Metodos de Assertion ──────────────────────────────

    private static void assertEquals(Object esperado, Object atual, String descricao) {
        totalTestes++;
        if (esperado == null && atual == null || esperado != null && esperado.equals(atual)) {
            testesPassaram++;
            STDOUT_ORIGINAL.printf("   [PASS] %s%n", descricao);
        } else {
            testesFalharam++;
            STDOUT_ORIGINAL.printf("   [FAIL] %s%n", descricao);
            STDOUT_ORIGINAL.printf("          Esperado: %s | Atual: %s%n", esperado, atual);
        }
    }

    private static void assertDoubleEquals(double esperado, double atual, String descricao) {
        totalTestes++;
        if (Math.abs(esperado - atual) < 0.001) {
            testesPassaram++;
            STDOUT_ORIGINAL.printf("   [PASS] %s%n", descricao);
        } else {
            testesFalharam++;
            STDOUT_ORIGINAL.printf("   [FAIL] %s%n", descricao);
            STDOUT_ORIGINAL.printf("          Esperado: %.2f | Atual: %.2f%n", esperado, atual);
        }
    }

    private static void assertTrue(boolean condicao, String descricao) {
        totalTestes++;
        if (condicao) {
            testesPassaram++;
            STDOUT_ORIGINAL.printf("   [PASS] %s%n", descricao);
        } else {
            testesFalharam++;
            STDOUT_ORIGINAL.printf("   [FAIL] %s%n", descricao);
        }
    }

    private static void assertFalse(boolean condicao, String descricao) {
        assertTrue(!condicao, descricao);
    }

    private static void assertNull(Object obj, String descricao) {
        totalTestes++;
        if (obj == null) {
            testesPassaram++;
            STDOUT_ORIGINAL.printf("   [PASS] %s%n", descricao);
        } else {
            testesFalharam++;
            STDOUT_ORIGINAL.printf("   [FAIL] %s%n", descricao);
            STDOUT_ORIGINAL.printf("          Esperado: null | Atual: %s%n", obj);
        }
    }

    private static void assertNotNull(Object obj, String descricao) {
        totalTestes++;
        if (obj != null) {
            testesPassaram++;
            STDOUT_ORIGINAL.printf("   [PASS] %s%n", descricao);
        } else {
            testesFalharam++;
            STDOUT_ORIGINAL.printf("   [FAIL] %s%n", descricao);
        }
    }

    private static void assertContains(String texto, String trecho, String descricao) {
        totalTestes++;
        String textoNorm = texto.replaceAll("[^\\x20-\\x7E\\r\\n]", "");
        String trechoNorm = trecho.replaceAll("[^\\x20-\\x7E\\r\\n]", "");
        if (textoNorm.contains(trechoNorm)) {
            testesPassaram++;
            STDOUT_ORIGINAL.printf("   [PASS] %s%n", descricao);
        } else {
            testesFalharam++;
            STDOUT_ORIGINAL.printf("   [FAIL] %s%n", descricao);
            STDOUT_ORIGINAL.printf("          Trecho nao encontrado: \"%s\"%n", trecho);
        }
    }

    // ──────────────────── Cabecalhos ────────────────────────────────────────

    private static void secao(String titulo) {
        STDOUT_ORIGINAL.println();
        STDOUT_ORIGINAL.println("─".repeat(60));
        STDOUT_ORIGINAL.printf("  %s%n", titulo);
        STDOUT_ORIGINAL.println("─".repeat(60));
    }

    // ══════════════════════════════════════════════════════════════════════
    //                        SUITES DE TESTE
    // ══════════════════════════════════════════════════════════════════════

    // ─────────────── 1. Testes do CamaraMemento (Memento) ───────────────

    private static void testarMemento() {
        secao("1. TESTES DO CamaraMemento (Memento)");

        // Criacao via Originator
        ConfiguracaoCamara camara = new ConfiguracaoCamara(
                -18.0, -25.0, -5.0, ModoOperacao.REFRIGERACAO);

        iniciarCaptura();
        CamaraMemento memento = camara.criarSnapshot();
        pararCaptura();

        // Getters preservam valores
        assertDoubleEquals(-18.0, memento.getTemperaturaAlvo(),
                "Memento preserva temperaturaAlvo");
        assertDoubleEquals(-25.0, memento.getLimiteMinimo(),
                "Memento preserva limiteMinimo");
        assertDoubleEquals(-5.0, memento.getLimiteMaximo(),
                "Memento preserva limiteMaximo");
        assertEquals(ModoOperacao.REFRIGERACAO, memento.getModoOperacao(),
                "Memento preserva modoOperacao");
        assertNotNull(memento.getDataCriacao(),
                "Memento registra dataCriacao");

        // toString contem informacoes relevantes
        String repr = memento.toString();
        assertContains(repr, "-18.0", "toString contem temperaturaAlvo");
        assertContains(repr, "-25.0", "toString contem limiteMinimo");
        assertContains(repr, "-5.0", "toString contem limiteMaximo");

        // Imutabilidade: alterar o originator NAO altera o memento
        iniciarCaptura();
        camara.configurar(-30.0, -40.0, -15.0, ModoOperacao.CONGELAMENTO_RAPIDO);
        pararCaptura();

        assertDoubleEquals(-18.0, memento.getTemperaturaAlvo(),
                "Memento imutavel apos alteracao do Originator");
        assertEquals(ModoOperacao.REFRIGERACAO, memento.getModoOperacao(),
                "Modo do Memento imutavel apos alteracao do Originator");
    }

    // ──────────── 2. Testes do ConfiguracaoCamara (Originator) ──────────

    private static void testarOriginator() {
        secao("2. TESTES DO ConfiguracaoCamara (Originator)");

        ConfiguracaoCamara camara = new ConfiguracaoCamara(
                -18.0, -25.0, -5.0, ModoOperacao.REFRIGERACAO);

        // Estado inicial correto
        assertDoubleEquals(-18.0, camara.getTemperaturaAlvo(),
                "Estado inicial: temperaturaAlvo");
        assertDoubleEquals(-25.0, camara.getLimiteMinimo(),
                "Estado inicial: limiteMinimo");
        assertDoubleEquals(-5.0, camara.getLimiteMaximo(),
                "Estado inicial: limiteMaximo");
        assertEquals(ModoOperacao.REFRIGERACAO, camara.getModoOperacao(),
                "Estado inicial: modoOperacao");

        // Configurar altera o estado
        iniciarCaptura();
        camara.configurar(-30.0, -40.0, -15.0, ModoOperacao.CONGELAMENTO_RAPIDO);
        String saida = pararCaptura();

        assertDoubleEquals(-30.0, camara.getTemperaturaAlvo(),
                "Apos configurar: temperaturaAlvo atualizada");
        assertEquals(ModoOperacao.CONGELAMENTO_RAPIDO, camara.getModoOperacao(),
                "Apos configurar: modoOperacao atualizado");
        assertContains(saida, "[CONFIG]", "configurar() emite log [CONFIG]");

        // Snapshot e restauracao
        iniciarCaptura();
        CamaraMemento snap = camara.criarSnapshot();
        pararCaptura();

        iniciarCaptura();
        camara.configurar(-5.0, -10.0, 0.0, ModoOperacao.ECONOMIA);
        pararCaptura();

        assertDoubleEquals(-5.0, camara.getTemperaturaAlvo(),
                "Estado alterado antes da restauracao");

        iniciarCaptura();
        camara.restaurar(snap);
        String saidaRestaura = pararCaptura();

        assertDoubleEquals(-30.0, camara.getTemperaturaAlvo(),
                "Apos restaurar: temperaturaAlvo revertida");
        assertEquals(ModoOperacao.CONGELAMENTO_RAPIDO, camara.getModoOperacao(),
                "Apos restaurar: modoOperacao revertido");
        assertContains(saidaRestaura, "[RESTAURADO]",
                "restaurar() emite log [RESTAURADO]");

        // Restaurar com null
        iniciarCaptura();
        camara.restaurar(null);
        String saidaNull = pararCaptura();

        assertContains(saidaNull, "[AVISO]",
                "restaurar(null) emite aviso sem erro");
        assertDoubleEquals(-30.0, camara.getTemperaturaAlvo(),
                "Estado inalterado apos restaurar(null)");
    }

    // ──────────── 3. Testes de Estabilidade ─────────────────────────────

    private static void testarEstabilidade() {
        secao("3. TESTES DE ESTABILIDADE TERMICA");

        // Configuracao valida
        ConfiguracaoCamara camara = new ConfiguracaoCamara(
                -18.0, -25.0, -5.0, ModoOperacao.REFRIGERACAO);

        iniciarCaptura();
        boolean resultado = camara.testarEstabilidade();
        String saida = pararCaptura();

        assertTrue(resultado, "Configuracao valida: teste aprovado");
        assertContains(saida, "APROVADO", "Saida contem APROVADO");

        // Limites invertidos
        iniciarCaptura();
        camara.configurar(-5.0, 10.0, -20.0, ModoOperacao.DEGELO);
        pararCaptura();

        iniciarCaptura();
        resultado = camara.testarEstabilidade();
        saida = pararCaptura();

        assertFalse(resultado, "Limites invertidos: teste reprovado");
        assertContains(saida, "REPROVADO", "Saida contem REPROVADO");
        assertContains(saida, "minimo", "Motivo menciona limite minimo");

        // Margem insuficiente
        iniciarCaptura();
        camara.configurar(-9.5, -10.0, 0.0, ModoOperacao.ECONOMIA);
        pararCaptura();

        iniciarCaptura();
        resultado = camara.testarEstabilidade();
        saida = pararCaptura();

        assertFalse(resultado, "Margem insuficiente: teste reprovado");
        assertContains(saida, "Margem", "Motivo menciona margem");

        // Alvo fora dos limites
        iniciarCaptura();
        camara.configurar(50.0, -25.0, -5.0, ModoOperacao.EMERGENCIA);
        pararCaptura();

        iniciarCaptura();
        resultado = camara.testarEstabilidade();
        saida = pararCaptura();

        assertFalse(resultado, "Alvo fora dos limites: teste reprovado");
        assertContains(saida, "fora dos limites", "Motivo menciona fora dos limites");
    }

    // ──────── 4. Testes do HistoricoConfiguracoes (Caretaker) ───────────

    private static void testarCaretaker() {
        secao("4. TESTES DO HistoricoConfiguracoes (Caretaker)");

        HistoricoConfiguracoes historico = new HistoricoConfiguracoes();
        ConfiguracaoCamara camara = new ConfiguracaoCamara(
                -18.0, -25.0, -5.0, ModoOperacao.REFRIGERACAO);

        // Estado inicial vazio
        assertFalse(historico.possuiHistorico(), "Historico inicia vazio");
        assertEquals(0, historico.tamanho(), "Tamanho inicial = 0");

        // Desfazer com pilha vazia
        iniciarCaptura();
        CamaraMemento resultado = historico.desfazer();
        String saida = pararCaptura();

        assertNull(resultado, "Desfazer com pilha vazia retorna null");
        assertContains(saida, "Nenhum snapshot",
                "Mensagem de pilha vazia exibida");

        // Salvar snapshots
        iniciarCaptura();
        CamaraMemento m1 = camara.criarSnapshot();
        historico.salvar(m1);
        pararCaptura();

        assertEquals(1, historico.tamanho(), "Tamanho apos 1 salvar = 1");
        assertTrue(historico.possuiHistorico(), "possuiHistorico() = true apos salvar");

        iniciarCaptura();
        camara.configurar(-30.0, -40.0, -15.0, ModoOperacao.CONGELAMENTO_RAPIDO);
        CamaraMemento m2 = camara.criarSnapshot();
        historico.salvar(m2);
        pararCaptura();

        assertEquals(2, historico.tamanho(), "Tamanho apos 2 salvars = 2");

        iniciarCaptura();
        camara.configurar(-10.0, -20.0, 0.0, ModoOperacao.ECONOMIA);
        CamaraMemento m3 = camara.criarSnapshot();
        historico.salvar(m3);
        pararCaptura();

        assertEquals(3, historico.tamanho(), "Tamanho apos 3 salvars = 3");

        // Desfazer (LIFO): ultimo a entrar, primeiro a sair
        iniciarCaptura();
        CamaraMemento desfeito = historico.desfazer();
        pararCaptura();

        assertDoubleEquals(-10.0, desfeito.getTemperaturaAlvo(),
                "Primeiro undo retorna snapshot da Economia (-10.0)");
        assertEquals(2, historico.tamanho(), "Tamanho apos 1 undo = 2");

        iniciarCaptura();
        desfeito = historico.desfazer();
        pararCaptura();

        assertDoubleEquals(-30.0, desfeito.getTemperaturaAlvo(),
                "Segundo undo retorna snapshot do Congelamento (-30.0)");
        assertEquals(1, historico.tamanho(), "Tamanho apos 2 undos = 1");

        iniciarCaptura();
        desfeito = historico.desfazer();
        pararCaptura();

        assertDoubleEquals(-18.0, desfeito.getTemperaturaAlvo(),
                "Terceiro undo retorna snapshot inicial (-18.0)");
        assertEquals(0, historico.tamanho(), "Tamanho apos 3 undos = 0");
        assertFalse(historico.possuiHistorico(),
                "possuiHistorico() = false apos esvaziar");

        // Limpar historico
        iniciarCaptura();
        historico.salvar(camara.criarSnapshot());
        historico.salvar(camara.criarSnapshot());
        historico.limparHistorico();
        saida = pararCaptura();

        assertEquals(0, historico.tamanho(), "Tamanho apos limpar = 0");
        assertContains(saida, "2 snapshot(s) descartado(s)",
                "Mensagem de limpeza indica quantidade");
    }

    // ──────── 5. Teste de Fluxo Completo (Integracao) ───────────────────

    private static void testarFluxoCompleto() {
        secao("5. TESTE DE FLUXO COMPLETO (Integracao)");

        ConfiguracaoCamara camara = new ConfiguracaoCamara(
                -18.0, -25.0, -5.0, ModoOperacao.REFRIGERACAO);
        HistoricoConfiguracoes historico = new HistoricoConfiguracoes();

        // Salvar estado inicial
        iniciarCaptura();
        historico.salvar(camara.criarSnapshot());
        pararCaptura();

        // Configuracao valida → salvar
        iniciarCaptura();
        camara.configurar(-30.0, -40.0, -15.0, ModoOperacao.CONGELAMENTO_RAPIDO);
        boolean estavel = camara.testarEstabilidade();
        pararCaptura();

        assertTrue(estavel, "Fluxo: Congelamento Rapido e estavel");

        iniciarCaptura();
        historico.salvar(camara.criarSnapshot());
        pararCaptura();

        // Configuracao INVALIDA → undo
        iniciarCaptura();
        camara.configurar(-5.0, 10.0, -20.0, ModoOperacao.DEGELO);
        estavel = camara.testarEstabilidade();
        pararCaptura();

        assertFalse(estavel, "Fluxo: Limites invertidos e instavel");

        // Undo automatico
        iniciarCaptura();
        CamaraMemento seguro = historico.desfazer();
        camara.restaurar(seguro);
        pararCaptura();

        assertDoubleEquals(-30.0, camara.getTemperaturaAlvo(),
                "Fluxo: Apos undo, volta ao Congelamento Rapido");
        assertEquals(ModoOperacao.CONGELAMENTO_RAPIDO, camara.getModoOperacao(),
                "Fluxo: Modo restaurado para Congelamento Rapido");
        assertEquals(1, historico.tamanho(),
                "Fluxo: Pilha restante com 1 snapshot (inicial)");

        // Segundo undo volta ao estado inicial
        iniciarCaptura();
        seguro = historico.desfazer();
        camara.restaurar(seguro);
        pararCaptura();

        assertDoubleEquals(-18.0, camara.getTemperaturaAlvo(),
                "Fluxo: Segundo undo volta ao estado inicial (-18.0)");
        assertEquals(ModoOperacao.REFRIGERACAO, camara.getModoOperacao(),
                "Fluxo: Modo restaurado para Refrigeracao");
        assertEquals(0, historico.tamanho(),
                "Fluxo: Pilha vazia apos todos os undos");
    }

    // ──────── 6. Testes do ModoOperacao (Enum) ──────────────────────────

    private static void testarEnum() {
        secao("6. TESTES DO ModoOperacao (Enum)");

        // Valida que cada enum possui descricao nao-nula e nao-vazia
        assertNotNull(ModoOperacao.REFRIGERACAO.getDescricao(),
                "REFRIGERACAO possui descricao");
        assertTrue(ModoOperacao.REFRIGERACAO.getDescricao().length() > 0,
                "REFRIGERACAO descricao nao vazia");
        assertNotNull(ModoOperacao.CONGELAMENTO_RAPIDO.getDescricao(),
                "CONGELAMENTO_RAPIDO possui descricao");
        assertTrue(ModoOperacao.CONGELAMENTO_RAPIDO.getDescricao().length() > 0,
                "CONGELAMENTO_RAPIDO descricao nao vazia");
        assertEquals("Economia de Energia",
                ModoOperacao.ECONOMIA.getDescricao(),
                "ECONOMIA descricao correta");
        assertEquals("Degelo Programado",
                ModoOperacao.DEGELO.getDescricao(),
                "DEGELO descricao correta");

        // toString retorna descricao
        assertEquals(ModoOperacao.EMERGENCIA.getDescricao(),
                ModoOperacao.EMERGENCIA.toString(),
                "toString() == getDescricao()");

        // Todos os valores do enum
        assertEquals(5, ModoOperacao.values().length,
                "Enum possui 5 constantes");
    }

    // ══════════════════════════════════════════════════════════════════════
    //                         EXECUCAO
    // ══════════════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        STDOUT_ORIGINAL.println();
        STDOUT_ORIGINAL.println("=".repeat(60));
        STDOUT_ORIGINAL.println("  SUITE DE TESTES - Padrao Memento (Camara Fria)");
        STDOUT_ORIGINAL.println("=".repeat(60));

        testarMemento();
        testarOriginator();
        testarEstabilidade();
        testarCaretaker();
        testarFluxoCompleto();
        testarEnum();

        // Resumo final
        STDOUT_ORIGINAL.println();
        STDOUT_ORIGINAL.println("=".repeat(60));
        STDOUT_ORIGINAL.printf("  RESULTADO: %d/%d testes passaram%n",
                testesPassaram, totalTestes);
        if (testesFalharam > 0) {
            STDOUT_ORIGINAL.printf("  FALHAS: %d teste(s) falharam!%n", testesFalharam);
        } else {
            STDOUT_ORIGINAL.println("  STATUS: TODOS OS TESTES PASSARAM!");
        }
        STDOUT_ORIGINAL.println("=".repeat(60));
        STDOUT_ORIGINAL.println();
    }
}
