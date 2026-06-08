package concurrencia;

import java.util.HashMap;
import java.util.Map;

public class TablaConcurrente<A, B> {
	
	// atributos final para no reasignar las tablas 
	
	private final Map<A, B> tabla;
	private final ControllerLectoresEscritores controller;
	
	public TablaConcurrente(ControllerLectoresEscritores _controller) {
		this.tabla = new HashMap<>();
		this.controller = _controller;
	}
	
	// Lector
	
	public B get(A key) throws InterruptedException {
		
		controller.empezarLeer();
		
		try {
			return tabla.get(key);
		}
		finally {
			controller.terminarLeer();
		}
	}
	
	public Map<A, B> copiarTabla() throws InterruptedException {
		
		controller.empezarLeer();
		
		try {
			return new HashMap<>(tabla);
		}
		finally {
			controller.terminarLeer();
		}
	}
	
	// Escritor
	
	public void put(A key, B valor) throws InterruptedException {
		
		controller.empezarEscribir();
		
		try {
			tabla.put(key, valor);
		}
		finally {
			controller.terminarEscribir();
		}
	}
	
	public B remove(A key) throws InterruptedException {
		
		controller.empezarEscribir();
		
		try {
			return tabla.remove(key);
		}
		
		finally {
			controller.terminarEscribir();
		}
	}

}
