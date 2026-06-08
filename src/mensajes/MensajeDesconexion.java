package mensajes;

import java.util.List;

import cliente.OyenteServidor;
import modelo.tFichero;
import modelo.tUsuario;
import servidor.OyenteCliente;

public class MensajeDesconexion extends Mensaje {
	
	private tUsuario usuario;

	public MensajeDesconexion(String _id, String _host, int _puerto, List<tFichero> _listaFicheros) {
		super(Mensaje.MENSAJE_DESCONEXION);
		this.usuario = new tUsuario(_id, _host, _puerto, _listaFicheros);
	}

	@Override
	public void procesar(OyenteServidor os) { }

	@Override
	public void procesar(OyenteCliente oc) throws InterruptedException {		
		oc.eliminarUsuario(usuario);	
		oc.MensajeDesconexion();
	}

}
