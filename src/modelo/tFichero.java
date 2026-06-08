package modelo;

import java.io.Serializable;

public class tFichero implements Serializable {
	
	int id = -1;
	int idPropetario;
	String nombre;
	String propietario;
	String ruta;
	
	public tFichero(String _nombre) {
		this.nombre = _nombre;
	}

	public void setId(int _id) {
		this.id = _id;
	}
	
	public boolean tieneIdAsignado() {
		return this.id != -1;
	}

	public void setPropietario(String _propietario) {
		this.propietario = _propietario;
	}

	public String getNombre() {
		return this.nombre;
	}

	public int getId() {
		return id;
	}
	
	public String getPropietario() {
		return this.propietario;
	}

	public void setIdPropietario(int id_nuevo) {
		this.idPropetario = id_nuevo;
	}

	public int getIdPropietario() {
		return this.idPropetario;
	}

	public void setRuta(String _ruta) {
		this.ruta = _ruta;
	}

	public String getRuta() {
		return this.ruta;
	}

}
