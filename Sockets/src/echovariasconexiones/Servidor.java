/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package echovariasconexiones;

import java.io.IOException;
import java.net.ServerSocket;

/**
 *
 * @author Alumno Mañana
 */
public class Servidor {

    private ServerSocket serverSocket;

    public void levantarConexion(int puerto) {
        try {
            serverSocket = new ServerSocket(puerto);
        } catch (IOException e) {
            System.err.println("Error levantando el servidor: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Servidor s = new Servidor();
        s.levantarConexion(5000);

    }
}
