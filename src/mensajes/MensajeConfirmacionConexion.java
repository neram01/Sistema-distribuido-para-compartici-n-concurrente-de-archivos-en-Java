package mensajes;

import java.util.List;

import cliente.OyenteServidor;
import modelo.tFichero;
import servidor.OyenteCliente;

public class MensajeConfirmacionConexion extends Mensaje {
	
	private int idAsignado;
	private List<tFichero> listaFicheros;

	public MensajeConfirmacionConexion(int _idAsignado, List<tFichero> listaFicheros) {
		super(MENSAJE_CONFIRMACION_CONEXION);
		this.idAsignado = _idAsignado;
		this.listaFicheros = listaFicheros;
	}

	@Override
	public void procesar(OyenteServidor os ) throws InterruptedException {
		os.setId(this.idAsignado);
		os.actualizarListaFicheros(this.listaFicheros);
		os.MensajeConfirmacionConexion();
	}

	@Override
	public void procesar(OyenteCliente oc) { }

}
