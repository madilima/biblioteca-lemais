package br.com.lemais.domain;

/** Uma multa nasce PENDENTE na devolução com atraso e passa a PAGA quando é quitada. */
public enum StatusMulta {
    PENDENTE,
    PAGA
}
