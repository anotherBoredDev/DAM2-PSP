package ejer_notas;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

public class Cliente {

    private final String COMANDO_TERMINACION = "salir";
    private final String usuario;

    private Socket socket;
    private Scanner sc;

    public Cliente(String usuario) {
        this.usuario = usuario;
        sc = new Scanner(System.in);
    }

    public void conectar(String host, int puerto) {
        try {
            socket = new Socket(host, puerto);
            System.out.println("Conectado a " + socket.getInetAddress().getHostName() + ":" + socket.getPort());
        } catch (UnknownHostException e) {
            System.err.println("No se ha encontrado el host: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Puerto especificado no válido (0-65535): " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error al establecer la conexión. " + e.getMessage());
        }
    }

    public void enviarMensajes() {
        new Thread(() -> {
            String entrada;
            try (DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {
                dos.writeUTF(usuario);
                dos.flush();
                while (true) {
                    System.out.print("[TU] >> ");
                    entrada = sc.nextLine();

                    if (!entrada.isBlank()) {
                        dos.writeUTF(entrada);
                        dos.flush();
                    }
                }
            } catch (IOException e) {
                System.err.println("Error al acceder al flujo de salida del socket: " + e.getMessage());
            }
        }).start();
    }

    public void recibirMensajes() {
        new Thread(() -> {
            String entrada;
            try (DataInputStream dis = new DataInputStream(socket.getInputStream())) {
                do {
                    entrada = dis.readUTF();
                    System.out.println("\n[SERVIDOR] >> " + entrada);
                    System.out.print("[TU] >> ");
                } while (!entrada.equals(COMANDO_TERMINACION));
            } catch (EOFException e) {
                System.out.println("");
            } catch (IOException e) {
                System.err.println("Error al acceder al flujo de entrada: " + e.getMessage());
            } finally {
                cerrarConexion(socket);
            }
        }).start();
    }

    public void cerrarConexion(Socket socket) {
        try {
            socket.close();
            System.out.println("La conexión con " + socket.getInetAddress().getHostAddress() + ":" + socket.getPort() + " se ha cerrado correctamente.");

            System.exit(0);
        } catch (IOException e) {
            System.err.println("Error cerrar la conexión: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Introduce el host (localhost predeterminado):");
        String host = sc.nextLine().strip();

        System.out.println("Introduce el puerto (8000 predeterminado):");
        String puerto = sc.nextLine();

        System.out.println("Introduce usuario (User predeterminado):");
        String usuario = sc.nextLine().strip().toUpperCase();

        if (host.isBlank()) {
            host = "localhost";
        }

        if (puerto.isBlank()) {
            puerto = "8000";
        }

        if (usuario.isBlank()) {
            usuario = "USER";
        }

        Cliente c = new Cliente(usuario);
        c.conectar(host, Integer.parseInt(puerto));
        c.recibirMensajes();
        c.enviarMensajes();
    }
}
