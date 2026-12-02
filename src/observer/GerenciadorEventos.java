package observer;

import java.util.ArrayList;
import java.util.List;

/** "Sujeito" do Observer: guarda os ouvintes e avisa todos quando um evento ocorre. */
public class GerenciadorEventos {

    private final List<EventoListener> ouvintes = new ArrayList<>();

    public void inscrever(EventoListener ouvinte) {
        ouvintes.add(ouvinte);
    }

    public void publicar(String evento) {
        ouvintes.forEach(o -> o.notificar(evento));
    }
}
