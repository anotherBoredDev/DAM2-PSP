package ejer_notas;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Servidor {

    private final String COMANDO_TERMINACION = "salir";
    private final File FICHERO_NOTAS;
    private final List<Socket> conexiones;

    private ServerSocket serverSocket;
    private Thread hiloConexiones;

    public Servidor(Path ficheroNotas) {
        this.FICHERO_NOTAS = ficheroNotas.toFile();
        this.conexiones = new ArrayList<>();
    }

    public void levantarConexion(int puerto) {

        try {
            serverSocket = new ServerSocket(puerto);
            System.out.println("Servidor levantado en el puerto: " + puerto);
            System.out.println("Esperando conexiones...");
        } catch (IOException e) {
            System.err.println("Error levantando la conexión: " + e.getMessage());
            System.exit(1);
        }
    }

    public void aceptarConexiones() {
        new Thread(() -> {
            try {
                while (true) {
                    Socket socket = serverSocket.accept();
                    conexiones.add(socket);
                    System.out.println("Conexión establecida con " + socket.getInetAddress().getHostName());
                    recibirMensajes(socket);
                }
            } catch (IOException e) {
                System.err.println("Error estableciendo la conexión: " + e.getMessage());
                System.exit(1);
            }
        }).start();
    }

    public void recibirMensajes(Socket socket) {
        new Thread(() -> {
            String usuario;
            String entrada;
            try (DataInputStream dis = new DataInputStream(socket.getInputStream()); DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {
                usuario = dis.readUTF().strip();
                do {
                    entrada = dis.readUTF().strip();
                    procesarComando(dos, entrada);
                    System.out.println(String.format("[%s] >> %s", usuario, entrada));
                } while (!entrada.equals(COMANDO_TERMINACION));
            } catch (EOFException e) {
                System.out.println("");
            } catch (IOException e) {
                System.err.println("Error al acceder al flujo de entrada del socket" + socket.getInetAddress().getHostName() + ": " + e.getMessage());
            } finally {
                cerrarConexion(socket);
            }
        }).start();
    }

    private void enviar(DataOutputStream dos, String s) {
        try {
            dos.writeUTF(s);
            dos.flush();
        } catch (IOException e) {
            System.err.println("Error al escribir al flujo de salida: " + e.getMessage());
        }
    }

    private void procesarComando(DataOutputStream dos, String entrada) {
        String[] argumentos = entrada.split("\\s+");
        String comando = argumentos[0];
        String mensaje;

        switch (comando) {
            case "nota" ->
                mensaje = nota(argumentos);
            case "notas" ->
                mensaje = notas(argumentos);
            case "media" ->
                mensaje = media(argumentos);
            case "registrar" ->
                mensaje = registrar(argumentos);
            case "ayuda" ->
                mensaje = ayuda();
            case COMANDO_TERMINACION ->
                mensaje = "Bye bye!";
            default ->
                mensaje = "Comando no válido. Escribe 'ayuda' para listar los comandos disponibles.";
        }

        enviar(dos, mensaje);
    }

    private String nota(String[] argumentos) {
        if (argumentos.length < 2) {
            return "No se han proporcionado alumnos suficientes. Escribe 'ayuda' para ver como funciona el comando.";
        }

        String[] alumnos = new String[argumentos.length - 1];
        int[] notas = new int[argumentos.length - 1];

        // Iniciar arrays con valores predeterminados
        for (int i = 1; i < argumentos.length; i++) {
            alumnos[i - 1] = argumentos[i];
        }

        for (int i = 0; i < notas.length; i++) {
            notas[i] = -1;
        }

        // Leer fichero y asignar la nota correspondiente si se encuentra
        // Sincronizado para evitar escrituras mientas se lee el fichero
        synchronized (FICHERO_NOTAS) {
            try (BufferedReader br = new BufferedReader(new FileReader(FICHERO_NOTAS))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    String[] registro = linea.strip().split("\\s+");
                    for (int i = 0; i < alumnos.length; i++) {
                        if (alumnos[i].equalsIgnoreCase(registro[0])) {
                            alumnos[i] = registro[0]; // Cambia el nombre a como está definido en notas.txt (capitalización correcta)
                            notas[i] = Integer.parseInt(registro[1]);
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error al leer los datos del archivo de notas. " + e.getMessage());
            }
        }

        // Construir mensaje que va a devolver el servidor
        StringBuilder mensaje = new StringBuilder();
        mensaje.append("Notas de los alumnos:\n");

        for (int i = 0; i < alumnos.length; i++) {
            mensaje.append("\t");
            if (notas[i] > 0) {
                mensaje.append(alumnos[i]).append(" -> ").append(notas[i]);
            } else {
                mensaje.append(alumnos[i]).append(" -> ").append("No existe un alumno con este nombre");
            }
            mensaje.append("\n");
        }

        // Devolver mensaje
        return mensaje.toString();
    }

    private String notas(String[] argumentos) {
        if (argumentos.length > 1) {
            return "Se han proporcionado argumentos de más. Escribe 'ayuda' para ver como funciona el comando.";
        }

        Map<String, Integer> alumnos = new HashMap<>();

        // Leer fichero y obtener todos los alumnos con sus notas
        // Sincronizado para evitar escrituras mientas se lee el fichero
        synchronized (FICHERO_NOTAS) {
            try (BufferedReader br = new BufferedReader(new FileReader(FICHERO_NOTAS))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    String[] registro = linea.strip().split("\\s+");
                    alumnos.put(registro[0], Integer.valueOf(registro[1]));
                }
            } catch (IOException e) {
                System.err.println("Error al leer los datos del archivo de notas. " + e.getMessage());
            }
        }

        // Construir mensaje que va a devolver el servidor
        StringBuilder mensaje = new StringBuilder();
        mensaje.append("Todas las notas:\n");

        for (String alumno : alumnos.keySet()) {
            mensaje.append("\t");
            mensaje.append(alumno).append(" -> ").append(alumnos.get(alumno));
            mensaje.append("\n");
        }

        return mensaje.toString();
    }

    private String media(String[] argumentos) {
        if (argumentos.length > 1) {
            return "Se han proporcionado argumentos de más. Escribe 'ayuda' para ver como funciona el comando.";
        }

        int alumnos = 0;
        float media = 0;

        // Leer el fichero y obtener todas las notas y numero de alumnos
        // Sincronizado para evitar escrituras mientas se lee el fichero
        synchronized (FICHERO_NOTAS) {
            try (BufferedReader br = new BufferedReader(new FileReader(FICHERO_NOTAS))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    int nota = Integer.parseInt(linea.strip().split("\\s+")[1]);
                    media += nota;
                    alumnos++;
                }
            } catch (IOException e) {
                System.err.println("Error al leer los datos del archivo de notas. " + e.getMessage());
            }
        }

        // Calcular media
        media /= alumnos;

        // Construir mensaje que va a devolver el servidor
        StringBuilder mensaje = new StringBuilder();
        mensaje.append("La nota media de los ").append(alumnos).append(" alumnos es: ").append(media);

        return mensaje.toString();
    }

    private String registrar(String[] argumentos) {
        if (argumentos.length < 3) {
            return "No se han proporcionado los argumentos suficientes. Escribe 'ayuda' para ver como funciona el comando.";
        }

        if (argumentos.length % 2 == 0) { // Si los argumentos son par (comando alumno1 nota1 alumno2 <falta nota2>) el comando falla
            return "Se han proporcionado argumentos de más. Escribe 'ayuda' para ver como funciona el comando.";
        }

        String[] alumnos = new String[(argumentos.length - 1) / 2];
        int[] notas = new int[alumnos.length];

        for (int i = 0; i < alumnos.length; i++) {
            try {
                int argumentosIndex = i * 2 + 1;
                alumnos[i] = argumentos[argumentosIndex];
                notas[i] = Integer.parseInt(argumentos[argumentosIndex + 1]);
            } catch (NumberFormatException e) {
                return "No se ha introducido una nota para el alumno " + alumnos[i] + ". Escribe 'ayuda' para ver como funciona el comando.";
            }
        }

        // Escribir alumno con su nota al fichero
        // Sincronizado para evitar lecturas mientras se escribe el alumno al fichero
        synchronized (FICHERO_NOTAS) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(FICHERO_NOTAS, true))) {
                for (int i = 0; i < alumnos.length; i++) {
                    String registro = alumnos[i] + " " + notas[i];
                    bw.write(registro);
                    bw.newLine();
                }
            } catch (IOException e) {
                System.err.println("Error al escribir los datos del archivo de notas. " + e.getMessage());
            }
        }

        // Construir mensaje que va a devolver el servidor
        StringBuilder mensaje = new StringBuilder();
        if (alumnos.length == 1) {
            mensaje.append("Se ha registrado el siguiente alumno:");
        } else {
            mensaje.append("Se han registrado los siguientes alumnos:");
        }

        for (int i = 0; i < alumnos.length; i++) {
            mensaje.append("\n\t")
                    .append(alumnos[i])
                    .append(" con la nota ")
                    .append(notas[i]);
        }

        return mensaje.toString();
    }

    private String ayuda() {
        String mensaje = """
                         Comandos disponibles:
                         \tnota <alumno> [alumno]... - muestra la nota del alumno o alumnos especificados
                         \tnotas - muestra las notas de todos los alumnos
                         \tmedia - muestra la media de la nota de todos los alumnos
                         \tregistrar <alumno> <nota> [<alumno> <nota>]... - registra el alumno o alumnos con su nota
                         """.stripIndent();

        return mensaje;
    }

    public void cerrarConexion(Socket socket) {
        try {
            socket.close();
            conexiones.remove(socket);
            System.out.println("La conexión con " + socket.getInetAddress().getHostAddress() + " se ha cerrado correctamente.");
        } catch (IOException e) {
            System.err.println("Error al cerrar la conexión: " + e.getMessage());
        }
    }

    public void cerrarServidor() {
        try {
            System.out.println("Cerrando todas las conexiones...");
            for (Socket s : conexiones) {
                s.close();
                System.out.println("La conexión con " + s.getInetAddress().getHostAddress() + " se ha cerrado correctamente.");
            }
            serverSocket.close();
            hiloConexiones.interrupt();
            System.out.println("Servidor cerrado correctamente");
        } catch (IOException e) {
            System.err.println("Error al cerrar la conexión: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Introduce el puerto (8000 predeterminado):");
        String puerto = sc.nextLine();

        if (puerto.isBlank()) {
            puerto = "8000";
        }

        Path ficheroNotas = Path.of("datos", "notas.txt");

        Servidor s = new Servidor(ficheroNotas);
        s.levantarConexion(Integer.parseInt(puerto));
        s.aceptarConexiones();
    }
}
