package RepartoComida;

import java.util.Arrays;

/**
 * MONITOR: gestiona el armario (buffer de 5), la producción y el consumo.
 */
public class Restaurante {

	public static final int LIBRE = 0;
	public static final int HAMBURGUESA = 1;
	public static final int PIZZA = 2;

	// Armario de 5 huecos: 0=libre, 1=hamburguesa, 2=pizza
	private int[] posiciones = new int[5];

	// Contador global: cuántas comidas se han colocado
	private int totalColocados = 0;
	// Contador global: cuántas comidas se han repartido
	private int totalRepartidos = 0;

	// [repartidor 0-3][0=hamburguesa, 1=pizza] → cuántas repartió cada uno
	private int[][] repartidoPorRepartidor = new int[4][2];

	// true cuando ambos cocineros han terminado → los repartidores solo reparten lo
	// que quede
	private boolean fin = false;

	/**
	 * PRODUCTOR: un cocinero coloca una comida en el armario. Si el armario está
	 * lleno, espera (wait) hasta que haya hueco.
	 * 
	 * @param tipoComida HAMBURGUESA o PIZZA
	 */
	public synchronized void ponerComida(int tipoComida) {
		while (esArmarioLleno()) {
			try {
				wait();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}
		int pos = buscar(LIBRE);
		posiciones[pos] = tipoComida;
		totalColocados++;
		System.out.println("Cocinero coloca " + nombreTipo(tipoComida) + " en pos " + pos + " " + estado());
		notifyAll(); // despierta a repartidores que puedan estar esperando
	}

	/**
	 * CONSUMIDOR: un repartidor coge una comida del armario. Prioridad: primero
	 * hamburguesa, luego pizza. Si está vacío y fin=true → devuelve -1 (el
	 * repartidor se para). Si está vacío y fin=false → espera (wait).
	 * 
	 * @param idRepartidor 0-3, para contabilizar
	 * @return tipo de comida cogida, o -1 si se acabó todo
	 */
	public synchronized int retirar(int idRepartidor) {
		int pos = buscar(HAMBURGUESA);
		if (pos == -1)
			pos = buscar(PIZZA);

		while (pos == -1) {
			if (fin)
				return -1; // no viene más, se para
			try {
				wait();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return -1;
			}
			pos = buscar(HAMBURGUESA);
			if (pos == -1)
				pos = buscar(PIZZA);
		}

		int tipo = posiciones[pos];
		posiciones[pos] = LIBRE;
		totalRepartidos++;
		repartidoPorRepartidor[idRepartidor][(tipo == HAMBURGUESA) ? 0 : 1]++;

		System.out.println(
				"Repartidor " + idRepartidor + " retira " + nombreTipo(tipo) + " de pos " + pos + " " + estado());
		notifyAll(); // despierta a cocineros que puedan estar esperando hueco
		return tipo;
	}

	/**
	 * Lo llama cada cocinero al terminar sus 15 comidas. Pone fin=true y despierta
	 * a los repartidores para que repartan lo que quede y se paren.
	 */
	public synchronized void terminarProduccion() {
		fin = true;
		System.out.println("Cocinero terminado. Queda: " + estado());
		notifyAll();
	}

	// --- Auxiliares (solo se llaman desde métodos synchronized, por eso son
	// private) ---

	/** ¿El armario está lleno? (ningún hueco LIBRE) */
	private boolean esArmarioLleno() {
		for (int i = 0; i < 5; i++)
			if (posiciones[i] == LIBRE)
				return false;
		return true;
	}

	/** Devuelve la primera posición con el valor dado, o -1 si no existe */
	private int buscar(int valor) {
		for (int i = 0; i < 5; i++)
			if (posiciones[i] == valor)
				return i;
		return -1;
	}

	/** ¿No hay ninguna comida en el armario? */
	private boolean estaVacia() {
		return buscar(HAMBURGUESA) == -1 && buscar(PIZZA) == -1;
	}

	/** Convierte 1→"Hamburguesa", 2→"Pizza" para los logs */
	private String nombreTipo(int tipo) {
		return tipo == HAMBURGUESA ? "Hamburguesa" : "Pizza";
	}

	/** String del estado del armario para los logs */
	private String estado() {
		return Arrays.toString(posiciones);
	}

	// --- Getters para Main imprimir resultados ---

	public synchronized int getTotalColocados() {
		return totalColocados;
	}

	public synchronized int getTotalRepartidos() {
		return totalRepartidos;
	}

	/** Imprime cuántas hamburguesas y pizzas repartió cada repartidor */
    public synchronized void imprimirResultados() {
        System.out.println("\n===== RESULTADOS =====");
        for (int i = 0; i < 4; i++) {
            System.out.println("Repartidor " + i + ": "
                    + repartidoPorRepartidor[i][0] + " hamburguesas, "
                    + repartidoPorRepartidor[i][1] + " pizzas");
        System.out.println("Total colocados: " + totalColocados
                + " | Total repartidos: " + totalRepartidos);
    }
    }
    
}

/*
 * sleep fuera del monitor → va en Cocinero y Repartidor retirar(idRepartidor) →
 * prioridad hamburguesa, luego pizza totalRepartidos++ dentro de retirar
 * int[4][2] para contar por repartidor y tipo Borrar campos basura, usar
 * constantes HAMBURGUESA=1, PIZZA=2 buscar/esArmarioLleno → private estaVacia()
 * sin números mágicos
 */
*/