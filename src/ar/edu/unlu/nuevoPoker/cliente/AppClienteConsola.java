package ar.edu.unlu.nuevoPoker.cliente;

import java.rmi.RemoteException;
import javax.swing.JOptionPane;
import ar.edu.unlu.nuevoPoker.controlador.Controlador;
import ar.edu.unlu.nuevoPoker.vista.IVista;
import ar.edu.unlu.nuevoPoker.vista.VistaConsola;
import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.cliente.Cliente;

//import ar.edu.unlu.rmimvc.Util;
//import java.util.ArrayList;

public class AppClienteConsola {

    public static void main(String[] args) {
//        ArrayList<String> ips = Util.getIpDisponibles();
//        String ip = (String) JOptionPane.showInputDialog(
//                null,
//                "Seleccione la IP en la que escuchará peticiones el cliente", "IP del cliente",
//                JOptionPane.QUESTION_MESSAGE,
//                null,
//                ips.toArray(),
//                null
//        );
        String port = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el puerto en el que escuchará peticiones el cliente", "Puerto del cliente",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                9999
        );
//        String ipServidor = (String) JOptionPane.showInputDialog(
//                null,
//                "Seleccione la IP en la corre el servidor", "IP del servidor",
//                JOptionPane.QUESTION_MESSAGE,
//                null,
//                null,
//                null
//        );
//        String portServidor = (String) JOptionPane.showInputDialog(
//                null,
//                "Seleccione el puerto en el que corre el servidor", "Puerto del servidor",
//                JOptionPane.QUESTION_MESSAGE,
//                null,
//                null,
//                8888
//        );
        IVista vista = new VistaConsola();
        Controlador controladorConsola = new Controlador(vista);
        vista.setControlador(controladorConsola);
        Cliente c = new Cliente("127.0.0.1", Integer.parseInt(port), "127.0.0.1", 8888);
//        vista.iniciarVista();
        try {
            c.iniciar(controladorConsola);
            vista.iniciarVista();
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (RMIMVCException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

}
