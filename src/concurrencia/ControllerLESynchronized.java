package concurrencia;

public class ControllerLESynchronized implements  ControllerLectoresEscritores {
	
	private int lectores = 0;
	private boolean escribiendo = false;

	@Override
	public synchronized void empezarEscribir() throws InterruptedException {
		while(escribiendo || lectores > 0)
			wait();
		escribiendo = true;
	}

	@Override
	public synchronized void terminarEscribir() {
		escribiendo = false;
		notifyAll();
	}

	@Override
	public synchronized void empezarLeer() throws InterruptedException {
		while(escribiendo)
			wait();
		++lectores;
	}

	@Override
	public synchronized void terminarLeer() {
		--lectores;
		if(lectores == 0) notifyAll();
	}

}
