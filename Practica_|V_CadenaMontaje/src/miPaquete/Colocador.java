package miPaquete;

import java.util.Random; // Para generar números aleatorios

/*
 * COLOCADOR = PRODUCTOR
 * Es un hilo. Pone 20 productos de tipo aleatorio (1, 2 o 3) en la cadena,
 * uno cada 0-250 ms.
 * Implementa Runnable (y no extends Thread) porque lo vamos a lanzar con
 * ExecutorService, igual que en el ejemplo TIC_TAC del profe.
 */
public class Colocador implements Runnable {

	// ===== PROPIEDADES =====

	// Número de productos que tiene que colocar (20 según el enunciado)
	private static final int INTERACCIONES = 20;

	// La cadena compartida. Es el MISMO objeto que tienen los empaquetadores.
	private CadenaMontaje cadena;

	// Generador de números aleatorios
	private Random rd = new Random();

	// ===== CONSTRUCTOR =====

	// Recibe la cadena compartida desde Principal
	public Colocador(CadenaMontaje cadena) {
		this.cadena = cadena;
	}

	// ===== RUN: lo que hace el hilo =====

	@Override
	public void run() {
		// Repetimos 20 veces
		for (int i = 0; i < INTERACCIONES; i++) {
			try {
				// Espera un tiempo aleatorio entre 0 y 250 ms.
				// nextInt(0, 251): el 251 no está incluido, así que da de 0 a 250.
				Thread.sleep(rd.nextInt(0, 251));
			} catch (InterruptedException e) {
				// Si interrumpen al hilo, dejamos de colocar
				break;
			}
			// Elegimos un tipo aleatorio: 1, 2 o 3 (el 4 no está incluido)
			int tipo = rd.nextInt(1, 4);
			// Lo ponemos en la cadena. Si está llena, colocar() se queda esperando.
			cadena.colocar(tipo);
		}
		// Ya hemos colocado los 20: avisamos para que los empaquetadores
		// sepan que no van a llegar más productos
		cadena.terminarProduccion();
	}
}