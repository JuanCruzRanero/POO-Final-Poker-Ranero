package ar.edu.unlu.nuevoPoker.controlador;

import ar.edu.unlu.nuevoPoker.modelo.*;
import ar.edu.unlu.nuevoPoker.vista.IVista;
import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import java.rmi.RemoteException;
import java.util.List;
import javax.swing.SwingUtilities;

public class Controlador implements IControladorRemoto {

    private IPartida modelo;
    private IVista vista;
    private String nombreJugador;

    public Controlador(IVista vista) {
        this.vista = vista;
    }
    
	public <T extends IObservableRemoto> Controlador(T modelo) {
		try {
			this.setModeloRemoto(modelo);
		} catch (RemoteException e) {
			
			e.printStackTrace();
		}
	}

    public void setNombreJugador(String nombre){
        this.nombreJugador = nombre;
    }
    public void conectarJugador(String nombre){
        try {
            modelo.conectarJugador(nombre);
        } catch(RemoteException e){
            e.printStackTrace();
        }
    }
    public boolean getPartidaIniciada() throws RemoteException{
        boolean iniciada = false;
        try {
            return modelo != null && modelo.getPartidaIniciada();
        } catch(RemoteException e){
            e.printStackTrace();
        }
        return iniciada;
    }

    public Jugador getJugador(String nombre) throws RemoteException{
        Jugador player = null;
        try {
            return modelo.getJugador(nombre);
        } catch(RemoteException e){
            e.printStackTrace();
        }
        return player;
    }

    public String getNombre() {
        return nombreJugador;
    }

    public void retirarse(String nombre) {
        try {
            getJugador(nombre).retirarse();
        } catch(RemoteException e){
            e.printStackTrace();
        }
    }


    @Override
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) throws RemoteException {
        this.modelo = (IPartida) modeloRemoto;
    }

    @Override
    public void actualizar(IObservableRemoto modeloObs, Object cambio) throws RemoteException {
        SwingUtilities.invokeLater(() -> {
            try {
                if (cambio instanceof Eventos) {
                    Eventos evento = (Eventos) cambio;
                    switch (evento) {
                        case PARTIDA_LISTA:
                            if (!modelo.getPartidaIniciada()) {
                                modelo.iniciar();
                            }
                            break;
                            
                        case PARTIDA_INICIADA:
                            vista.mostrarPanelPartida();
                            break;
                            
                        case REPARTOS:
                            actualizarCartasYEstado();
                            break;
                            
                        case TURNO_APUESTA:
                        	if(modelo.isRondaActiva()) {
                        		manejarTurnoApuesta();
                        	}
                            break;
                            
                        case TURNO_DESCARTE:
                            manejarTurnoDescarte();
                            break;
                        case RONDA_TERMINADA:
                            manejarFinRonda();
                            break;
                    }
                }
                else{
                	vista.mostrarMensaje("Error. Objeto de notificación no identificado.");
                }
            }
            catch (RemoteException e) {
            	vista.mostrarMensaje("Error de red");
            }
        });
    }

    private void actualizarCartasYEstado() throws RemoteException {
        List<Carta> cartas = modelo.getJugador(nombreJugador).getMano().getCartas();
        vista.mostrarCartas(cartas);
        String descripcionJuego = modelo.getJugador(nombreJugador).getMano().evaluarMano().getDescripcion();
        vista.actualizarDescripcionJuego(descripcionJuego);
//        vista.activarOpciones(false);
    }

    private void manejarTurnoApuesta() throws RemoteException {
        if (!modelo.isRondaActiva()) return;

        int apuestaActual = modelo.getApuestaActual();
        int fichas = modelo.getFichasJugador(nombreJugador);
        int apuestaJugador = modelo.getJugador(nombreJugador).getApuestaEnRonda();
        int diferencia = apuestaActual - apuestaJugador;

        boolean esMiTurno = modelo.getNombreJugadorActual().equals(nombreJugador);
        vista.activarOpciones(esMiTurno);

        if (esMiTurno) {
            if (modelo.esJugadorAllIn(nombreJugador)) {
                vista.mostrarMensaje("¡Estás ALL-IN! Sólo queda esperar...");
                return;
            }

            else if (fichas > 0 && fichas < diferencia) {
                int montoAllIn = modelo.jugadorAllIn(nombreJugador);
                modelo.registrarApuesta(modelo.getJugador(nombreJugador), montoAllIn);
                vista.mostrarMensaje("No podés igualar. Fuiste automáticamente ALL-IN con " + montoAllIn + " fichas.");
                return;
            }

            else {
            // Caso normal

            	boolean accionValida = false;

                while (!accionValida) {
           	        vista.mostrarMensaje("Jugador " + nombreJugador + ", es tu turno!");
           	        int opcion = vista.pedirOpcionDeApuesta(nombreJugador, apuestaActual, fichas);
           	        accionValida = procesarOpcionApuesta(opcion, apuestaActual, fichas);
           	    }
            }
        }
    }

    
    private boolean procesarOpcionApuesta(int opcion, int apuestaActual, int fichas) throws RemoteException {
    	
    	switch (opcion) {

        case 0: // Igualar
            int monto = modelo.apostarIgualando(nombreJugador);
            if (monto != -1) {
                vista.mostrarMensaje("Apostaste: " + monto);
                vista.mostrarMensaje("Tus nuevas fichas: " + modelo.getFichasJugador(nombreJugador));
                modelo.registrarApuesta(modelo.getJugador(nombreJugador), monto);
                return true;
            } else {
                vista.mostrarMensaje("No tenés fichas para igualar.");
                return false;
            }

        case 1: // Subir
            int fichasPlayer = modelo.getFichasJugador(nombreJugador);
            int montoSubida = vista.pedirMontoSubida(apuestaActual, fichasPlayer);
            
            if (montoSubida <= apuestaActual || montoSubida > fichasPlayer) {
                vista.mostrarMensaje("Monto inválido. Intentá de nuevo.");
                return false;
            }

            int montoSubido = modelo.apostarSubiendo(nombreJugador, montoSubida);
            modelo.registrarApuesta(modelo.getJugador(nombreJugador), montoSubido);
            modelo.setApuestaActual(montoSubida);
            vista.mostrarMensaje("Subiste la apuesta a: " + montoSubida);
            vista.mostrarMensaje("Tus nuevas fichas: " + modelo.getFichasJugador(nombreJugador));
            return true;

        case 2: // Retirarse
            modelo.retirarJugador(nombreJugador);
            vista.mostrarMensaje("Te retiraste de la ronda.");
            return true;

        default:
            vista.mostrarMensaje("Opción inválida.");
            return false;
    }


    }

    private void manejarTurnoDescarte() throws RemoteException {
        if (modelo.descartesFinalizados()) {
            return;
        }

        boolean esMiTurno = modelo.getNombreJugadorActual().equals(nombreJugador);
        vista.activarOpciones(esMiTurno);
        
        if (esMiTurno) {
            List<Carta> cartas = modelo.getJugador(nombreJugador).getMano().getCartas();
            List<Integer> descartes = vista.pedirDescartes(cartas);

            modelo.setDescartes(nombreJugador, descartes);
            modelo.gestionarDescarte();
            modelo.incrementarDescartes();
            
            vista.activarOpciones(false);
            modelo.verificarFinDescartes();
        }
    }

    private void manejarFinRonda() throws RemoteException {    	
        Jugador ganadorRonda = modelo.evaluarGanador();
        vista.mostrarMensaje("¡El ganador de la ronda es " + ganadorRonda.getNombre() + "!");
        vista.mostrarMensaje("Tus fichas: " + modelo.getFichasJugador(nombreJugador));
        
        if (modelo.isPartidaFinalizada()){
        	if(nombreJugador.equals(ganadorRonda.getNombre())) {
        		modelo.terminarPartida();	
        	}
            vista.mostrarGanador(ganadorRonda.getNombre());
        } else {
            modelo.prepararRonda();
        }
    }

    public Jugador[] getRanking() {
        try {
            return modelo.getRankingCincoMejores();
        } catch (RemoteException ex) {
            ex.printStackTrace();
        }
        return null;
    }
    
}

