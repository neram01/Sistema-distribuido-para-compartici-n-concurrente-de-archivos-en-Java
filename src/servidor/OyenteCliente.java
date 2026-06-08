package servidor;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import cliente.Cliente;
import mensajes.*;
import modelo.tFichero;
import modelo.tUsuario;

public class OyenteCliente extends Thread {
	
	private Socket s;
	private ObjectOutputStream fout;
	private ObjectInputStream fin;
	
	private int idFicheroPedirFichero;
	
	private tUsuario usuarioVinculado;
	
	private int puertoEmisor;
	
	private List<tFichero> listaFicherosUsuario;
	private int idClienteReceptor;
	
	private GestorServidor gestor;
	private BufferMensajes buffer;
	private int idFicheroSolicitado;	

	public OyenteCliente(Socket _s, GestorServidor _gestor, BufferMensajes _buffer) {
		this.s = _s;
		this.gestor = _gestor;
		this.buffer = _buffer;
		
		// Establecemos canales de entrada y salida mediante el socket que se nos ha otorgado
		try {
			fout = new ObjectOutputStream(s.getOutputStream());
			fin = new ObjectInputStream(s.getInputStream());
		} catch (IOException e) {
			System.out.println("Cliente desconectado inesperadamente");
		    return;
		}
	}

	@Override
	public void run() {
		
		try {
			
			while(true) {
				
				Mensaje msj = (Mensaje) fin.readObject();
				
				if(msj == null) break;
				
				PeticionMensaje peticion = new PeticionMensaje(msj, this);
				this.buffer.insertar(peticion);
			}
					
		} catch (EOFException e) {
		    System.out.println("Cliente desconectado limpiamente");

		} catch (IOException | ClassNotFoundException e) {
		    System.out.println(e.getMessage());
		    
		} catch (InterruptedException e) {
			e.printStackTrace();
		
		} finally {
		    try {
		        if (s != null && !s.isClosed())
		            s.close();
		    } catch (IOException e) {
		        e.printStackTrace();
		    }
		}

		
	}	

	public void enviarMensaje(Mensaje msg) {
				
		try {
			this.fout.writeObject(msg);
			this.fout.flush();
		} catch (IOException e) {
			System.err.println("Error enviando mensaje al servidor");
			System.err.println("Mensaje: " + msg);
			//e.printStackTrace();
		}
	}


	public void conectarUsuario(tUsuario usuario) throws InterruptedException {		
		
		this.gestor.conectarUsuario(usuario, usuario.getListaFicheros(), this);
		
		this.listaFicherosUsuario = usuario.getListaFicheros();
		this.usuarioVinculado = usuario;
		
	}
	
	public void actualizarFicheros(List<tFichero> _ficheros) throws InterruptedException {
		
		// Registramos los ficheros nuevos
		this.gestor.registrarFicheros(usuarioVinculado.getId(), _ficheros, usuarioVinculado);
		
		// Actualizamos la lista de ficheros del usuario vinculado a este oyente
		this.usuarioVinculado.setListaFicheros(_ficheros);
		
		// Le mandamos al cliente la lista de ficheros actualizada
		this.enviarMensaje(new MensajeConfirmacionActualizarFicheros(_ficheros));
		
	}

	public void setIdPedirFichero(int id_fichero) {
		this.idFicheroPedirFichero = id_fichero;		
	}
	
	public void setIdFicheroSolicitado(int id_fichero) {
		this.idFicheroSolicitado = id_fichero;
	}
	
	public void setPuertoEmisor(int _puertoEmisor) {
		this.puertoEmisor = _puertoEmisor;
	}
	
	public void setIdClienteReceptor(int _idClienteReceptor) {
		this.idClienteReceptor = _idClienteReceptor;
	}
	
	public Map<Integer, tFichero> getTablaFicheros() throws InterruptedException {
		return this.gestor.getTablaFicheros();
	}
	
	public int getIdFicheroPedirFichero() {
		return idFicheroPedirFichero;
	}
	
	public tUsuario getUsuarioVinculado() {
		return this.usuarioVinculado;
	}

	public List<tFichero> getListaFicherosUsuario(){
		return this.listaFicherosUsuario;
	}
	
	public Integer getIdClienteReceptor() {
		return idClienteReceptor;
	}
	
	public int getPuertoEmisor() {
		return this.puertoEmisor;
	}
	
	public void eliminarUsuario(tUsuario usuario) throws InterruptedException {		
		this.gestor.eliminarUsuario(usuario.getId());		
	}
	
	// Mensajes
	public void MensajeConexion() {
		
		int idNuevo = usuarioVinculado.getId();
		
        System.out.println( "Usuario "+ usuarioVinculado.getNombre() + "_" + idNuevo + " conectado correctamente");

        enviarMensaje( new MensajeConfirmacionConexion(idNuevo, listaFicherosUsuario));
	}
	
	public void MensajePedirFichero() throws InterruptedException {	
		
		System.out.println("Fichero " + idFicheroPedirFichero + " solicitado.");
		
 	    int idPropietario = gestor.getFichero(idFicheroPedirFichero).getIdPropietario();
 	    OyenteCliente ocPropietario = gestor.getConexionUsuario(idPropietario);
 	    
 	    ocPropietario.enviarMensaje(new MensajeEmitirFichero(idFicheroPedirFichero, usuarioVinculado.getId())); 
 	    
	}
	
	public void MensajePrepararClienteServidor() throws InterruptedException {
		OyenteCliente ocReceptor = gestor.getConexionUsuario(idClienteReceptor);
 	    ocReceptor.enviarMensaje(new MensajePrepararServidorCliente(puertoEmisor, this.gestor.getFichero(this.idFicheroSolicitado).getNombre()));
	}
	
	public void MensajeListaInfo() throws InterruptedException {
		enviarMensaje(new MensajeConfirmacionLista(gestor.getTablaFicheros()));
	}
	
	public void MensajeDesconexion() {
		enviarMensaje(new MensajeConfirmacionDesconexion());
	}
	

}
