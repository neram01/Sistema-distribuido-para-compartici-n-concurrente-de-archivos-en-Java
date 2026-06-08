package concurrencia;


public class LockTicket {
	
	private int turno;
	private int ticket;
	
	public LockTicket() {
		turno = 0;
		ticket = 0;
	}
	
	public synchronized void takeLock() throws InterruptedException {
		
		int myTicket = ticket++;

		while(myTicket != turno) wait();
	}
	
	public synchronized void releaseLock() {	
		
		turno++;

		notifyAll();
	}
	
}