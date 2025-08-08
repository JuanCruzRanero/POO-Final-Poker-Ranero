package ar.edu.unlu.nuevoPoker.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Mazo {
    private List<Carta> cartas;

    public Mazo(){resetear();}
    public void mezclar(){Collections.shuffle(cartas);}
    public Carta tomarCarta(){return cartas.remove(0);}

    public void resetear(){
        this.cartas = new ArrayList<>();
        for (PaloCarta palo : PaloCarta.values()){
            for (ValorCarta valor : ValorCarta.values()){
                cartas.add(new Carta(valor, palo));
            }
        }
    }
}
