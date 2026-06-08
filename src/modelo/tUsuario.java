package modelo;

import java.io.Serializable;
import java.util.List;

public class tUsuario implements Serializable {
	
	private String nombre;
	private String host; 
	private int id;
	private int puerto;
	private List<tFichero> listaFicheros;
	
	public tUsuario(String _nombre, String _host, int _puerto, List<tFichero> _listaFicheros) {
		
		this.nombre = _nombre;
		this.host = _host;
		this.puerto = _puerto;
		this.listaFicheros = _listaFicheros;
		
	}
	
	public String getNombre() {
		return nombre;
	}
	
	public List<tFichero> getListaFicheros() {
		return listaFicheros;
	}
	
	public void setListaFicheros(List<tFichero> _ficheros) {
		this.listaFicheros = _ficheros;
	}
	
	public void setId(int _id) {
		this.id = _id;
	}
	
	public int getId() {
		return this.id;
	}

}
