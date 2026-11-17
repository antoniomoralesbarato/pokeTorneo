package es.dam.torneos.formato;

import es.dam.torneos.model.Combate;
import es.dam.torneos.model.FormatoTorneo;
import es.dam.torneos.model.Jugador;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Liguilla: todos contra todos, una vez. Los combates se reparten en rondas con el
 * "método del círculo": en cada ronda cada jugador juega como mucho un combate.
 * Con un número impar de jugadores, en cada ronda uno descansa.
 *
 * N jugadores => N·(N-1)/2 combates. Con 4 jugadores: 6 combates en 3 rondas.
 */
@Component
public class LiguillaStrategy implements FormatoStrategy {

    @Override
    public FormatoTorneo formato() {
        return FormatoTorneo.LIGUILLA;
    }

    @Override
    public List<Combate> generarCombates(List<Jugador> jugadores) {
        if (jugadores == null || jugadores.size() < 2) {
            throw new IllegalArgumentException("Una liguilla necesita al menos 2 jugadores");
        }

        List<Jugador> lista = new ArrayList<>(jugadores);
        if (lista.size() % 2 != 0) {
            lista.add(null); // null = descanso
        }

        int n = lista.size();
        int rondas = n - 1;
        List<Combate> combates = new ArrayList<>();

        for (int ronda = 1; ronda <= rondas; ronda++) {
            for (int i = 0; i < n / 2; i++) {
                Jugador a = lista.get(i);
                Jugador b = lista.get(n - 1 - i);
                if (a != null && b != null) {
                    combates.add(new Combate(ronda, a, b));
                }
            }
            // Se deja fijo el primero y el resto rota una posición
            lista.add(1, lista.remove(n - 1));
        }
        return combates;
    }
}
