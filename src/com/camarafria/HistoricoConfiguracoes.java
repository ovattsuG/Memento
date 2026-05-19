package com.camarafria;

import java.util.Stack;

/**
 * Caretaker – Gerenciador de Histórico de Configurações da Câmara Fria.
 *
 * <p>Esta classe implementa o papel de <b>Caretaker</b> no padrão Memento.
 * Ela é responsável por armazenar e gerenciar uma pilha de snapshots
 * ({@link CamaraMemento}) sem acessar ou modificar seu conteúdo interno.</p>
 *
 * <h3>Funcionalidades:</h3>
 * <ul>
 *   <li><b>Salvar</b>: empilha um novo snapshot via {@link #salvar(CamaraMemento)}.</li>
 *   <li><b>Desfazer</b>: desempilha e retorna o último snapshot via {@link #desfazer()}.</li>
 *   <li><b>Consultar</b>: verifica se há snapshots disponíveis e quantos existem.</li>
 *   <li><b>Limpar</b>: descarta todo o histórico via {@link #limparHistorico()}.</li>
 * </ul>
 *
 * <p>A pilha ({@link java.util.Stack}) garante a semântica LIFO necessária
 * para operações de Undo em sequência.</p>
 *
 * @author Sistema Câmara Fria Inteligente
 * @version 1.0
 * @see CamaraMemento
 * @see ConfiguracaoCamara
 */
public class HistoricoConfiguracoes {

    // ─────────────────────── Pilha de Snapshots ─────────────────────────────

    /** Pilha LIFO de mementos para suporte a múltiplos undos. */
    private final Stack<CamaraMemento> historico = new Stack<>();

    // ────────────────────── Operações de Gerência ───────────────────────────

    /**
     * Salva um snapshot na pilha de histórico.
     *
     * <p>O memento é empilhado no topo, tornando-se o candidato
     * imediato para a próxima operação de {@link #desfazer()}.</p>
     *
     * @param memento o snapshot a ser armazenado
     * @throws IllegalArgumentException se o memento for {@code null}
     */
    public void salvar(CamaraMemento memento) {
        if (memento == null) {
            throw new IllegalArgumentException("Memento nao pode ser nulo.");
        }
        historico.push(memento);
        System.out.printf("   [HISTORICO] Snapshot salvo. Total de snapshots: %d%n",
                historico.size());
    }

    /**
     * Desfaz a última alteração, retornando o snapshot mais recente.
     *
     * <p>Remove e retorna o memento do topo da pilha. Se a pilha
     * estiver vazia, retorna {@code null} e emite um aviso no log.</p>
     *
     * @return o último {@link CamaraMemento} salvo, ou {@code null} se vazio
     */
    public CamaraMemento desfazer() {
        if (historico.isEmpty()) {
            System.out.println("   [HISTORICO] Nenhum snapshot disponivel para desfazer.");
            return null;
        }

        CamaraMemento memento = historico.pop();
        System.out.printf("   [HISTORICO] Undo executado. Snapshots restantes: %d%n",
                historico.size());
        return memento;
    }

    /**
     * Verifica se existem snapshots disponíveis para desfazer.
     *
     * @return {@code true} se a pilha contém ao menos um snapshot
     */
    public boolean possuiHistorico() {
        return !historico.isEmpty();
    }

    /**
     * Retorna a quantidade de snapshots armazenados.
     *
     * @return número de mementos na pilha
     */
    public int tamanho() {
        return historico.size();
    }

    /**
     * Limpa todo o histórico de snapshots.
     *
     * <p>Remove todos os mementos da pilha. Operação irreversível.</p>
     */
    public void limparHistorico() {
        int total = historico.size();
        historico.clear();
        System.out.printf("   [HISTORICO] Historico limpo. %d snapshot(s) descartado(s).%n",
                total);
    }

    /**
     * Exibe o conteúdo completo da pilha de histórico (para depuração).
     */
    public void exibirHistorico() {
        if (historico.isEmpty()) {
            System.out.println("   [HISTORICO] Pilha vazia – nenhum snapshot armazenado.");
            return;
        }

        System.out.printf("   [HISTORICO] Pilha de snapshots (%d registro(s)):%n",
                historico.size());
        for (int i = historico.size() - 1; i >= 0; i--) {
            System.out.printf("     %s %s%n",
                    (i == historico.size() - 1) ? " >> TOPO:" : "        ",
                    historico.get(i));
        }
    }
}
