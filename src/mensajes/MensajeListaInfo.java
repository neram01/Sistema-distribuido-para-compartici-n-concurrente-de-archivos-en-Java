package mensajes;

import cliente.OyenteServidor;
import servidor.OyenteCliente;

public class MensajeListaInfo extends Mensaje {

	public MensajeListaInfo() {
		super(MENSAJE_LISTA_INFO);
	}

	@Override
	public void procesar(OyenteServidor os) { }

	@Override
	public void procesar(OyenteCliente oc) throws InterruptedException {
		oc.MensajeListaInfo();		
	}

}
