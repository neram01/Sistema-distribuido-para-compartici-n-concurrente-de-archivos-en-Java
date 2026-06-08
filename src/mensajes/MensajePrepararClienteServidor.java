package mensajes;

import cliente.OyenteServidor;
import servidor.OyenteCliente;

public class MensajePrepararClienteServidor extends Mensaje {
	
	private int puertoEmisor;
	private int idSolicitante;
	private int idFicheroSolicitado;
	
	public MensajePrepararClienteServidor(int _puertoEmisor, int _idSolicitante, int _idFicheroSolicitado) {
		super(MENSAJE_PREPARAR_CLIENTE_SERVIDOR);
		this.puertoEmisor = _puertoEmisor;
		this.idSolicitante = _idSolicitante;
		this.idFicheroSolicitado = _idFicheroSolicitado;
	}

	@Override
	public void procesar(OyenteServidor os) { }

	@Override
	public void procesar(OyenteCliente oc) throws InterruptedException {
		oc.setPuertoEmisor(puertoEmisor);
		oc.setIdFicheroSolicitado(idFicheroSolicitado);
		oc.setIdClienteReceptor(idSolicitante);
		oc.MensajePrepararClienteServidor();
	}

}
