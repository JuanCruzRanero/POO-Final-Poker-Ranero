package ar.edu.unlu.nuevoPoker.serializacion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import ar.edu.unlu.nuevoPoker.modelo.Jugador;

public class AdminJugadores {

    List<Jugador> jugadores = new ArrayList<>();
    
    public AdminJugadores(List<Jugador> jugadores) {
        this.jugadores = jugadores;
    }

    public void agregarjugadorRanking(Jugador[] rankCincoMejores, String nombre){
        Jugador jugador = getJugador(nombre);
        if (jugador == null)
            return;
        boolean agregado = false;
        int i = rankCincoMejores.length - 1;
        int tamanio = 0;
        int posicion = posicionLibre(rankCincoMejores);
        if (posicion != -1)
            rankCincoMejores[posicion] = jugador;
        else {
            while (i > tamanio && !agregado) {
                if (jugador.getFichas() > rankCincoMejores[i].getFichas()) {
                    rankCincoMejores[i] = jugador;
                    agregado = true;
                }
                i--;
            }
        }
        // ordena el array.
        Arrays.sort(rankCincoMejores, Comparator.nullsLast(Comparator.comparingInt(Jugador::getFichas).reversed()));
    }

    // Busca una posicion libre en el array.
    private int posicionLibre(Jugador[] jugadores) {
        for (int i = 0; i < jugadores.length; i++) {
            if (jugadores[i] == null)
                return i;
        }
        return -1;
    }
    
    public Jugador getJugador(String nombre){
        for(Jugador jugador : jugadores){
            if (jugador.getNombre().equals(nombre)){
                return jugador;
            }
        }
        return null;
    }
}
