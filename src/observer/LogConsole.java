package observer;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Observador concreto: imprime no console um log de tudo o que acontece. */
public class LogConsole implements EventoListener {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public void notificar(String evento) {
        System.out.println("[LOG " + LocalTime.now().format(FORMATO) + "] " + evento);
    }
}
