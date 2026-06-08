package concurrencia;

public class EnteroConcurrente {
	
	private final Entero entero;
	private final EnteroLock lock;
	
	public EnteroConcurrente(int _valor) {
		this.entero = new Entero(_valor);
		this.lock = new EnteroLock();
	}
	
	// Lector
	
	public int getValor() throws InterruptedException {
		
		lock.empezarLeer();
		
		try {
			return entero.getValor();
		}
		finally {
			lock.terminarLeer();
		}
	}
	
	// Escritor
	
	public void incrementar() throws InterruptedException {
		
		lock.empezarEscribir();
		
		try {
			entero.incrementar();
		}
		finally {
			lock.terminarEscribir();
		}
	}
	
	public void decrementar() throws InterruptedException {
		
		lock.empezarEscribir();
		
		try {
			entero.decrementar();
		}
		finally {
			lock.terminarEscribir();
		}
	}
	
	public void setValor(int _valor) throws InterruptedException {
		
		lock.empezarEscribir();
		
		try {
			entero.setValor(_valor);
		}
		finally {
			lock.terminarEscribir();
		}
	}
}
