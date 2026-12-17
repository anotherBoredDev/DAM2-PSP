package notasalumnos;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class NotasAlumnos {

    public static void main(String[] args) {
        Path rutaNotas = Path.of("notas.txt");
        int numeroAlumnos = 0;
        double media = 0;
        List<String> alumnosNotasMasAltas = new ArrayList<>();
        List<String> alumnosNotasMasBajas = new ArrayList<>();
        double notaMasAlta = 0;
        double notaMasBaja = 10;

        try (BufferedReader reader = Files.newBufferedReader(rutaNotas)) {
            String linea;

            while ((linea = reader.readLine()) != null) {
                Scanner sc = new Scanner(linea);
                sc.useDelimiter(" ");

                String alumno = sc.next();
                double nota = Double.parseDouble(sc.nextLine());

                if (nota > notaMasAlta) {
                    notaMasAlta = nota;
                    alumnosNotasMasAltas.clear();
                    alumnosNotasMasAltas.add(alumno);
                } else if (nota == notaMasAlta) {
                    alumnosNotasMasAltas.add(alumno);
                }

                if (nota < notaMasBaja) {
                    notaMasBaja = nota;
                    alumnosNotasMasBajas.clear();
                    alumnosNotasMasBajas.add(alumno);
                } else if (nota == notaMasBaja) {
                    alumnosNotasMasBajas.add(alumno);
                }

                media += nota;
                numeroAlumnos++;
            }
        } catch (IOException e) {
            System.out.println("Ne hago caca encima porque no se leer un fichero");
        }

        media /= numeroAlumnos;

        System.out.println("Media: " + media);
        System.out.println("Los alumnos con la nota más alta son: " + alumnosNotasMasAltas.toString() + " con un " + notaMasAlta);
        System.out.println("Los alumnos con la nota más baja son: " + alumnosNotasMasBajas.toString() + " con un " + notaMasBaja);
    }

}
