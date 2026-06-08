package mensajes;

import java.io.IOException;
import java.net.UnknownHostException;

import cliente.OyenteServidor;
import servidor.OyenteCliente;

public class MensajePrepararServidorCliente extends Mensaje {
	
	private int puerto;
	private String nombreFichero;

	public MensajePrepararServidorCliente(int _puerto, String _nombreFichero) {
		super(MENSAJE_PREPARAR_SERVIDOR_CLIENTE);
		this.puerto = _puerto;
		this.nombreFichero = _nombreFichero;
	}

	@Override
	public void procesar(OyenteServidor os) throws UnknownHostException, IOException {
		os.setPuertoServidor(this.puerto);
		os.setNombreFicheroSolicitado(nombreFichero);
		os.MensajePrepararServidorCliente();
	}

	@Override
	public void procesar(OyenteCliente oc) { }

}
