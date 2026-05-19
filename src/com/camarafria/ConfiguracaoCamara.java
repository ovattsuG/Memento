package com.camarafria;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Originator – Configuração de Parâmetros Térmicos da Câmara Fria.
 *
 * <p>Esta classe é o <b>Originator</b> do padrão Memento. Ela contém o
 * estado mutável dos parâmetros térmicos da câmara fria e é capaz de:</p>
 * <ul>
 *   <li><b>Criar snapshots</b> do seu estado atual via {@link #criarSnapshot()}.</li>
 *   <li><b>Restaurar</b> um estado anterior via {@link #restaurar(CamaraMemento)}.</li>
 * </ul>
 *
 * <h3>Parâmetros Gerenciados:</h3>
 * <ul>
 *   <li>{@code temperaturaAlvo} – setpoint desejado (°C)</li>
 *   <li>{@code limiteMinimo} – limite inferior tolerável (°C)</li>
 *   <li>{@code limiteMaximo} – limite superior tolerável (°C)</li>
 *   <li>{@code modoOperacao} – modo atual de funcionamento</li>
 * </ul>
 *
 * @author Sistema Câmara Fria Inteligente
 * @version 1.0
 * @see CamaraMemento
 * @see HistoricoConfiguracoes
 */
public class ConfiguracaoCamara {

    // ───────────────────────── Estado Interno (mutável) ─────────────────────

    /** Temperatura-alvo (setpoint) em graus Celsius. */
    private double temperaturaAlvo;

    /** Limite mínimo tolerável de temperatura em graus Celsius. */
    private double limiteMinimo;

    /** Limite máximo tolerável de temperatura em graus Celsius. */
    private double limiteMaximo;

    /** Modo de operação atual da câmara fria. */
    private ModoOperacao modoOperacao;

    // ──────────────────────────── Formatação ────────────────────────────────

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // ──────────────────────────── Construtor ────────────────────────────────

    /**
     * Inicializa a configuração da câmara fria com valores padrão seguros.
     *
     * <p>Os valores iniciais representam uma configuração conservadora
     * de refrigeração contínua adequada para armazenamento geral.</p>
     *
     * @param temperaturaAlvo setpoint desejado em °C
     * @param limiteMinimo    limite inferior tolerável em °C
     * @param limiteMaximo    limite superior tolerável em °C
     * @param modoOperacao    modo de operação inicial
     */
    public ConfiguracaoCamara(double temperaturaAlvo, double limiteMinimo,
                              double limiteMaximo, ModoOperacao modoOperacao) {
        this.temperaturaAlvo = temperaturaAlvo;
        this.limiteMinimo    = limiteMinimo;
        this.limiteMaximo    = limiteMaximo;
        this.modoOperacao    = modoOperacao;
    }

    // ───────────────────── Métodos do Padrão Memento ────────────────────────

    /**
     * Cria um snapshot imutável do estado atual da configuração.
     *
     * <p>Este método encapsula todos os parâmetros atuais em um objeto
     * {@link CamaraMemento} que pode ser armazenado pelo
     * {@link HistoricoConfiguracoes} para restauração futura.</p>
     *
     * @return um {@link CamaraMemento} contendo o estado atual
     */
    public CamaraMemento criarSnapshot() {
        System.out.printf("   [SNAPSHOT] Estado salvo em %s%n",
                LocalDateTime.now().format(FORMATTER));
        return new CamaraMemento(temperaturaAlvo, limiteMinimo,
                                 limiteMaximo, modoOperacao);
    }

    /**
     * Restaura o estado da configuração a partir de um snapshot anterior.
     *
     * <p>Todos os parâmetros internos são substituídos pelos valores
     * armazenados no {@link CamaraMemento} fornecido. Caso o memento
     * seja {@code null}, a operação é ignorada com aviso no log.</p>
     *
     * @param memento o snapshot a ser restaurado
     */
    public void restaurar(CamaraMemento memento) {
        if (memento == null) {
            System.out.println("   [AVISO] Memento nulo – restauracao ignorada.");
            return;
        }

        this.temperaturaAlvo = memento.getTemperaturaAlvo();
        this.limiteMinimo    = memento.getLimiteMinimo();
        this.limiteMaximo    = memento.getLimiteMaximo();
        this.modoOperacao    = memento.getModoOperacao();

        System.out.printf("   [RESTAURADO] Configuracao restaurada para snapshot de %s%n",
                memento.getDataCriacao().format(FORMATTER));
    }

    // ────────────────────── Métodos de Configuração ─────────────────────────

    /**
     * Aplica uma nova configuração de parâmetros térmicos.
     *
     * <p>Modifica todos os parâmetros simultaneamente. Para uso em conjunto
     * com {@link #criarSnapshot()} antes da alteração e
     * {@link #restaurar(CamaraMemento)} caso o teste de estabilidade falhe.</p>
     *
     * @param temperaturaAlvo nova temperatura-alvo em °C
     * @param limiteMinimo    novo limite inferior em °C
     * @param limiteMaximo    novo limite superior em °C
     * @param modoOperacao    novo modo de operação
     */
    public void configurar(double temperaturaAlvo, double limiteMinimo,
                           double limiteMaximo, ModoOperacao modoOperacao) {
        this.temperaturaAlvo = temperaturaAlvo;
        this.limiteMinimo    = limiteMinimo;
        this.limiteMaximo    = limiteMaximo;
        this.modoOperacao    = modoOperacao;

        System.out.printf("   [CONFIG] Nova configuracao aplicada: Alvo=%.1f C | " +
                          "Limites=[%.1f, %.1f] C | Modo=%s%n",
                temperaturaAlvo, limiteMinimo, limiteMaximo,
                modoOperacao.getDescricao());
    }

    // ────────────────────── Teste de Estabilidade ───────────────────────────

    /**
     * Simula um teste de estabilidade térmica da configuração atual.
     *
     * <p>Verifica se os parâmetros configurados formam um conjunto
     * coerente e seguro para operação:</p>
     * <ul>
     *   <li>Temperatura-alvo deve estar dentro dos limites definidos.</li>
     *   <li>Limite mínimo deve ser inferior ao limite máximo.</li>
     *   <li>Margem mínima de 2°C entre os limites e o setpoint.</li>
     * </ul>
     *
     * @return {@code true} se a configuração é estável e segura
     */
    public boolean testarEstabilidade() {
        System.out.println("   [TESTE] Executando teste de estabilidade termica...");

        boolean limiteCoerente = limiteMinimo < limiteMaximo;
        boolean alvoNoRange    = temperaturaAlvo >= limiteMinimo
                              && temperaturaAlvo <= limiteMaximo;
        boolean margemSegura   = (temperaturaAlvo - limiteMinimo) >= 2.0
                              && (limiteMaximo - temperaturaAlvo) >= 2.0;

        boolean estavel = limiteCoerente && alvoNoRange && margemSegura;

        if (estavel) {
            System.out.println("   [TESTE] >> APROVADO - Configuracao estavel e segura.");
        } else {
            System.out.println("   [TESTE] >> REPROVADO - Configuracao instavel!");
            if (!limiteCoerente) {
                System.out.println("           Motivo: Limite minimo >= limite maximo.");
            }
            if (!alvoNoRange) {
                System.out.println("           Motivo: Temperatura-alvo fora dos limites.");
            }
            if (!margemSegura) {
                System.out.println("           Motivo: Margem de seguranca insuficiente (<2 C).");
            }
        }

        return estavel;
    }

    // ──────────────────────── Getters ───────────────────────────────────────

    public double getTemperaturaAlvo() {
        return temperaturaAlvo;
    }

    public double getLimiteMinimo() {
        return limiteMinimo;
    }

    public double getLimiteMaximo() {
        return limiteMaximo;
    }

    public ModoOperacao getModoOperacao() {
        return modoOperacao;
    }

    // ───────────────────────── Representação Textual ─────────────────────────

    /**
     * Retorna uma representação legível da configuração atual.
     *
     * @return string formatada com todos os parâmetros atuais
     */
    @Override
    public String toString() {
        return String.format(
                "ConfiguracaoCamara { Alvo=%.1f C | Limites=[%.1f, %.1f] C | Modo=%s }",
                temperaturaAlvo, limiteMinimo, limiteMaximo,
                modoOperacao.getDescricao()
        );
    }
}
