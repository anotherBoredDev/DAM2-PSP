/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package notasalumnos;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 *
 * @author Alumno Mañana
 */
public class NotasAlumnosMedia {
    public static void main(String[] args) {
        Map<String,Double> asignaturasMedias = new HashMap<>();
        Map<String, Integer> asignaturasAlumnos = new HashMap<>();
        int numeroAlumnos = 1;
        
        String rutaNotas = "boletinesNotas\\";
        File rutaAlumno = new File(rutaNotas + "Alumno" + numeroAlumnos);
        
        while (rutaAlumno.exists() && rutaAlumno.isDirectory()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(rutaAlumno.getPath() + "\\notas.txt") )){
                String linea;

                while ((linea = reader.readLine()) != null) {
                    Scanner sc = new Scanner(linea);
                    sc.useDelimiter(" ");

                    String asignatura = sc.next();
                    double nota = Double.parseDouble(sc.nextLine());

                    if (asignaturasMedias.containsKey(asignatura)) {
                        asignaturasMedias.put(asignatura, asignaturasMedias.get(asignatura) + nota);
                        asignaturasAlumnos.put(asignatura, asignaturasAlumnos.get(asignatura) + 1);
                    } else {
                        asignaturasMedias.put(asignatura, nota);
                        asignaturasAlumnos.put(asignatura, 1);
                    }
                }
                
                numeroAlumnos++;
                rutaAlumno = new File(rutaNotas + "Alumno" + numeroAlumnos);
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
        
        for (String key : asignaturasMedias.keySet()) {
            asignaturasMedias.put(key, asignaturasMedias.get(key) / asignaturasAlumnos.get(key));
        }
        
        System.out.println(asignaturasMedias);
    }
}
