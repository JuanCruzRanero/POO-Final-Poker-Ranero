package ar.edu.unlu.nuevoPoker.vista;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import ar.edu.unlu.nuevoPoker.controlador.Controlador;
import ar.edu.unlu.nuevoPoker.modelo.Carta;
import ar.edu.unlu.nuevoPoker.modelo.Jugador;

public class VistaConsola implements IVista {
    private Controlador controlador;
    private Scanner scanner = new Scanner(System.in);
    private String nombreJugador;
    
    public VistaConsola(){
        System.out.println("=== BIENVENIDO AL PÓKER ===");
    }

    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
    }

    public void iniciarPartida() {
    	System.out.print("Ingresá tu nombre: ");
        nombreJugador = scanner.nextLine().trim();
        controlador.setNombreJugador(nombreJugador);
        controlador.conectarJugador(nombreJugador);

        try {
            if (!controlador.getPartidaIniciada()) {
                mostrarMensaje("Esperando a que se conecten otros jugadores...");
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void mostrarPanelPartida() {
        System.out.println("\n--- COMIENZA LA PARTIDA ---\n");
    }

    public void mostrarCartas(List<Carta> cartas) {
        System.out.println("Tus cartas:");
        for (int i = 0; i < cartas.size(); i++) {
            System.out.println((i + 1) + ": " + cartas.get(i));
        }
    }

    public void actualizarDescripcionJuego(String texto) {
        System.out.println("\nTu juego: " + texto.toUpperCase());
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println("[MENSAJE] " + mensaje);
    }

    public void retirarse() {
        System.out.println("\n¡JUGADOR " + nombreJugador + " SE RETIRA!\n");
        controlador.retirarse(nombreJugador);
    }

    public int pedirOpcionDeApuesta(String nombre, int apuestaActual, int fichas) {
        System.out.println("\n--- TURNO DE " + nombre + " ---");
        System.out.println("Fichas: " + fichas);
        System.out.println("Apuesta actual: " + apuestaActual);
        System.out.println("0) Igualar (" + apuestaActual + ")");
        System.out.println("1) Subir apuesta");
        System.out.println("2) Retirarse");

        int opcion = -1;
        while (opcion < 0 || opcion > 2) {
            System.out.print("\nElegí una opción (0-2): ");
            try {
                opcion = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException ignored) {}
        }
        return opcion;
    }

    public int pedirMontoSubida(int apuestaActual, int fichas) {
        int monto = -1;
        System.out.print("Monto a subir (mayor a " + apuestaActual + " y hasta " + fichas + "): ");
        try {
            monto = Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception ignored) {}
        return monto;
    }
    
    public List<Integer> pedirDescartes(List<Carta> cartas) {
//        mostrarCartas(cartas);
        System.out.print("Índices a descartar (1-5 separados por espacio, enter para no descartar): ");
        String input = scanner.nextLine();
        List<Integer> descartes = new ArrayList<>();
        if (!input.trim().isEmpty()) {
            String[] partes = input.trim().split("\\s+");
            for (String parte : partes) {
                try {
                    int indice = Integer.parseInt(parte);
                    if (indice >= 1 && indice <= 5) {
                        descartes.add(indice - 1);
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        return descartes;
    }

    public void activarOpciones(boolean activar) {
        if (activar) {
            try {
                int fichas = controlador.getJugador(controlador.getNombre()).getFichas();
                System.out.println("\n[ES TU TURNO] - Fichas: " + fichas);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("\n[ESPERÁ TU TURNO]");
        }
    }

    public void mostrarRanking() {
        Jugador[] jugadores = controlador.getRanking();
        System.out.println("\n=== RANKING DE JUGADORES ===");
        boolean hayRanking = false;
        for (Jugador j : jugadores) {
            if (j != null) {
                System.out.println(j.getNombre() + " - " + j.getFichas() + " fichas");
                hayRanking = true;
            }
        }
        if (!hayRanking) {
            System.out.println("No hay jugadores en el ranking aún.");
        }
    }

    public void mostrarGanador(String nombreGanador) {
        System.out.println("\n=== FIN DE LA PARTIDA ===");
        System.out.println("¡EL JUGADOR " + nombreGanador.toUpperCase() + " GANA LA PARTIDA!");
        System.out.println("\n¿Desea ver el ranking?");
        System.out.println("1) Si");
        System.out.println("2) No");
        
        int opcion = Integer.parseInt(scanner.nextLine().trim());
        
        if(opcion == 1) {
        	mostrarRanking();
        }
        System.out.println("\n=== ¡GRACIAS POR JUGAR! ===\n");
        System.exit(0);
    }

	@Override
	public void iniciarVista() {
		iniciarPartida();
		
	}
}

