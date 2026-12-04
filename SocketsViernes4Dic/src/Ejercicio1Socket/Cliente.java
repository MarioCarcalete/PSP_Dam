package Ejercicio1Socket;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) throws Exception {
        String Host = "127.0.0.1";
        int Puerto = 6002;
        Scanner sc = new Scanner(System.in);

        System.out.println("Programa del Cliente Iniciado....");
        Socket Cliente = new Socket(Host, Puerto);

        //Flujo de Salida Al Servidor
        DataOutputStream flujoSalida = new DataOutputStream(Cliente.getOutputStream());

        //Flujo de Entrada del Servidor
        DataInputStream flujoEntrada = new DataInputStream(Cliente.getInputStream());

        //Pido el texto por consola y lo envio
        System.out.println("Dime un texto : ");
        String texto = sc.nextLine();

        flujoSalida.writeUTF(texto);
        flujoSalida.flush();

        //Recibo la respuesta y la pinto por pantalla
        System.out.println("El texto en mayusculas es : " + flujoEntrada.readUTF());

        // CERRAR STREAMS Y SOCKETS
        flujoEntrada.close();
        flujoSalida.close();
        Cliente.close();
    }
}   