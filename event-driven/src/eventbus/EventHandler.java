package eventbus;

import events.DomainEvent;

/**
 * INTERFAZ DE HANDLER (Consumidor de eventos).
 *
 * Todo handler debe:
 *   1. Declarar qué tipo de evento puede manejar (getEventType).
 *   2. Implementar la lógica de reacción (handle).
 *
 * @param <T> El tipo concreto de DomainEvent que este handler procesa.
 */
public interface EventHandler<T extends DomainEvent> {

    /**
     * Retorna el tipo de evento al que este handler está suscrito.
     * El EventBus usa esto para saber a quién entregar cada evento.
     */
    Class<T> getEventType();

    /**
     * Lógica de reacción al evento.
     * Cada handler reacciona de forma independiente y sin conocer a los demás.
     */
    void handle(T event);
}
