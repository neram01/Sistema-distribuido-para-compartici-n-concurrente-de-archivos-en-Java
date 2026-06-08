package concurrencia;

import java.util.ArrayList;
import java.util.List;

import modelo.tFichero;

public class ListaFicherosConcurrente {

	private final List<tFichero> lista;
	private final ControllerLectoresEscritores controller;

	public ListaFicherosConcurrente(ControllerLectoresEscritores _controller) {

		this.controller = _controller;
		this.lista = new ArrayList<>();

	}

	public tFichero buscarPorIdFichero(int idFichero) throws InterruptedException {
		controller.empezarLeer();
		try {
			for (tFichero f : lista) {
				if (f.getId() == idFichero) {
					return f;
				}
			}
			return null;
		} finally {
			controller.terminarLeer();
		}
	}

	public List<tFichero> copiarLista() throws InterruptedException {
		controller.empezarLeer();
		try {
			return new ArrayList<>(lista);
		} finally {
			controller.terminarLeer();
		}
	}

	public void add(tFichero f) throws InterruptedException {
		controller.empezarEscribir();
		try {
			lista.add(f);
		} finally {
			controller.terminarEscribir();
		}
	}

	public boolean remove(tFichero elem) throws InterruptedException {
		controller.empezarEscribir();
		try {
			return lista.remove(elem);
		} finally {
			controller.terminarEscribir();
		}
	}

	public void clear() throws InterruptedException {
		controller.empezarEscribir();
		try {
			lista.clear();
		} finally {
			controller.terminarEscribir();
		}
	}

	public void reemplazarLista(List<tFichero> nuevaLista) throws InterruptedException {
		controller.empezarEscribir();
		try {
			lista.clear();
			lista.addAll(nuevaLista);
		} finally {
			controller.terminarEscribir();
		}
	}

}
