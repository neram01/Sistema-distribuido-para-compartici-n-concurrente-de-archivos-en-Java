package mensajes;

import cliente.OyenteServidor;
import servidor.OyenteCliente;

public class PeticionMensaje {
	
	private Mensaje mensaje;
    private OyenteCliente oc;
    private OyenteServidor os;

    public PeticionMensaje(Mensaje mensaje, OyenteCliente _oc) {
        this.mensaje = mensaje;
        this.oc = _oc;
        this.os = null;
    }
    
    public PeticionMensaje(Mensaje _mensaje, OyenteServidor _os) {
    	this.mensaje = _mensaje;
    	this.os = _os;
    	this.oc = null;
    }

    public Mensaje getMensaje() {
        return mensaje;
    }

    public OyenteCliente getOC() {
        return oc;
    }
    
    public OyenteServidor getOS() {
    	return os;
    }

}
