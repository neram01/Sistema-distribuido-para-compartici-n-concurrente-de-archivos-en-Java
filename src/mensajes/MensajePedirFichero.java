package mensajes;

import cliente.OyenteServidor;
import servidor.OyenteCliente;

public class MensajePedirFichero extends Mensaje {
	
	int id_fichero;

	public MensajePedirFichero(int _id_fichero) {
		super(MENSAJE_PEDIR_FICHERO);
		this.id_fichero = _id_fichero;
	}

	@Override
	public void procesar(OyenteServidor os) { }

	@Override
	public void procesar(OyenteCliente oc) throws InterruptedException {
		oc.setIdPedirFichero(id_fichero);
		oc.MensajePedirFichero();
	}

}
