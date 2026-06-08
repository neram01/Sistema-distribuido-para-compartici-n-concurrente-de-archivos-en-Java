package concurrencia;

import java.util.concurrent.Semaphore;

public class ControllerLESemaforo implements ControllerLectoresEscritores {
	
	private final Semaphore lectores_bloqueados = new Semaphore(0); 
	private final Semaphore escritores_bloqueados = new Semaphore(0); 
	private final Semaphore mutex = new Semaphore(1);
	
	private int lectores_activos = 0;
	private int lectores_esperando = 0;
	private int escritores_activos = 0;
	private int escritores_esperando = 0;

	@Override
	public synchronized void empezarEscribir() throws InterruptedException {
		
		mutex.acquire();	// esperamos a que otro haga mutex.release (el mutex qeuda libre)
		
		if(lectores_activos > 0 || escritores_activos > 0) {
			escritores_esperando++;
			mutex.release();
			escritores_bloqueados.acquire(); // esperamos a que escritores_bloqeuados quede libre
		}
		
		escritores_activos++;
		mutex.release();
	}

	@Override
	public synchronized void terminarEscribir() throws InterruptedException {
		
		mutex.acquire();
		escritores_activos--;
		
		if(lectores_esperando > 0) {
			lectores_esperando--;
			lectores_bloqueados.release();
		} 
		else if(escritores_esperando > 0) {
			escritores_esperando --;
			escritores_bloqueados.release();
		}
		else
			mutex.release();
	}

	@Override
	public synchronized void empezarLeer() throws InterruptedException {
		
		mutex.acquire();	// esperamos a que otro haga mutex.release (el mutex qeuda libre)
		
		if(lectores_activos > 0 || escritores_activos > 0) {
			lectores_esperando++;
			mutex.release();
			lectores_bloqueados.acquire(); // esperamos a que lectores_bloqueados quede libre
		}
		
		lectores_activos++;
		
		// Paso de testigo
		if(lectores_esperando > 0) {
			lectores_esperando--;
			lectores_bloqueados.release();
		}
		else {
			mutex.release();
		}
	}

	@Override
	public synchronized void terminarLeer() throws InterruptedException {
		
		mutex.acquire();
		lectores_activos--;
		
		if(lectores_activos == 0 && escritores_esperando > 0) {
			escritores_esperando--;
			escritores_bloqueados.release();
		} 
		else
			mutex.release();
	}

}
