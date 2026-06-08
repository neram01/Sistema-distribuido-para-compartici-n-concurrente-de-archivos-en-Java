package servidor;

import java.util.List;
import java.util.Map;

import concurrencia.ControllerLELock;
import concurrencia.ControllerLESemaforo;
import concurrencia.ControllerLESynchronized;
import concurrencia.EnteroConcurrente;
import concurrencia.TablaConcurrente;
import modelo.tFichero;
import modelo.tUsuario;

//GestorServidorMonitor protege acceso concurrente mediante modelo lectores-escritores

public class GestorServidor {

	private TablaConcurrente<Integer, tUsuario> tablaUsuarios;
	private TablaConcurrente<Integer, tFichero> tablaFicheros;
	private TablaConcurrente<Integer, OyenteCliente> tablaConexiones;

	private EnteroConcurrente numUsuarios;
	private EnteroConcurrente numFicheros;

	public GestorServidor() {

		this.tablaUsuarios = new TablaConcurrente<>(new ControllerLESynchronized());
		this.tablaFicheros = new TablaConcurrente<>(new ControllerLESemaforo());
		this.tablaConexiones = new TablaConcurrente<>(new ControllerLELock());

		this.numUsuarios = new EnteroConcurrente(0);
		this.numFicheros = new EnteroConcurrente(0);

	}

	// Escritor
	public void conectarUsuario(tUsuario usuario, List<tFichero> listaFicheros, OyenteCliente oc)
			throws InterruptedException {

		// leer numero de usuarios
		int id = this.numUsuarios.getValor();

		usuario.setId(id);

		// actualizar numero de usuarios
		this.numUsuarios.incrementar();

		// añadir usuario
		this.tablaUsuarios.put(id, usuario);

		// añadir conexion
		this.tablaConexiones.put(id, oc);

		// registrar ficheros del nuevo usuario
		registrarFicheros(id, usuario.getListaFicheros(), usuario);

	}

	// Escritor
	public void registrarFicheros(int id, List<tFichero> listaFicheros, tUsuario usuario) throws InterruptedException {

		if (listaFicheros == null || listaFicheros.isEmpty())
			return;

		for (tFichero f : listaFicheros) {

			// Si el fichero aun no tiene el id asignado (no ha sido registrado por el servidor)
			if (!f.tieneIdAsignado()) {

				// leer numFicheros
				int idFichero = (Integer) numFicheros.getValor();

				// añadir fichero
				this.tablaFicheros.put(idFichero, f);

				// actualizar numFicheros
				numFicheros.incrementar();

				// Actualizamos los atributos del fichero
				f.setId(idFichero);
				f.setPropietario(usuario.getNombre() + "_" + usuario.getId());
				f.setIdPropietario(usuario.getId());

			}

		}
	}

	// Lector
	public tFichero getFichero(Integer idFichero) throws InterruptedException {
		return tablaFicheros.get(idFichero);
	}

	// Lector
	public OyenteCliente getConexionUsuario(int idUsuario) throws InterruptedException {
		return this.tablaConexiones.get(idUsuario);
	}

	// Lector
	public tUsuario getUsuario(int idUsuario) throws InterruptedException {
		return this.tablaUsuarios.get(idUsuario);
	}

	// Lector
	public Map<Integer, tFichero> getTablaFicheros() throws InterruptedException {
		return tablaFicheros.copiarTabla();
	}

	// Escritor
	public void añadirPrimeraConexion(OyenteCliente nuevaConexion) throws InterruptedException {

		int id = this.numUsuarios.getValor();

		this.tablaConexiones.put(id, nuevaConexion);
	}

	// Escritor
	public void actualizarUsuario(Integer id, tUsuario nuevoUsuario) throws InterruptedException {
		this.tablaUsuarios.put(id, nuevoUsuario);
	}

	// Escritor
	public void actualizarFichero(Integer id, tFichero nuevoFichero) throws InterruptedException {
		this.tablaFicheros.put(id, nuevoFichero);
	}

	// Escritor
	public void eliminarUsuario(Integer idUsuario) throws InterruptedException {

		tUsuario usuario = this.tablaUsuarios.remove(idUsuario);

		if (usuario != null) {

			this.tablaConexiones.remove(idUsuario);

			List<tFichero> listaFicheros = usuario.getListaFicheros();

			if (listaFicheros != null) {

				for (tFichero f : listaFicheros)
					this.tablaFicheros.remove(f.getId());

			}
		}
	}

}
