package miPaquete;

import java.util.Random; // Para el tiempo aleatorio de empaquetado

/*
 * EMPAQUETADOR = CONSUMIDOR
 * Es un hilo. Cada empaquetador solo coge productos de SU tipo (1, 2 o 3).
 * Hay 3 objetos de esta clase, uno por tipo.
 */
public class Empaquetador implements Runnable {

	// ===== PROPIEDADES =====

	// La cadena compartida (la misma que usa el colocador)
	private CadenaMontaje cadena;

	// El tipo de producto en el que está especializado este robot
	private int tipo;

	// Generador de números aleatorios
	private Random rd = new Random();

	// ===== CONSTRUCTOR =====

	// Recibe la cadena compartida y su tipo (1, 2 o 3)
	public Empaquetador(CadenaMontaje cadena, int tipo) {
		this.cadena = cadena;
		this.tipo = tipo;
	}

	// ===== RUN: lo que hace el hilo =====

	@Override
	public void run() {
		// Intenta retirar un producto de su tipo.
		// - Si no hay, retirar() le hace esperar dentro del monitor.
		// - Si devuelve -1, el colocador ha terminado y no queda nada de su tipo:
		//   salimos del bucle y el hilo termina.
		while (cadena.retirar(tipo) != -1) {
			try {
				// Ha cogido un producto: tarda entre 0 y 500 ms en empaquetarlo.
				// Este sleep está FUERA del monitor, así los demás robots
				// pueden seguir usando la cadena mientras tanto.
				Thread.sleep(rd.nextInt(0, 501));
			} catch (InterruptedException e) {
				break;
			}
			// Producto empaquetado: sumamos uno al total
			cadena.sumarEmpaquetado(tipo);
		}
		// Al salir del bucle el hilo termina
		System.out.println("     EMPAQUETADOR " + tipo + " se para");
	}
}