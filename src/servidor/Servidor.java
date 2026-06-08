package servidor;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import mensajes.BufferMensajes;

public class Servidor {

	public static void main(String args[]) throws IOException, InterruptedException {
		
		System.out.println("Servidor iniciado !!!");
		
		// Inicializamos el server socket en el puerto que decidamos
		ServerSocket listen = new ServerSocket(99);
		
		GestorServidor gestor = new GestorServidor();		
		BufferMensajes buffer = new BufferMensajes(100);
		
		ProcesadorPeticionesServidor procesador = new ProcesadorPeticionesServidor(buffer);
		procesador.start();
		
		// Mientras este activo el proceso del servidor esperamos a peticiones de la red
		while (true) {
			
			// Creamos un socket para gestionar la peticion
			Socket s = listen.accept();
			
			// Generamos un hilo que se encargue de la comunicacion con el cliente 
			OyenteCliente oc = new OyenteCliente(s, gestor, buffer);
			gestor.añadirPrimeraConexion(oc);
			oc.start();
			
		}
				
	}
	
}
