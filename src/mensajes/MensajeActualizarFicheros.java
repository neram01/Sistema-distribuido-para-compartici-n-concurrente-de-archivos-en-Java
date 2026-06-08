package mensajes;

import java.io.IOException;
import java.util.List;

import cliente.OyenteServidor;
import modelo.tFichero;
import servidor.OyenteCliente;

public class MensajeActualizarFicheros extends Mensaje {
	
	private List<tFichero> listaFicheros;

	public MensajeActualizarFicheros(List<tFichero> _listaFicheros) {
		super(MENSAJE_ACTUALIZAR_FICHEROS);
		this.listaFicheros = _listaFicheros;
	}

	@Override
	public void procesar(OyenteServidor os) throws IOException {
	}

	@Override
	public void procesar(OyenteCliente oc) throws InterruptedException {
		oc.actualizarFicheros(listaFicheros);
	}

}
