package ar.edu.unlu.nuevoPoker.vista;

import ar.edu.unlu.nuevoPoker.controlador.Controlador;
import ar.edu.unlu.nuevoPoker.modelo.Carta;

import java.util.List;

public interface IVista {
    void actualizarDescripcionJuego(String texto);
    void iniciarVista();
    void mostrarPanelPartida();
    void iniciarPartida();
    void mostrarCartas(List<Carta> cartas);
    void retirarse();
    void mostrarMensaje(String mensaje);
    int pedirOpcionDeApuesta(String nombre, int apuestaActual, int fichas);
    int pedirMontoSubida(int apuestaActual, int fichas);
    List<Integer> pedirDescartes(List<Carta> cartas);
    void activarOpciones(boolean activar);
    void mostrarRanking();
    void setControlador(Controlador controlador);
    void mostrarGanador(String nombre);
}
