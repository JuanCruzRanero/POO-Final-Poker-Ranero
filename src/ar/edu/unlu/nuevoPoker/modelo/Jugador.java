package ar.edu.unlu.nuevoPoker.modelo;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.ArrayList;

public class Jugador implements Serializable {
	
	private static final long serialVersionUID = -40986294227749394L;
	
	private String nombre;
    private int fichas;
    private boolean enRonda;
    private Mano mano;
    private int apuestaEnRonda;
    private List<Integer> indicesADescartar = new ArrayList<>();

    public Jugador(String nombre){
        this.nombre = nombre;
        this.enRonda = true;
        this.fichas = 5000;
        this.apuestaEnRonda = 0;
    }

    public void retirarse(){
        this.enRonda = false;
    }

    public int apostar(int monto) {
        if (!enRonda) return -1;
        if (monto <= 0 || monto > fichas) return -1;
        fichas -= monto;
        return monto;
    }

    public int apostarIgualando(int apuestaActualRonda) {
        int diferencia = apuestaActualRonda - this.apuestaEnRonda;
        if (diferencia <= 0) return 0;
        return apostar(diferencia);
    }
    
    public int apostarSubiendo(int monto) {
        return apostar(monto);
    }
    
    public int irAllIn() {
    	return apostar(fichas);
    }

    public void ganarFichas(int fichas){
        this.fichas += fichas;
    }
    
    public void perderFichas(int fichas) {
    	this.fichas -= fichas;
    }
    
    public void recibirMano(List<Carta> cartas) {
        this.mano = new Mano(cartas);
        this.enRonda = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Jugador)) return false;
        Jugador jugador = (Jugador) o;
        return nombre.equals(jugador.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre);
    }

    public void limpiarDescartes() {
        indicesADescartar.clear();
    }

    // GETTERS Y SETTERS
    public String getNombre() {return nombre;}
    public int getFichas() {return fichas;}
    public Mano getMano() {return mano;}
    public boolean getEnRonda(){return enRonda;}
    public void setApuestaEnRonda(int apuestaEnRonda) {this.apuestaEnRonda = apuestaEnRonda;}
    public List<Integer> getIndicesADescartar() {return indicesADescartar;}
    public void setIndicesADescartar(List<Integer> descartes) {this.indicesADescartar = descartes;}
    public int getApuestaEnRonda() {return apuestaEnRonda;}
    public boolean puedeCubrir(int apuestaActual) {return this.fichas >= apuestaActual;}
    public void setEnRonda(boolean enRonda) {this.enRonda = enRonda;}
    public boolean isAllIn() {return ((fichas == 0) && enRonda);}
}
