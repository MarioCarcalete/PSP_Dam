package Classe23;

public class Cola {
	
	private int numero;
	
	private boolean disponible = false; // inicialmente cola vacia
	
	public synchronized int get() {
		if(disponible) {
    		disponible = false; //se pone cola vacía    
    		notify();
			return numero;    // se devuelve
		}else {
			return -1;
		}
	}
	
	
	public synchronized void put(int valor) {
		while(disponible) {
			try {
				wait();
				
			}catch(InterruptedException e) {
				
			}
		}
		numero = valor; // coloca valor en la cola
		disponible = true; // disponible para consumir, cola llena
		//visualizar error 
		notify();
	}

}
