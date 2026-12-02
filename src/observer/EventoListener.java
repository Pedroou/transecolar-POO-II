package observer;

/**
 * PADRÃO COMPORTAMENTAL: OBSERVER
 * Qualquer classe que queira ser avisada quando algo acontece no sistema
 * (cadastro, remoção...) implementa esta interface.
 * Por ter um único método, também é uma interface funcional (aceita lambda).
 */
@FunctionalInterface
public interface EventoListener {
    void notificar(String evento);
}
