package miPaquete; // Paquete donde están las 4 clases

import java.util.Arrays; // Para mostrar el array bonito: [1, 0, 3]

/*
 * CADENAMONTAJE = MONITOR (recurso compartido)
 * Es el objeto que comparten los 4 hilos (como la clase Cola del profe).
 * Todos sus métodos son synchronized: solo UN hilo puede estar dentro a la vez.
 * Así nunca dos robots tocan la cadena al mismo tiempo.
 */
public class CadenaMontaje {

	// ===== PROPIEDADES =====

	// Constante: un 0 en la cadena significa "hueco libre"
	private static final int LIBRE = 0;

	// La cadena tiene 3 huecos. Java los inicializa a 0, así que empieza vacía.
	// En cada hueco puede haber 0 (libre) o 1, 2, 3 (tipo de producto).
	private int[] posiciones = new int[3];

	// Contador de productos que ha puesto el ecolocador
	private int totalColocados = 0;

	// Contador de productos que han empaquetado entre todos los empaquetadores
	private int totalEmpaquetados = 0;

	// Se pone a true cuando el colocador termina sus 20 productos.
	// Sirve para que los empaquetadores sepan cuándo pararse.
	private boolean finProduccion = false;

	// ===== MÉTODO DEL PRODUCTOR =====

	// Lo llama el Colocador para poner un producto de un tipo en la cadena
	public synchronized void colocar(int tipo) {
		// Mientras la cadena esté llena, el colocador no puede poner nada
		// Se usa WHILE y no IF: al despertar hay que volver a comprobarlo,
		// porque puede que siga llena
		while (esCadenaLlena()) {
			try {
				System.out.println("     COLOCADOR esperando, cadena llena " + estado());
				// wait(): el hilo se duerme y SUELTA el monitor,
				// así los empaquetadores pueden entrar a retirar productos
				wait();
			} catch (InterruptedException e) {
				// Si interrumpen al hilo mientras espera, salimos del método
				Thread.currentThread().interrupt();
				return;
			}
		}
		// Si llegamos aquí es que hay al menos un hueco libre: lo buscamos
		int posicion = buscar(LIBRE);
		// Ponemos el producto en ese hueco
		posiciones[posicion] = tipo;
		// Sumamos uno al total de colocados
		totalColocados++;
		System.out.println("COLOCADOR pone producto tipo " + tipo + " en posición " + posicion
				+ " " + estado() + " - Total colocados: " + totalColocados);
		// notifyAll(): despierta a TODOS los hilos dormidos en wait().
		// Así el empaquetador de ese tipo se entera de que hay un producto nuevo.
		// Usamos notifyAll y no notify porque notify despierta a uno al azar
		// y podría despertar a un empaquetador de otro tipo.
		notifyAll();
	}

	// ===== MÉTODO DE LOS CONSUMIDORES =====

	// Lo llama cada Empaquetador para retirar un producto de SU tipo.
	// Devuelve el tipo retirado, o -1 si ya no hay nada más que hacer (fin).
	public synchronized int retirar(int tipo) {
		// Busca un producto de su tipo, ignorando los de otros tipos.
		// Comprobar no tarda nada (no hay sleep aquí).
		int posicion = buscar(tipo);
		// Mientras no haya ningún producto de mi tipo...
		while (posicion == -1) {
			// ...si además el colocador ya terminó, no va a llegar ninguno más:
			// devolvemos -1 para que el empaquetador se pare
			if (finProduccion) {
				return -1;
			}
			try {
				// Si no, nos dormimos hasta que el colocador ponga algo
				wait();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return -1;
			}
			// Al despertar volvemos a buscar un producto de mi tipo
			posicion = buscar(tipo);
		}
		try {
			// El enunciado dice que el robot tarda 100 ms en coger el producto
			Thread.sleep(100);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		// Quitamos el producto: el hueco vuelve a estar libre
		posiciones[posicion] = LIBRE;
		System.out.println("     EMPAQUETADOR " + tipo + " retira de la posición " + posicion
				+ " " + estado());
		// Despertamos a todos: el colocador puede estar esperando un hueco
		notifyAll();
		// Devolvemos el tipo (cualquier valor distinto de -1 significa "he cogido algo")
		return tipo;
	}

	// ===== OTROS MÉTODOS =====

	// Lo llama el empaquetador cuando termina de empaquetar.
	// Es synchronized para que dos empaquetadores no sumen a la vez y se pierda una suma.
	public synchronized void sumarEmpaquetado(int tipo) {
		totalEmpaquetados++;
		System.out.println("     EMPAQUETADOR " + tipo + " ha empaquetado su producto"
				+ " - Total empaquetados: " + totalEmpaquetados);
	}

	// Lo llama el colocador cuando ha terminado sus 20 productos
	public synchronized void terminarProduccion() {
		// Marcamos que ya no se van a poner más productos
		finProduccion = true;
		System.out.println("COLOCADOR ha terminado. Se retiran los productos que quedan " + estado());
		// Despertamos a todos: los empaquetadores que estaban esperando verán
		// finProduccion = true y, si no queda nada de su tipo, se pararán
		notifyAll();
	}

	// Devuelve true si la cadena está llena (no hay ningún 0)
	public synchronized boolean esCadenaLlena() {
		// Recorremos los 3 huecos
		for (int i = 0; i < posiciones.length; i++) {
			// Si encontramos un hueco libre, la cadena NO está llena
			if (posiciones[i] == LIBRE) {
				return false;
			}
		}
		// Si hemos recorrido todo sin encontrar un 0, está llena
		return true;
	}

	// Busca en la cadena el valor que le pasemos (0 = hueco libre, 1/2/3 = tipo).
	// Devuelve la posición donde lo encuentra, o -1 si no está.
	// Es private: solo se usa dentro de esta clase, desde métodos ya synchronized.
	private int buscar(int valor) {
		for (int i = 0; i < posiciones.length; i++) {
			if (posiciones[i] == valor) {
				return i;
			}
		}
		return -1;
	}

	// Devuelve la cadena como texto, por ejemplo "[1, 0, 3]", para los mensajes
	private String estado() {
		return Arrays.toString(posiciones);
	}

	// Devuelve true si no queda ningún producto en la cadena (se usa al final)
	public synchronized boolean estaVacia() {
		return buscar(1) == -1 && buscar(2) == -1 && buscar(3) == -1;
	}

	// Getters de los contadores, para mostrar el resumen al final
	public synchronized int getTotalColocados() {
		return totalColocados;
	}

	public synchronized int getTotalEmpaquetados() {
		return totalEmpaquetados;
	}
}