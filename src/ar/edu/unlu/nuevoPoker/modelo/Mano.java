package ar.edu.unlu.nuevoPoker.modelo;

import java.io.Serializable;
import java.util.List;

public class Mano implements Serializable{

	private static final long serialVersionUID = -4876555450655856480L;
	private List<Carta> cartas;

    public Mano(List<Carta> cartas){
        this.cartas = cartas;
    }

    public void mostrar() {
        for (int i = 0; i < cartas.size(); i++) {
            Carta carta = cartas.get(i);
            System.out.println(i+1 + ": " + carta);
        }
    }
    public void cambiarCarta(int indice, Carta nueva){
        cartas.set(indice, nueva);
    }
    public Jugada evaluarMano(){
        return new Jugada(cartas);
    }
    public List<Carta> getCartas() {return cartas;}
}
