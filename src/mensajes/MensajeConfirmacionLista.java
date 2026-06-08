package mensajes;
import java.util.HashMap;
import java.util.Map;

import cliente.OyenteServidor;
import modelo.tFichero;
import servidor.OyenteCliente;

public class MensajeConfirmacionLista extends Mensaje {
	
	private Map<Integer, tFichero> ficheros = new HashMap<>(); // id_fichero, id_usuario
	
	public MensajeConfirmacionLista(Map<Integer, tFichero> tablaFicheros) {
		super(MENSAJE_CONFIRMACION_LISTA);
		this.ficheros = tablaFicheros;
	}

	@Override
	public void procesar(OyenteServidor os) {
		os.setTablaFicheros(ficheros);
		os.MensajeConfirmacionLista();
	}

	@Override
	public void procesar(OyenteCliente oc) {}

}
