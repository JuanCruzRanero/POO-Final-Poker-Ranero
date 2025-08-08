package ar.edu.unlu.nuevoPoker.vista;

import ar.edu.unlu.nuevoPoker.controlador.Controlador;
import ar.edu.unlu.nuevoPoker.modelo.Carta;
import ar.edu.unlu.nuevoPoker.modelo.Jugador;
import ar.edu.unlu.nuevoPoker.modelo.PaloCarta;
import ar.edu.unlu.nuevoPoker.modelo.ValorCarta;

import javax.swing.*;
import java.awt.*;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class VistaGrafica implements IVista{
    private Controlador controlador;
    private final JFrame frame;
    private final JPanel panelInicio;
    private JPanel panelPartida;
    private JTextField campoNombre;
    private JPanel panelCartas;
    private JLabel estadoLabel;
    private JLabel infoJuegoLabel;

    public VistaGrafica() {
        frame = new JFrame("Poker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 350);
        frame.setLocationRelativeTo(null);
        panelInicio = crearPanelInicio();
        frame.setContentPane(panelInicio);
        iniciarVista();
    }

    public void setControlador(Controlador controlador){
        this.controlador = controlador;
    }

    private JPanel crearPanelInicio() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel texto = new JLabel("BIENVENIDO AL PÓKER", SwingConstants.CENTER);
        texto.setFont(new Font("Arial", Font.BOLD, 24));
        texto.setAlignmentX(Component.CENTER_ALIGNMENT);

        campoNombre = new JTextField(20);
        campoNombre.setMaximumSize(new Dimension(200, 30));
        campoNombre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel labelNombre = new JLabel("Ingresá tu nombre:");
        labelNombre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton jugarBtn = new JButton("JUGAR");
        atributosBotones(jugarBtn);
        jugarBtn.addActionListener(e -> iniciarPartida());

        JButton rankingBtn = new JButton("Ranking");
        atributosBotones(rankingBtn);
        rankingBtn.addActionListener(e -> mostrarRanking());

        panel.add(Box.createVerticalStrut(20));
        panel.add(texto);
        panel.add(Box.createVerticalStrut(20));
        panel.add(labelNombre);
        panel.add(campoNombre);
        panel.add(Box.createVerticalStrut(20));
        panel.add(jugarBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(rankingBtn);

        return panel;
    }

    private JPanel crearPanelPartida() {
        JPanel panel = new JPanel(new BorderLayout());

        estadoLabel = new JLabel("Jugador: " + controlador.getNombre().toUpperCase(), SwingConstants.CENTER);
        panel.add(estadoLabel, BorderLayout.NORTH);
        JPanel zonaCentral = new JPanel();
        zonaCentral.setLayout(new BoxLayout(zonaCentral, BoxLayout.Y_AXIS));

        panelCartas = new JPanel(new FlowLayout());
        panelCartas.setBorder(BorderFactory.createTitledBorder("Tus cartas"));
        zonaCentral.add(panelCartas);

        infoJuegoLabel = new JLabel("Tu juego: ", SwingConstants.CENTER);
        infoJuegoLabel.setFont(new Font("Arial", Font.BOLD, 16));
        infoJuegoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoJuegoLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        zonaCentral.add(infoJuegoLabel);
        zonaCentral.add(Box.createVerticalStrut(10));
        panel.add(zonaCentral, BorderLayout.CENTER);
        return panel;
    }

    public void actualizarDescripcionJuego(String texto) {
        if (infoJuegoLabel != null) {
            infoJuegoLabel.setText("Tu juego: " + texto.toUpperCase());
        }
    }

    public void iniciarVista(){
        if(!frame.isVisible()){
            frame.setVisible(true);
        }
    }

    public void mostrarPanelPartida() {
        panelPartida = crearPanelPartida();
        frame.setContentPane(panelPartida);
        frame.revalidate();
        frame.repaint();
    }

    public void iniciarPartida(){
        String nombre = campoNombre.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Por favor ingresá tu nombre.");
            return;
        }

        controlador.setNombreJugador(nombre);
        controlador.conectarJugador(nombre);

        try {
            if (!controlador.getPartidaIniciada()) {
                mostrarMensaje("Esperando a que se conecten otros jugadores...");
            }
        }
        catch (RemoteException e){
            e.printStackTrace();
        }
    }

    public void mostrarCartas(java.util.List<Carta> cartas) {
        if (panelCartas == null) {
            mostrarMensaje("Error con el panel de cartas");
            return;
        }
        panelCartas.removeAll();
        for (Carta carta : cartas) {
            ValorCarta valor = carta.getValor();
            PaloCarta palo = carta.getPalo();
            String texto = "<html><div style='text-align: center;'>" +
                    "<b>" + valor + "</b><br>" +
                    palo + "</div></html>";
            JLabel lblCarta = new JLabel(texto);
            lblCarta.setPreferredSize(new Dimension(100, 120));
            lblCarta.setHorizontalAlignment(SwingConstants.CENTER);
            lblCarta.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            lblCarta.setOpaque(true);
            lblCarta.setBackground(Color.WHITE);

            if (palo == PaloCarta.CORAZON || palo == PaloCarta.DIAMANTE) {
                lblCarta.setForeground(Color.RED);
            } else {
                lblCarta.setForeground(Color.BLACK);
            }
            panelCartas.add(lblCarta);
        }
        panelCartas.revalidate();
        panelCartas.repaint();
    }

    public void retirarse(){
        String nombre = campoNombre.getText().trim();
        JOptionPane.showMessageDialog(frame, "¡JUGADOR " + nombre.toUpperCase() + " SE RETIRA!");
        controlador.retirarse(nombre);
    }

    public void mostrarMensaje(String mensaje){
        JOptionPane.showMessageDialog(frame, mensaje);
    }

    public int pedirOpcionDeApuesta(String nombre, int apuestaActual, int fichas) {
        String[] opciones = {
                "Igualar (" + apuestaActual + ")",
                "Subir apuesta",
                "Retirarse"
        };

        return JOptionPane.showOptionDialog(
                frame,
                nombre + " - Fichas: " + fichas + "\nApuesta actual: " + apuestaActual,
                "Elegí tu acción",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]  // opción preseleccionada
        );
    }

    public int pedirMontoSubida(int apuestaActual, int fichas) {
        String input = JOptionPane.showInputDialog(
                frame,
                "Monto a subir (mayor a " + apuestaActual + " y hasta " + fichas + "):"
        );
        try {
            return Integer.parseInt(input.trim());
        } catch (Exception e) {
            return -1;
        }
    }

    public List<Integer> pedirDescartes(List<Carta> cartas) {
        mostrarCartas(cartas);

        StringBuilder mensaje = new StringBuilder("Selecciona cartas a descartar (1-5 separados por espacio, dejar en blanco para no descartar):\n");
        for (int i = 0; i < cartas.size(); i++) {
            mensaje.append(i+1).append(": ").append(cartas.get(i)).append("\n");
        }

        String input = JOptionPane.showInputDialog(frame, mensaje.toString());
        List<Integer> descartes = new ArrayList<>();

        if (input != null && !input.trim().isEmpty()) {
            try {
                String[] partes = input.trim().split("\\s+");
                for (String parte : partes) {
                    int indice = Integer.parseInt(parte);
                    if (indice >= 1 && indice <= 5) {
                        descartes.add(indice - 1);
                    }
                }
            } catch (NumberFormatException e) {
                mostrarMensaje("Entrada inválida. Usa números del 1 al 5.");
            }
        }

        return descartes;
    }
    private void atributosBotones(JButton btn) {
        btn.setBackground(Color.white);
        btn.setForeground(Color.black);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    public void activarOpciones(boolean activar) {
        try {
            if (activar) {
                estadoLabel.setText("TU TURNO - Fichas: " + controlador.getJugador(controlador.getNombre()).getFichas());
            } else {
                estadoLabel.setText("Espera... Aún no es tu turno.");
            }
        } catch (RemoteException e){
            e.printStackTrace();
        }
    }

    public void mostrarRanking() {
        Jugador[] jugadoresRanking = controlador.getRanking();
        String finalRanking;
        if (jugadoresRanking[0] != null) {
            finalRanking = jugadoresRankingAtributos(jugadoresRanking);
            SwingUtilities.invokeLater(()-> JOptionPane.showMessageDialog(null, finalRanking, "Ranking", JOptionPane.INFORMATION_MESSAGE));
        } else {
            SwingUtilities.invokeLater(()-> JOptionPane.showMessageDialog(null, "No hay jugadores en el ranking aun", "Ranking", JOptionPane.INFORMATION_MESSAGE));
        }
    }

    public String jugadoresRankingAtributos(Jugador[] jugadoresRanking) {
        StringBuilder ranking = new StringBuilder("<html><body style='font-family: Arial, sans-serif; font-size:14px;'>");
        ranking.append("<h2 style='color: #ff6347; text-align: center;'>Ranking de Jugadores</h2>");
        ranking.append("<table style='width: 100%; border-collapse: collapse;'>");
        ranking.append("<tr style='background-color: #f2f2f2;'><th style='border: 1px solid #dddddd; padding: 8px;'>Nombre</th><th style='border: 1px solid #dddddd; padding: 8px;'>Fichas</th></tr>");

        boolean alternar = false;
        for (Jugador j : jugadoresRanking) {
            if (j != null) {
                String bgColor = alternar ? "#ffffff" : "#f9f9f9";
                ranking.append("<tr style='background-color: ").append(bgColor).append(";'>")
                        .append("<td style='border: 1px solid #dddddd; padding: 8px;'>").append(j.getNombre()).append("</td>")
                        .append("<td style='border: 1px solid #dddddd; padding: 8px;'>").append(j.getFichas()).append(" fichas</td>")
                        .append("</tr>");
                alternar = !alternar;
            }
        }

        ranking.append("</table>");
        ranking.append("</body></html>");
        return ranking.toString();
    }
    
    public void mostrarGanador(String nombreGanador) {
    	panelPartida.setVisible(false);
        JFrame ventana = new JFrame("¡Fin de la partida!");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setSize(400, 200);
        ventana.setLocationRelativeTo(frame);

        JLabel mensaje = new JLabel("El jugador " + nombreGanador + " gana la partida", SwingConstants.CENTER);
        mensaje.setFont(new Font("Arial", Font.BOLD, 16));

        JButton botonCerrar = new JButton("Cerrar");
        JButton botonRanking = new JButton("Ranking");

        botonCerrar.addActionListener(e -> System.exit(0));
        botonRanking.addActionListener(e -> mostrarRanking());

        JPanel panelBotones = new JPanel();
        panelBotones.add(botonCerrar);
        panelBotones.add(botonRanking);

        ventana.setLayout(new BorderLayout());
        ventana.add(mensaje, BorderLayout.CENTER);
        ventana.add(panelBotones, BorderLayout.SOUTH);

        ventana.setVisible(true);
    }

}
