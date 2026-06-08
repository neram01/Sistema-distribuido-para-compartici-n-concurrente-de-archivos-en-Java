package mensajes;

import java.io.IOException;

import cliente.OyenteServidor;
import servidor.OyenteCliente;

public class MensajeEmitirFichero extends Mensaje {
	
	private int idFicheroPedirFichero;
	private int idSolicitante;

	public MensajeEmitirFichero(int _idFicheroPedirFichero, int _idSolicitante) {
		super(MENSAJE_EMITIR_FICHERO);
		this.idFicheroPedirFichero = _idFicheroPedirFichero;
		this.idSolicitante = _idSolicitante;
	}

	@Override
	public void procesar(OyenteServidor os) throws IOException, InterruptedException {
		os.setIdFicheroSolicitado(idFicheroPedirFichero);
		os.setIdSolicitante(idSolicitante);
		os.MensajeEmitirFichero();
	}

	@Override
	public void procesar(OyenteCliente oc) { }

}
