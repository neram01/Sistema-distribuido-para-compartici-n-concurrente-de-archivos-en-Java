package mensajes;

import java.io.IOException;
import java.util.List;

import cliente.OyenteServidor;
import modelo.tFichero;
import servidor.OyenteCliente;

public class MensajeConfirmacionActualizarFicheros extends Mensaje {
	
	private List<tFichero> listaFicheros;

	public MensajeConfirmacionActualizarFicheros(List<tFichero> _ficheros) {
		super(MENSAJE_CONFIRMACION_ACTUALIZAR_FICHEROS);
		this.listaFicheros = _ficheros;
	}

	@Override
	public void procesar(OyenteServidor os) throws IOException, InterruptedException {
		os.actualizarListaFicheros(listaFicheros);
	}

	@Override
	public void procesar(OyenteCliente oc) throws InterruptedException {
	}

}
