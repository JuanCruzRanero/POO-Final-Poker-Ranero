package ar.edu.unlu.nuevoPoker.modelo;

import ar.edu.unlu.nuevoPoker.serializacion.AdminJugadores;
import ar.edu.unlu.nuevoPoker.serializacion.Serializador;
import ar.edu.unlu.rmimvc.observer.ObservableRemoto;
import java.rmi.RemoteException;
import java.util.*;
import java.util.stream.Collectors;

public class Partida extends ObservableRemoto implements IPartida {
    private List<Jugador> jugadores;
    private Mazo mazo;
    private Jugador ganador;
    private boolean partidaIniciada;
    private int pozo;
    private int apuestaActual;
    private int[] apuestas;
    private String nombreJugadorActual = " ";
    private final int jugadoresEsperados = 3;
    private boolean partidaLista = false;
    private boolean rondaActiva;
    private int cantidadDescartesRealizados = 0;
    private AdminJugadores adminJugadores;
    private static Serializador serializadorRanking = new Serializador("ranking.dat");
    private final Jugador[] rankCincoMejores = new Jugador[5];
    
    public Partida() throws RemoteException{
    	this.apuestaActual = 100;
        this.jugadores = new ArrayList<>();
        this.adminJugadores = new AdminJugadores(jugadores);
        this.mazo = new Mazo();
        this.ganador = null;
    }

    
    //SECCION GENERAL
    public void prepararRonda() throws RemoteException{
        List<Jugador> validos = new ArrayList<>();
    	for (Jugador jugador : jugadores){
            if (jugador.getFichas()>0){
                jugador.setEnRonda(true);
                validos.add(jugador);
            }
        }
    	this.jugadores = validos;
        Optional<Jugador> primero = jugadores.stream()
                .filter(Jugador::getEnRonda)
                .findFirst();
        nombreJugadorActual = primero.get().getNombre();
        apuestaActual = 200;
        iniciar();
    }
    
    public void conectarJugador(String nombre) throws RemoteException{
        boolean yaExiste = jugadores.stream()
                .anyMatch(j -> j.getNombre().equalsIgnoreCase(nombre));

        if (!yaExiste) {
            Jugador nuevoJugador = new Jugador(nombre);
            jugadores.add(nuevoJugador);
            if (nombreJugadorActual.equals(" ")){
                nombreJugadorActual = nombre;
            }

            if (jugadores.size() == jugadoresEsperados && !partidaLista) {
                partidaLista = true;
                this.notificarObservadores(Eventos.PARTIDA_LISTA);
            }
        }
    }
    
    public void repartir() throws RemoteException{
        for (Jugador jugador : jugadores){
            List<Carta> cartas = new ArrayList<>();
            for(int i=0; i<5; i++){
                cartas.add(mazo.tomarCarta());
            }
            jugador.recibirMano(cartas);
        }
        this.notificarObservadores(Eventos.REPARTOS);
    }
    
    public void iniciar() throws RemoteException{
        partidaIniciada = true;
        rondaActiva = true;
        mazo.resetear();
        mazo.mezclar();
        apuestas = new int[jugadores.size()];
        this.notificarObservadores(Eventos.PARTIDA_INICIADA);
        repartir();
        nombreJugadorActual = jugadores.get(0).getNombre();
        this.notificarObservadores(Eventos.TURNO_APUESTA);
    }
    

    //SECCION DESCARTES
    public boolean descartesFinalizados() throws RemoteException{
        int total = (int) jugadores.stream()
                .filter(j -> j.getEnRonda() && j.getFichas() > 0)
                .count();
        return cantidadDescartesRealizados >= total;
    }

    public void setDescartes(String nombreJugador, List<Integer> descartes) throws RemoteException{
        getJugador(nombreJugador).setIndicesADescartar(descartes);
    }

    public void avanzarTurnoDescartes() throws RemoteException{
        gestionarDescarte();

        int indiceActual = jugadores.indexOf(getJugador(nombreJugadorActual));
        if (indiceActual == -1) return;

        int siguienteIndice = (indiceActual + 1) % jugadores.size();
        while (siguienteIndice != indiceActual &&
                (!jugadores.get(siguienteIndice).getEnRonda() ||
                        jugadores.get(siguienteIndice).getFichas() <= 0)) {
            siguienteIndice = (siguienteIndice + 1) % jugadores.size();
        }

        if (siguienteIndice == indiceActual) {
            System.out.println("algo");
        } else {
            nombreJugadorActual = jugadores.get(siguienteIndice).getNombre();
            this.notificarObservadores(Eventos.TURNO_DESCARTE);
        }
    }

    public void gestionarDescarte() throws RemoteException{
        Jugador jugadorActual = getJugador(nombreJugadorActual);
        if (jugadorActual == null || !jugadorActual.getEnRonda()) return;

        List<Integer> descartes = jugadorActual.getIndicesADescartar();
        for (int index : descartes) {
            jugadorActual.getMano().cambiarCarta(index, mazo.tomarCarta());
        }
        jugadorActual.limpiarDescartes();

        this.notificarObservadores(Eventos.REPARTOS);
    }
    
    public void verificarFinDescartes() throws RemoteException{
        int totalJugadoresValidos = (int) jugadores.stream()
                .filter(j -> j.getEnRonda() && j.getFichas() > 0)
                .count();

        if (cantidadDescartesRealizados >= totalJugadoresValidos) {
            rondaActiva = true;
            Optional<Jugador> primero = jugadores.stream()
                    .filter(Jugador::getEnRonda)
                    .findFirst();
            nombreJugadorActual = primero.get().getNombre();
            this.apuestaActual = 200;
            this.notificarObservadores(Eventos.TURNO_APUESTA);
        } else {
            avanzarTurnoDescartes();
        }
    }

    public void iniciarRondaDescartes() throws RemoteException {
        cantidadDescartesRealizados = 0;
    }
    
    
    // SECCION APUESTAS
    public void registrarApuesta(Jugador jugador, int monto) throws RemoteException{
        if (monto <= 0) return;
        getJugador(jugador.getNombre()).setApuestaEnRonda(getJugador(jugador.getNombre()).getApuestaEnRonda() + monto);
        
        int index = -1;
        for (int i = 0; i < jugadores.size(); i++) {
            if (jugadores.get(i).equals(jugador)) {
                index = i;
                break;
            }
        }
        if (index != -1) {
            apuestas[index] += monto;
            sumarPozo(monto);
            if (apuestas[index] > apuestaActual) {
                apuestaActual = apuestas[index];
            }
        }
  
        verificarEstadoRonda();
        if (rondaActiva) {
            avanzarTurno();
        }
    }
    
    public void finalizarRondaApuestas() throws RemoteException{
        jugadores.forEach(j -> j.setApuestaEnRonda(0));
        Arrays.fill(apuestas, 0);
        rondaActiva = false;
        Optional<Jugador> primero = jugadores.stream()
                .filter(Jugador::getEnRonda)
                .findFirst();
        
        if (primero.isPresent() && !descartesFinalizados()) {
            nombreJugadorActual = primero.get().getNombre();
            iniciarRondaDescartes();
            
            if(this.jugadoresEnRonda()<2) {
                this.notificarObservadores(Eventos.RONDA_TERMINADA);
                return;
            }
            
            else {
            	this.notificarObservadores(Eventos.TURNO_DESCARTE);            	
            }
        }
        
        else if (descartesFinalizados() && !rondaActiva) {
        	Jugador ganador = evaluarGanador();
        	if(isPartidaFinalizada()) {
        		this.ganador = ganador; 
        	}
            this.notificarObservadores(Eventos.RONDA_TERMINADA);
        }
    }
    
    public boolean todosIgualaronApuestaActual() throws RemoteException{
        
        List<Jugador> igualaronONoPueden = jugadores.stream()
                .filter(j -> j.getEnRonda() &&
                        (j.getFichas() == 0 || j.getApuestaEnRonda() == apuestaActual))
                .collect(Collectors.toList());

        return igualaronONoPueden.size() == jugadores.stream()
                .filter(Jugador::getEnRonda)
                .count();
    }

    public void verificarEstadoRonda() throws RemoteException{
        List<Jugador> enRonda = jugadores.stream()
                .filter(Jugador::getEnRonda)
                .collect(Collectors.toList());

        if (enRonda.size() <= 1) {
            finalizarRondaApuestas();
            return;
        }

        boolean igualaron = todosIgualaronApuestaActual();

        if (igualaron) {
            finalizarRondaApuestas();
        }
    }

    public void avanzarTurno() throws RemoteException{
        verificarEstadoRonda();
        if (!rondaActiva) return;

        int indiceActual = jugadores.indexOf(getJugador(nombreJugadorActual));
        if (indiceActual == -1) return;

        int siguienteIndice = (indiceActual + 1) % jugadores.size();
        int intentos = 0;

        while (intentos < jugadores.size()) {
            Jugador posible = jugadores.get(siguienteIndice);

            if (posible.getEnRonda() &&
                    (posible.getFichas() > 0 && posible.getApuestaEnRonda() < apuestaActual)) {
                break;
            }

            siguienteIndice = (siguienteIndice + 1) % jugadores.size();
            intentos++;
        }

        if (intentos >= jugadores.size()) {
            finalizarRondaApuestas();
        } else {
            nombreJugadorActual = jugadores.get(siguienteIndice).getNombre();
            this.notificarObservadores(Eventos.TURNO_APUESTA);
        }
    }

    public int apostarIgualando(String nombreJugador) throws RemoteException{
        Jugador jugador = getJugador(nombreJugador);
        return jugador.apostarIgualando(apuestaActual);
    }

    public int apostarSubiendo(String nombreJugador, int monto) throws RemoteException{
        Jugador jugador = getJugador(nombreJugador);
        return jugador.apostarSubiendo(monto);
    }
    

    //SECCION AUXILIARES
    public Jugador evaluarGanador() throws RemoteException{
        Jugador mejor = null;
        Jugada mejorJugada = null;

        if(jugadoresEnRonda() < 2) {
            for (Jugador jugador : jugadores) {
            	if(jugador.getEnRonda()) {
            		mejor = jugador;
            	}
            }
        }
        else {
            for (Jugador jugador : jugadores) {
                if(jugador.getEnRonda()) {
	            	Jugada jugada = jugador.getMano().evaluarMano();
	
	                if (mejorJugada == null || jugada.compareTo(mejorJugada) > 0) {
	                    mejor = jugador;
	                    mejorJugada = jugada;
	                }
                }
            }
        }
        
        if(mejor != null){
            mejor.ganarFichas(this.pozo);
        }
        restarPozo(this.pozo);
        return mejor;
    }
    
    public void retirarJugador(String jugador) throws RemoteException{
    	if(getJugador(jugador).getApuestaEnRonda() == 0) {
    		getJugador(jugador).perderFichas(100);
    	}
    	getJugador(jugador).retirarse();
    	avanzarTurno();
        verificarEstadoRonda();
    }
    
    public int jugadoresActivos() throws RemoteException {
        int jugadoresActivos = 0;
        for (Jugador jugador : jugadores){
            if(jugador.getFichas() > 0){
                jugadoresActivos++;
            }
        }
        return jugadoresActivos;
    }
    
    public int jugadoresEnRonda() throws RemoteException {
        int jugadoresActivos = 0;
        for (Jugador jugador : jugadores){
            if(getJugador(jugador.getNombre()).getEnRonda()){
                jugadoresActivos++;
            }
        }
        return jugadoresActivos;
    }
    
    public void terminarPartida() throws RemoteException{
    	getRankingCincoMejores();
    	adminJugadores.agregarjugadorRanking(rankCincoMejores, ganador.getNombre());
    	serializadorRanking.writeOneObject(rankCincoMejores);
    }
    
    
    public int jugadorAllIn(String nombreJugador) throws RemoteException {
        Jugador jugador = getJugador(nombreJugador);
        retirarJugador(nombreJugador);
        return jugador.irAllIn();
    }

    
    //GETTERS y SETTERS
    public void setGanador(Jugador ganador) throws RemoteException {this.ganador = ganador;}
    public void sumarPozo(int fichas) throws RemoteException{this.pozo += fichas;}
    public void restarPozo(int fichas) throws RemoteException{this.pozo -= fichas;}
    public boolean getPartidaIniciada() throws RemoteException{return this.partidaIniciada;}
    public int getApuestaActual() throws RemoteException {return apuestaActual;}
    public String getNombreJugadorActual() throws RemoteException{return nombreJugadorActual;}
    public void setApuestaActual(int apuestaActual) throws RemoteException {this.apuestaActual = apuestaActual;}
    public boolean isRondaActiva() throws RemoteException {return rondaActiva;}
    public void incrementarDescartes() throws RemoteException {this.cantidadDescartesRealizados++;}
    public boolean isPartidaFinalizada() throws RemoteException{return jugadoresActivos() <= 1;}
    public boolean esJugadorAllIn(String nombre) throws RemoteException{return getJugador(nombre).isAllIn();}

    
    public Jugador getJugador(String nombre) throws RemoteException{
        for(Jugador jugador : jugadores){
            if (jugador.getNombre().equals(nombre)){return jugador;}
        }
        return null;
    }
    
    public int getFichasJugador(String nombre) throws RemoteException {
        Jugador j = getJugador(nombre);
        return j != null ? j.getFichas() : 0;
    }
    
    public int getApuestaJugador(String nombre) throws RemoteException{
        Jugador j = getJugador(nombre);
        return j != null ? j.getApuestaEnRonda() : 0;
    }
    
    public Jugador[] getRankingCincoMejores() throws RemoteException {
        Arrays.fill(rankCincoMejores, null);
        Object primero = null;
        try {
            primero = serializadorRanking.readFirstObject();
        } catch (Exception e) {
            // El archivo no existe o aún no se puede leer. Ranking vacío.
        }

        if (primero instanceof Jugador[]) {
            Jugador[] arr = (Jugador[]) primero;
            System.arraycopy(arr, 0, rankCincoMejores, 0,
                    Math.min(arr.length, rankCincoMejores.length));
            return rankCincoMejores;
        }

        if (primero == null) {
            return rankCincoMejores;
        }

        Object[] todos = serializadorRanking.readObjects();
        if (todos != null) {
            int i = 0;
            for (Object o : todos) {
                if (o instanceof Jugador && i < rankCincoMejores.length) {
                    rankCincoMejores[i++] = (Jugador) o;
                }
                else if (o instanceof Jugador[]) {
                    for (Jugador j : (Jugador[]) o) {
                        if (i < rankCincoMejores.length) rankCincoMejores[i++] = j;
                    }
                }
            }
        }

        return rankCincoMejores;
    }

    
}
