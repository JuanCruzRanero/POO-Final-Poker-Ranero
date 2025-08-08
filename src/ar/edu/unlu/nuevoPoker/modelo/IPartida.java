package ar.edu.unlu.nuevoPoker.modelo;

import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import java.rmi.RemoteException;
import java.util.List;

public interface IPartida extends IObservableRemoto {
    int jugadoresActivos() throws RemoteException;
    boolean isPartidaFinalizada() throws RemoteException;
    void prepararRonda() throws RemoteException;
    void conectarJugador(String nombre) throws RemoteException;
    void repartir() throws RemoteException;
    void iniciar() throws RemoteException;
    Jugador getJugador(String nombre) throws RemoteException;
    Jugador evaluarGanador() throws RemoteException;
    void retirarJugador(String jugador) throws RemoteException;
    void registrarApuesta(Jugador jugador, int monto) throws RemoteException;
    void finalizarRondaApuestas() throws RemoteException;
    boolean descartesFinalizados() throws RemoteException;
    void setDescartes(String nombreJugador, List<Integer> descartes) throws RemoteException;
    void avanzarTurnoDescartes() throws RemoteException;
    void gestionarDescarte() throws RemoteException;
    void verificarFinDescartes() throws RemoteException;
    void iniciarRondaDescartes() throws RemoteException;
    void setGanador(Jugador ganador) throws RemoteException;
    void sumarPozo(int fichas) throws RemoteException;
    void restarPozo(int fichas) throws RemoteException;
    boolean getPartidaIniciada() throws RemoteException;
    int getApuestaActual() throws RemoteException;
    String getNombreJugadorActual() throws RemoteException;
    void setApuestaActual(int apuestaActual) throws RemoteException;
    boolean isRondaActiva() throws RemoteException;
    void incrementarDescartes() throws RemoteException;
    boolean todosIgualaronApuestaActual() throws RemoteException;
    void verificarEstadoRonda() throws RemoteException;
    void avanzarTurno() throws RemoteException;
    int getFichasJugador(String nombre) throws RemoteException;
    int getApuestaJugador(String nombre) throws RemoteException;
    int apostarIgualando(String nombre) throws RemoteException;
    int apostarSubiendo(String nombreJugador, int monto) throws RemoteException;
    void terminarPartida() throws RemoteException;
    Jugador[] getRankingCincoMejores() throws RemoteException;
    boolean esJugadorAllIn(String nombre) throws RemoteException;
    int jugadorAllIn(String nombreJugador) throws RemoteException;
    int jugadoresEnRonda() throws RemoteException;
}
