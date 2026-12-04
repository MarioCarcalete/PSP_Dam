package Ejercicio1Socket;

import java.io.*;
import java.net.*;

public class Ej1Server {
    public static void main(String[] args) throws IOException {

        //Puerto de la aplicación
        int numeroPuerto = 6002;

        //Socket para que se conecte un Cliente
        ServerSocket servidor = new ServerSocket(numeroPuerto);

        System.out.println("Esperando al Cliente......");
        Socket cliente = servidor.accept();

        //Flujo de Entrada
        DataInputStream flujoEntrada = new DataInputStream(cliente.getInputStream());

        //Flujo de Salida
        DataOutputStream flujoSalida = new DataOutputStream(cliente.getOutputStream());

        //Leo el texto del cliente
        String texto = flujoEntrada.readUTF();
        System.out.println("El cliente envia : " + texto);

        //Convierto a mayúsculas y devuelvo
        String mayusculas = texto.toUpperCase();
        flujoSalida.writeUTF(mayusculas);
        flujoSalida.flush();

        // CERRAR STREAMS Y SOCKETS
        flujoEntrada.close();
        flujoSalida.close();
        cliente.close();
        servidor.close();

        System.out.println("Servidor cerrado.");
    }
}   