package ejerencriptacionbasica;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

/**
 *
 * @author Alumno Mañana
 */
public class Servidor {

    private final HashMap<String, Thread> clientesConectados;

    private ServerSocket serverSocket;

    public Servidor() {
        this.clientesConectados = new HashMap<>();
    }

    public void levantarConexion(int puerto) {
        try {
            serverSocket = new ServerSocket(puerto);
            System.out.println("Conexión levantada correctamente en el puerto " + puerto);
        } catch (IOException e) {
            System.err.println("Error al levantar la conexión: " + e.getMessage());
        }
    }

    public void aceptarConexiones() {
        try {
            while (true) {
                Socket conexion = serverSocket.accept();
                
            }
        } catch (IOException e) {
            System.out.println("Error al aceptar conexiones: " + e.getMessage());
        }
    }
}
