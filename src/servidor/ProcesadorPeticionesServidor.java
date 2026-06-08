package servidor;

import mensajes.*;

//ProcesadorPeticiones desacopla recepción y procesamiento

public class ProcesadorPeticionesServidor extends Thread {

	private BufferMensajes buffer;

	public ProcesadorPeticionesServidor(BufferMensajes buffer) {
		this.buffer = buffer;
	}

	@Override
	public void run() {
		 
		while (true) {
			 
	       try {
	    	   
	    	  // Consumimos las peticiones del buffer y dejamos que se procesen
	    	  PeticionMensaje peticion = buffer.extraer();
	
	    	  Mensaje msg = peticion.getMensaje();
	          OyenteCliente oc = peticion.getOC();
	
	          msg.procesar(oc);
	
	       } catch (Exception e) {
	    	    System.err.println("Error enviando mensaje al servidor");
				e.printStackTrace();
	       }
	   }
}
}
