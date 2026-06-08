package mensajes;

import java.util.List;

import cliente.OyenteServidor;
import modelo.tFichero;
import modelo.tUsuario;
import servidor.OyenteCliente;

public class MensajeConexion extends Mensaje {
	
	private tUsuario usuario;

	public MensajeConexion(String _id, String _host, int _puerto, List<tFichero> _listaFicheros) {
		super(MENSAJE_CONEXION);
		this.usuario = new tUsuario(_id, _host, _puerto, _listaFicheros);
	}

	@Override
	public void procesar(OyenteServidor os) {}

	@Override
	public void procesar(OyenteCliente oc) throws InterruptedException {
		oc.conectarUsuario(usuario);
		oc.MensajeConexion();
	}

}
