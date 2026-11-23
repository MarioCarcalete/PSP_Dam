package Practica_MultiHilo3;   // paquete de la práctica

import java.util.concurrent.ExecutionException;   // excepción si una barca falla al ejecutarse
import java.util.concurrent.ExecutorService;      // gestor del pool de hilos
import java.util.concurrent.Executors;            // fábrica para crear el pool
import java.util.concurrent.Future;               // "resguardo" para esperar a que acabe una tarea
import java.util.concurrent.TimeUnit;             // unidades de tiempo para awaitTermination

public class main_Principal {

    public static void main(String[] args) {

        // ---------- PASO 1: crear los objetos ----------

        // Una sola playa, COMPARTIDA por todas las barcas (mismo semáforo y mismos náufragos)
        PLAYA pl = new PLAYA();

        // Guardamos los náufragos iniciales para poder comprobar al final que la cuenta cuadra
        int naufragosIniciales = pl.getNaufragos();

        // El contador que mide los segundos que dura el rescate
        Contador c1 = new Contador();

        // Las dos barcas, las dos reciben la MISMA playa
        Barca b1 = new Barca("B1", pl);
        Barca b2 = new Barca("B2", pl);

        // ---------- PASO 2: crear el ExecutorService ----------

        // Pool fijo de 3 hilos: 2 barcas + 1 contador.
        // Si fuera más pequeño, algún hilo tendría que esperar a que otro acabase para arrancar.
        ExecutorService executor = Executors.newFixedThreadPool(3);

        // ---------- PASO 3: lanzar los hilos ----------

        // El contador con execute(): no necesitamos esperar a que acabe por sí solo
        executor.execute(c1);

        // Las barcas con submit(): nos devuelve un Future para poder esperarlas después
        Future<?> f1 = executor.submit(b1);
        Future<?> f2 = executor.submit(b2);

        // ---------- PASO 4: esperar a que terminen las barcas ----------

        try {
            f1.get();   // se queda aquí bloqueado hasta que la barca 1 termine
            f2.get();   // y después hasta que la barca 2 termine
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();   // si algo falla, mostramos el error
        }

        // ---------- PASO 5: parar el contador y cerrar el pool ----------

        // Las barcas han acabado: le decimos al contador que deje de contar
        c1.parar();

        // Cerramos el pool: no admite tareas nuevas y, si no se hace, el programa nunca termina
        executor.shutdown();

        // Esperamos (máximo 5 s) a que el contador termine su último sleep y escriba
        // "Contador parado". Así sale ANTES del informe y no mezclado con él.
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // ---------- PASO 6: informe final ----------

        int total = b1.getRescatados() + b2.getRescatados();   // suma de lo rescatado por las dos barcas

        System.out.println();
        System.out.println("========== INFORME FINAL ==========");
        System.out.println(b1.getNombre() + " rescató " + b1.getRescatados() + " náufragos");
        System.out.println(b2.getNombre() + " rescató " + b2.getRescatados() + " náufragos");
        System.out.println("Total rescatados: " + total + " de " + naufragosIniciales);
        System.out.println("Quedan en la isla: " + pl.getNaufragos());
        System.out.println("Duración del rescate: " + c1.getSegundos() + " segundos");

        // Comprobación: lo rescatado + lo que queda debe ser igual a los náufragos iniciales
        if (total + pl.getNaufragos() == naufragosIniciales) {
            System.out.println("Comprobación correcta: la cuenta cuadra.");
        } else {
            System.out.println("¡Error! La cuenta no cuadra.");
        }
    }
}