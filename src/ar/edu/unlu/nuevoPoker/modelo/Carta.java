package ar.edu.unlu.nuevoPoker.modelo;

import java.io.Serializable;

public class Carta implements Serializable{

	private static final long serialVersionUID = -1611393501221934977L;
	private PaloCarta palo;
    private ValorCarta valor;

    public Carta(ValorCarta valorCarta, PaloCarta paloCarta){
        this.palo = paloCarta;
        this.valor = valorCarta;
    }

    @Override
    public String toString() {
        return valor + " de " + palo;
    }

    // GETTERS
    public PaloCarta getPalo() {return palo;}
    public ValorCarta getValor() {return valor;}
}
