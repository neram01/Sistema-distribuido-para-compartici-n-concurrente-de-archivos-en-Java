package cliente;

import mensajes.BufferMensajes;
import mensajes.Mensaje;
import mensajes.PeticionMensaje;

public class ProcesadorPeticionesCliente extends Thread {

	private BufferMensajes buffer;

	public ProcesadorPeticionesCliente(BufferMensajes buffer) {
		this.buffer = buffer;
	}
	
	@Override
	public void run() {
		
		while(true) {
			
			try {
				
				PeticionMensaje peticion = buffer.extraer();
				
				Mensaje msg = peticion.getMensaje();
				OyenteServidor os = peticion.getOS();
								
				msg.procesar(os);

				if (msg.getTipo() == Mensaje.MENSAJE_CONFIRMACION_DESCONEXION) {
					os.cerrarConexion();
					break;
				}
			}
			
			catch(Exception e) {
				System.err.println("Error enviando mensaje al servidor");
				e.printStackTrace();
			}
		}	

	}
	
}
