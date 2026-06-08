package mensajes;

import cliente.OyenteServidor;
import servidor.OyenteCliente;

public class MensajeConfirmacionDesconexion extends Mensaje {

	public MensajeConfirmacionDesconexion() {
		super(MENSAJE_CONFIRMACION_DESCONEXION);
	}

	@Override
	public void procesar(OyenteServidor os) throws InterruptedException {
		os.desconectarUsuario();
	}

	@Override
	public void procesar(OyenteCliente oc) { }

}
