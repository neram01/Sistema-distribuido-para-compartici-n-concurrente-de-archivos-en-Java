package concurrencia;

public class EnteroLock {
	
	private int lectores = 0;
	private boolean escribiendo = false;

	private LockTicket lock = new LockTicket();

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
