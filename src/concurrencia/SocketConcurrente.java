package concurrencia;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class SocketConcurrente {

	private final Socket s;
	private final ObjectInputStream in;
	private final ObjectOutputStream out;
	private final ControllerLectoresEscritores controller;
	
	public SocketConcurrente(Socket _s, ControllerLectoresEscritores _controller) throws IOException {
		this.s = _s;
		this.controller = _controller;
		this.out = new ObjectOutputStream(s.getOutputStream());
		this.in = new ObjectInputStream(s.getInputStream());
	}
	
	// Leer (solo un hilo lee por lo que no necesita sincronizacion
	public Object leerObjeto() throws ClassNotFoundException, IOException {
		return in.readObject();
	}
	
	// Escribir
	public void escribirObjeto(Object obj) throws InterruptedException, IOException {
		
		controller.empezarEscribir();
		
		try {
			out.writeObject(obj);
			out.flush();
		}
		finally {
			controller.terminarEscribir();
		}	
	}
	
	public void cerrar() {
		try {
			in.close();
		}
		catch (Exception e) {}
		try {
			out.close();
		}
		catch (Exception e) {}
		try {
			s.close();
		}
		catch (Exception e) {}
	}
}
