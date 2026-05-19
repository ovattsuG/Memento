package com.camarafria;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Memento – Snapshot imutável do estado da configuração da Câmara Fria.
 *
 * <p>Esta classe implementa o papel de <b>Memento</b> no padrão de projeto
 * homônimo. Ela armazena de forma segura e imutável todos os parâmetros
 * térmicos da câmara em um determinado instante, permitindo restauração
 * posterior sem violar o encapsulamento do {@link ConfiguracaoCamara}.</p>
 *
 * <h3>Garantias de Imutabilidade:</h3>
 * <ul>
 *   <li>Todos os campos são {@code private final}.</li>
 *   <li>Nenhum setter é exposto.</li>
 *   <li>O construtor possui visibilidade de pacote ({@code package-private}),
 *       impedindo que classes externas ao pacote criem instâncias.</li>
 * </ul>
 *
 * @author Sistema Câmara Fria Inteligente
 * @version 1.0
 * @see ConfiguracaoCamara
 * @see HistoricoConfiguracoes
 */
public final class CamaraMemento {

    // ───────────────────────────── Estado Salvo ─────────────────────────────

    /** Temperatura-alvo (setpoint) em graus Celsius no momento do snapshot. */
    private final double temperaturaAlvo;

    /** Limite mínimo tolerável de temperatura em graus Celsius. */
    private final double limiteMinimo;

    /** Limite máximo tolerável de temperatura em graus Celsius. */
    private final double limiteMaximo;

    /** Modo de operação vigente no momento do snapshot. */
    private final ModoOperacao modoOperacao;

    /** Timestamp de criação do snapshot para rastreabilidade. */
    private final LocalDateTime dataCriacao;

    // ──────────────────────────── Formatação ────────────────────────────────

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // ──────────────────────────── Construtor ────────────────────────────────

    /**
     * Cria um snapshot imutável da configuração atual.
     *
     * <p><b>Visibilidade de pacote</b>: apenas classes dentro de
     * {@code com.camarafria} podem instanciar mementos, garantindo
     * que o estado interno não seja manipulado por código externo.</p>
     *
     * @param temperaturaAlvo setpoint atual em °C
     * @param limiteMinimo    limite inferior tolerável em °C
     * @param limiteMaximo    limite superior tolerável em °C
     * @param modoOperacao    modo de operação vigente
     */
    CamaraMemento(double temperaturaAlvo, double limiteMinimo,
                  double limiteMaximo, ModoOperacao modoOperacao) {
        this.temperaturaAlvo = temperaturaAlvo;
        this.limiteMinimo    = limiteMinimo;
        this.limiteMaximo    = limiteMaximo;
        this.modoOperacao    = modoOperacao;
        this.dataCriacao     = LocalDateTime.now();
    }

    // ─────────────────────── Getters (somente leitura) ──────────────────────

    /**
     * @return temperatura-alvo salva neste snapshot (°C)
     */
    public double getTemperaturaAlvo() {
        return temperaturaAlvo;
    }

    /**
     * @return limite mínimo salvo neste snapshot (°C)
     */
    public double getLimiteMinimo() {
        return limiteMinimo;
    }

    /**
     * @return limite máximo salvo neste snapshot (°C)
     */
    public double getLimiteMaximo() {
        return limiteMaximo;
    }

    /**
     * @return modo de operação salvo neste snapshot
     */
    public ModoOperacao getModoOperacao() {
        return modoOperacao;
    }

    /**
     * @return data e hora em que o snapshot foi criado
     */
    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    // ───────────────────────── Representação Textual ─────────────────────────

    /**
     * Retorna uma representação legível do snapshot para logs e depuração.
     *
     * @return string formatada com todos os parâmetros salvos
     */
    @Override
    public String toString() {
        return String.format(
                "[Snapshot %s] Alvo=%.1f C | Limites=[%.1f, %.1f] C | Modo=%s",
                dataCriacao.format(FORMATTER),
                temperaturaAlvo,
                limiteMinimo,
                limiteMaximo,
                modoOperacao.getDescricao()
        );
    }
}
