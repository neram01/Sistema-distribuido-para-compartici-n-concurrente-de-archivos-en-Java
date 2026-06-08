package concurrencia;

public class ControllerLELock implements ControllerLectoresEscritores {
	
	private int lectores = 0;
	private boolean escribiendo = false;

	private final LockTicket lock = new LockTicket();

	@Override
	public void empezarLeer() throws InterruptedException {
		lock.takeLock();
		try {
			synchronized(this) {
				while(escribiendo) {
					wait(); // espera a que no haya escritor
				}
				lectores++;
			}
		}
		finally {
			lock.releaseLock();
		}
	}

	@Override
	public void terminarLeer() throws InterruptedException {
		lock.takeLock();
		try {
			synchronized(this) {
				lectores--;
				if(lectores == 0)
					notifyAll(); // despierta escritores
			}
		}
		finally {
			lock.releaseLock();
		}
	}

	@Override
	public void empezarEscribir() throws InterruptedException {
		lock.takeLock();
		try {
			synchronized(this) {
				while(escribiendo || lectores > 0) {
					wait(); // espera a que no haya nadie
				}
				escribiendo = true;
			}		
		}
		finally {
			lock.releaseLock();
		}
	}

	@Override
	public void terminarEscribir() throws InterruptedException {
		lock.takeLock();
		try {
			synchronized(this) {
				escribiendo = false;
				notifyAll(); // despierta lectores y escritores
			}
		}
		finally {
			lock.releaseLock();
		}
	}


}