package cliente;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;

import concurrencia.ControllerLESynchronized;
import concurrencia.ListaFicherosConcurrente;
import concurrencia.SocketConcurrente;
import mensajes.BufferMensajes;
import mensajes.Mensaje;
import mensajes.MensajeActualizarFicheros;
import mensajes.MensajePrepararClienteServidor;
import mensajes.PeticionMensaje;
import modelo.tFichero;

public class OyenteServidor extends Thread {

	private Cliente cliente;
	private SocketConcurrente sc;
	private Mensaje ini;

	private Map<Integer, tFichero> tablaFicheros = new HashMap<>(); // id_fichero, id_usuario
	private ListaFicherosConcurrente listaFicheros;
	private int idFicheroSolicitado;
	private int idSolicitante;

	private int puertoEmisor;
	private String nombreFicheroSolicitado;
	
	private BufferMensajes buffer;
	
	private volatile boolean seguir = true;

	public OyenteServidor(Cliente _cliente, Socket _s, Mensaje _inicio, BufferMensajes _buffer, ListaFicherosConcurrente _listaFicheros) throws IOException {
		this.cliente = _cliente;
		this.sc = new SocketConcurrente(_s, new ControllerLESynchronized());
		this.ini = _inicio;
		this.buffer = _buffer;
		this.listaFicheros = _listaFicheros;
	}

	@Override
	public void run() {

		try {
			
			sc.escribirObjeto(ini);

			while (seguir) {

				Mensaje msj = (Mensaje) sc.leerObjeto();

				if (msj == null)
					break;

				PeticionMensaje peticion = new PeticionMensaje(msj, this);
				this.buffer.insertar(peticion);
			}

		}

		catch (SocketException e) {
			if(seguir) System.out.println("Socket cerrado correctamente.");
		}

		catch (IOException | ClassNotFoundException e) {
			if(seguir) e.printStackTrace();		
		} 
		
		catch (InterruptedException e) {
			return;
		}
		finally {
			sc.cerrar();
			return;
		}

	}

	public void setId(int idAsignado) {
		this.cliente.setId(idAsignado);
	}

	public void actualizarListaFicheros(List<tFichero> _ficheros) throws InterruptedException {
		this.listaFicheros.reemplazarLista(_ficheros);
	}
	
	public void setNombreFicheroSolicitado(String _nombreFicheroSolicitado) {
		this.nombreFicheroSolicitado = _nombreFicheroSolicitado;
	}

	public void enviarMensaje(Mensaje msg) throws InterruptedException {
		try {
			sc.escribirObjeto(msg);
		} catch (IOException e) {
			System.err.println("Error enviando mensaje al servidor");
			System.err.println("Mensaje: " + msg);
			//e.printStackTrace();
		}
	}

	public void setTablaFicheros(Map<Integer, tFichero> _tablaFicheros) {
		this.tablaFicheros = _tablaFicheros;
	}

	public void setIdFicheroSolicitado(int _idFicheroSolicitado) {
		this.idFicheroSolicitado = _idFicheroSolicitado;
	}

	public void setIdSolicitante(int _idSolicitante) {
		this.idSolicitante = _idSolicitante;
	}

	public void desconectarUsuario() throws InterruptedException {
		this.cliente = null;
		this.listaFicheros.clear();
	}

	public void setPuertoServidor(int puerto) {
		this.puertoEmisor = puerto;
	}
	
	public void cerrarConexion() {
		seguir = false;
		try {		
			sc.cerrar();		
		}
		catch(Exception e) {}
		this.interrupt();
	}
	
	// Mensajes
	
	public void MensajeConfirmacionConexion() {
		System.out.println("Conectado al Servidor, id asignado: " + this.cliente.getId());
		System.out.println("Presiona 'h' para consultar los comandos disponibles");
	}
	
	public void MensajeConfirmacionLista() {
		
		if (tablaFicheros.isEmpty()) {
			System.out.println("No hay ficheros disponibles.");
			return;
		}

		System.out.println("-------------- Lista de ficheros --------------");

		for (Map.Entry<Integer, tFichero> entry : tablaFicheros.entrySet()) {
			int idFichero = entry.getKey();
			tFichero f = entry.getValue();

			System.out.println(
					"Fichero " + idFichero + ": " + f.getNombre() + "        Propietario: " + f.getPropietario());
		}

		System.out.println("------------------------------------------------");
	}

	public void MensajeEmitirFichero() throws IOException, InterruptedException {
		
		System.out.println("Usuario con id " + idSolicitante + " solicita el fichero de id "
				+ this.idFicheroSolicitado);
		
		ServerSocket serverSocket = new ServerSocket(0);

		int puertoAsignado = serverSocket.getLocalPort();
		System.out.println("Emisor creado en el puerto: " + puertoAsignado);

		tFichero fichero = this.listaFicheros.buscarPorIdFichero(this.idFicheroSolicitado);

		if (fichero == null) {
		    System.out.println("No existe el fichero solicitado");
		    return;
		}

		Emisor e = new Emisor(serverSocket, fichero);
		e.start();

		enviarMensaje(new MensajePrepararClienteServidor(puertoAsignado, idSolicitante, fichero.getId()));
	}
	
	public void MensajePrepararServidorCliente() throws UnknownHostException, IOException {
		System.out.println("Receptor creado en el puerto: " + this.puertoEmisor);
		// Creamos un receptor con la ip y el puerto que le pasemos
		Receptor r = new Receptor(cliente.getHost(), this.puertoEmisor, cliente.getRutaFicheros(), this.nombreFicheroSolicitado, this);
		r.start();
	}

	public void actualizarFicherosServidor(tFichero _fichero) throws InterruptedException {
		
		// Insertamos el fichero en la lista de ficheros
		this.listaFicheros.add(_fichero);
		
		// Mandamos la nueva lista de ficheros al servidor
		this.enviarMensaje(new MensajeActualizarFicheros(this.listaFicheros.copiarLista()));
		
	}
}
