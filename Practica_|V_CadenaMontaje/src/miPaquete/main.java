package miPaquete;

import java.util.concurrent.ExecutorService; // Gestor de hilos
import java.util.concurrent.Executors;       // Para crear el pool de hilos
import java.util.concurrent.TimeUnit;        // Unidades de tiempo (MINUTES...)

/*
 * PRINCIPAL: clase con el main.
 * Crea la cadena compartida y lanza los 4 robots con ExecutorService.
 * Al final muestra el resumen.
 */
public class main {

	public static void main(String[] args) throws InterruptedException {
		// Creamos UNA sola cadena. Se la pasamos a todos los robots,
		// así todos comparten el mismo objeto (el monitor).
		CadenaMontaje cadena = new CadenaMontaje();

		// Pool fijo de 4 hilos: 1 colocador + 3 empaquetadores.
		// Tienen que ser 4 porque los 4 robots trabajan a la vez.
		ExecutorService executor = Executors.newFixedThreadPool(4);

		// Lanzamos el colocador (submit = arrancar la tarea en un hilo del pool)
		executor.submit(new Colocador(cadena));

		// Lanzamos 3 empaquetadores, uno para cada tipo (1, 2 y 3)
		for (int tipo = 1; tipo <= 3; tipo++) {
			executor.submit(new Empaquetador(cadena, tipo));
		}

		// shutdown(): ya no se aceptan más tareas. OJO: no para los hilos,
		// solo indica que el pool se cerrará cuando terminen todos.
		executor.shutdown();

		// awaitTermination(): el main se queda esperando a que acaben los 4 hilos.
		// Devuelve true si acaban antes de 1 minuto y false si no.
		if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
			// Si no han acabado en 1 minuto, los paramos a la fuerza
			System.out.println("Los robots no han terminado a tiempo, se fuerza la parada");
			executor.shutdownNow();
		}

		// Cuando llegamos aquí ya han terminado todos los robots: mostramos el resumen
		System.out.println("\n========== RESUMEN ==========");
		System.out.println("Total productos colocados:    " + cadena.getTotalColocados());
		System.out.println("Total productos empaquetados: " + cadena.getTotalEmpaquetados());
		// Comprobamos que no se ha quedado ningún producto en la cadena
		System.out.println("¿Cadena vacía?: " + (cadena.estaVacia() ? "SÍ" : "NO"));
	}
}