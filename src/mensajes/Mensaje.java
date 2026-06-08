package mensajes;
import java.io.IOException;
import java.io.Serializable;

import cliente.OyenteServidor;
import servidor.OyenteCliente;

public abstract class Mensaje implements Serializable {
	
	public static final int MENSAJE_CONEXION = 10;
	public static final int MENSAJE_CONFIRMACION_CONEXION = 110;
	public static final int MENSAJE_LISTA_INFO = 20;
	public static final int MENSAJE_CONFIRMACION_LISTA = 120;
	public static final int MENSAJE_PEDIR_FICHERO = 30;
	public static final int MENSAJE_EMITIR_FICHERO= 40;
	public static final int MENSAJE_PREPARAR_CLIENTE_SERVIDOR = 140;
	public static final int MENSAJE_PREPARAR_SERVIDOR_CLIENTE = 130;
	public static final int MENSAJE_DESCONEXION = 50;
	public static final int MENSAJE_CONFIRMACION_DESCONEXION = 150;
	public static final int MENSAJE_ACTUALIZAR_FICHEROS = 60;
	public static final int MENSAJE_CONFIRMACION_ACTUALIZAR_FICHEROS = 160;
	
	private int tipo;
	
	protected Mensaje(int _tipo) {
		this.tipo = _tipo;
	}
	
	public abstract void procesar(OyenteServidor os) throws IOException, InterruptedException;
	
	public abstract void procesar(OyenteCliente oc) throws InterruptedException;
	
	public int getTipo() {
		return this.tipo;
	}

}
