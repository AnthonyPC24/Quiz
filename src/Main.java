
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Main {
    public static void main(String[] args){

        String filename = "src/resource/preguntas.txt";
        // Almaceno categorias y asocio la lista de preguntas como valores
        // LinkedHasMap mantiene el orden de los elementos
        Map<String, List<String>> categories = new LinkedHashMap<>();

        // Metodo procesar archivos
        procesarArchivo(filename, categories);

        if (categories.isEmpty()) {
            System.out.println("No se encontraron categorías o preguntas en el archivo.");
            return;
        }

        Scanner scanner = new Scanner(System.in);
        boolean jugarDeNuevo = true;

        while (jugarDeNuevo) {
            // Metodo que pregunta el nombre del usuario
            String nombre = obtenerNombreUsuario(scanner);

            // Metodo para obtener el numero de preguntas
            System.out.println("Cuantas preguntas deseas contestar");
            int numPreguntas = obtenerNumeroPreguntas(scanner);

            // Metodo para seleccionar la categoria
            List<String> preguntas = seleccionarCategoria(scanner, categories);

            if (preguntas == null) return;

            List<String> preguntasSeleccionadas = new ArrayList<>();
            Random random = new Random();
            List<Integer> indicesDisponibles = new ArrayList<>();
            for (int i = 0; i < preguntas.size(); i++) {
                indicesDisponibles.add(i);
            }

            for (int i = 0; i < numPreguntas; i++) {
                int indiceAleatorio = random.nextInt(indicesDisponibles.size());
                preguntasSeleccionadas.add(preguntas.get(indicesDisponibles.get(indiceAleatorio)));
                indicesDisponibles.remove(indiceAleatorio);
            }

            // Metodo para procesar las preguntas
            procesarPreguntas(preguntasSeleccionadas, scanner);

            // Metodo para jugar de nuevo
            jugarDeNuevo = preguntarSiJugarDeNuevo(scanner);
            if (!jugarDeNuevo) {
                System.out.println("Gracias por jugar");
            }
        }
    }

    private static void procesarArchivo(String filename, Map<String, List<String>> categories) {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(filename));
            String line;
            String currentCategory = null;

            // Leer y almacenar las preguntas en un mapa por categoría
            while ((line = br.readLine()) != null) {
                line = line.trim();

                // Detectar categorías
                if (line.startsWith("#")) {
                    currentCategory = line; // Eliminar el '#'
                    categories.put(currentCategory, new ArrayList<>());
                } else if (currentCategory != null && !line.isEmpty()) {
                    // Añadir la pregunta a la categoría correspondiente
                    categories.get(currentCategory).add(line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("No se ha encontrado el fichero.");
        } catch (IOException e) {
            System.out.println("Ha habido un error durante la lectura del archivo.");
        } finally {
            try {
                if (br != null) {
                    br.close();
                }
            } catch (IOException e) {
                System.out.println("Error cerrando el archivo.");
            }
        }
    }

    private static String obtenerNombreUsuario(Scanner scanner) {
        System.out.println("¡Bienvenido al quiz! ¿Cuál es tu nombre?");
        return scanner.nextLine();
    }

    private static int obtenerNumeroPreguntas(Scanner scanner) {
        int numPreguntas = 0;
        while (numPreguntas < 5) {
            try {
                numPreguntas = Integer.parseInt(scanner.nextLine());
                if (numPreguntas < 5) {
                    System.out.println("Por favor, el minimo de preguntas es 5.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor, ingresa un número válido.");
            }
        }
        return numPreguntas;
    }

    public static List<String> seleccionarCategoria(Scanner scanner, Map<String, List<String>> categories) {
        System.out.println("Elige una categoría:");

        List<String> categoriasDisponibles = new ArrayList<>(categories.keySet());
        for (int i = 0; i < categoriasDisponibles.size(); i++) {
            String categoriaFormateada = categoriasDisponibles.get(i)
                    .replace("#", "")    // Eliminar el '#'
                    .replace("_", " ");  // Reemplazar _ por espacio
            System.out.println((i + 1) + ". " + categoriaFormateada);
        }

        int opcionCategoria = 0;
        while (opcionCategoria < 1 || opcionCategoria > categoriasDisponibles.size()) {
            try {
                opcionCategoria = Integer.parseInt(scanner.nextLine());
                if (opcionCategoria < 1 || opcionCategoria > categoriasDisponibles.size()) {
                    System.out.println("Por favor, elige una opción válida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor, ingresa un número válido.");
            }
        }

        String categoriaOriginal = categoriasDisponibles.get(opcionCategoria - 1);
        String categoriaFormateada = categoriaOriginal.substring(1).replace("_", " ");
        System.out.println("Has elegido la categoría: " + categoriaFormateada);
        System.out.println("Buena Suerte");

        List<String> preguntas = categories.get(categoriaOriginal);
        if (preguntas == null || preguntas.isEmpty()) {
            System.out.println("No hay preguntas disponibles en esta categoría.");
            return null;  // Retorna null si no hay preguntas
        }

        return preguntas;
    }

    public static void procesarPreguntas(List<String> preguntasSeleccionadas, Scanner scanner) {
        int respuestasCorrectas = 0;

        for (String pregunta : preguntasSeleccionadas) {
            String[] partes = pregunta.split("\\|");
            String preguntaTexto = partes[0];
            String opcionA = partes[1];
            String opcionB = partes[2];
            String opcionC = partes[3];
            String respuestaCorrecta = partes[4].split("\\.")[1].trim();

            // Mostrar la pregunta y opciones
            System.out.println(preguntaTexto);
            System.out.println(opcionA);
            System.out.println(opcionB);
            System.out.println(opcionC);

           // Obtener respuestas de usuario
            String respuestaUsuario = obtenerRespuestaUsuario(scanner);

            if (respuestaUsuario.equals(respuestaCorrecta)) {
                System.out.println("¡Correcto!");
                respuestasCorrectas++;
            } else {
                System.out.println("Incorrecto. La respuesta correcta era: " + respuestaCorrecta);
            }
            System.out.println();
        }

        // Mostrar el porcentaje de respuestas correctas
        double porcentaje = (double) respuestasCorrectas / preguntasSeleccionadas.size() * 100;
        System.out.println("Tu porcentaje de respuestas correctas es: " + porcentaje + "%");
    }

    public static String obtenerRespuestaUsuario(Scanner scanner) {
        String respuestaUsuario = "";
        for (int intentos = 0; intentos < 3; intentos++) {
            System.out.print("Tu respuesta (A/B/C): ");
            respuestaUsuario = scanner.nextLine().toUpperCase();
            if (respuestaUsuario.matches("[ABCabc]")) {
                break;
            } else {
                System.out.println("Por favor, ingresa A, B o C.");
            }
        }
        return respuestaUsuario;
    }

    public static boolean preguntarSiJugarDeNuevo(Scanner scanner) {
        System.out.println("¿Quieres jugar otra vez? (S/N)");
        String respuesta = scanner.nextLine().trim().toUpperCase();
        return respuesta.matches("[Ss]");
    }


}
