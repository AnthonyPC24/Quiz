public class quiz {
    public static void main(String[] args){
        totalcategorias = procesarArchivo(filename, categorias, preguntas);
        if (totalcategorias == 0) {
            System.out.println("No se encontraron categorías o preguntas en el archivo");
        }

        Scanner sc = new Scanner(System.in);
        boolean jugarDeNuevo = true;

        while(jugarDeNuevo) {
            // Solicitar nombre del usuario
            System.out.println("¡Bienvenido al Quiz! ¿Cuál es tu nombre?");
            String nombre = sc.nextLine();

            // Preguntar cuántas preguntas desea responder
            System.out.println("Hola " + nombre + " ¿Cuántas preguntas deseas contestar? (mínimo 5)");
            int numPreguntas = obtenerNumeroPregunta(sc);

            // Seleccionar categoría
            System.out.println("Elija la categoría");
            int indiceCategoria = seleccionarCategoria(sc, categorias, totalcategorias);

            // Filtrar preguntas de la categoría seleccionada
            String[] preguntasFiltradas = filtrarPreguntasPorCategorias(indiceCategoria, preguntas, categorias, totalcategorias);

            // Seleccionar preguntas aleatorias de las preguntas filtradas (solo de la categoría seleccionada)
            String[] preguntasSeleccionadas = seleccionarPreguntasAleatorias(preguntasFiltradas, numPreguntas);

            // Mezclar preguntas seleccionadas
            mezclarPreguntas(preguntasSeleccionadas);

            int respuestasCorrectas = 0;
            int totalRespondidas = 0;

            // Elegir las respuestas para cada pregunta seleccionada
            for (int i = 0; i < Math.min(numPreguntas, preguntasSeleccionadas.length); i++) {
                boolean esCorrecta = manejarPregunta(preguntasSeleccionadas[i], sc);
                totalRespondidas++;
                if (esCorrecta) {
                    respuestasCorrectas++;
                }
            }

            double porcentajeCorrectas = ((double) respuestasCorrectas) / totalRespondidas * 100;
            System.out.println("\n--- Resultados finales ---");
            System.out.println("Has respondido correctamente " + respuestasCorrectas + " de " + totalRespondidas + " preguntas");
            System.out.printf("Porcentaje de aciertos: %.2f%%\n", porcentajeCorrectas);

            mostrarMensajeResultados(porcentajeCorrectas);

            jugarDeNuevo = preguntarSiJugarDeNuevo(sc);
            if (!jugarDeNuevo) {
                System.out.println("Gracias por participar");
            }
        }
    }

    // Método para seleccionar preguntas aleatorias de las preguntas filtradas
    private static String[] seleccionarPreguntasAleatorias(String[] preguntasFiltradas, int numPreguntas) {
        Random random = new Random();
        String[] preguntasSeleccionadas = new String[numPreguntas];
        boolean[] seleccionadas = new boolean[preguntasFiltradas.length];

        int count = 0;
        while (count < numPreguntas) {
            int indiceAleatorio = random.nextInt(preguntasFiltradas.length);

            if (!seleccionadas[indiceAleatorio]) {
                preguntasSeleccionadas[count++] = preguntasFiltradas[indiceAleatorio];
                seleccionadas[indiceAleatorio] = true;
            }
        }

        return preguntasSeleccionadas;
    }
    }
}
