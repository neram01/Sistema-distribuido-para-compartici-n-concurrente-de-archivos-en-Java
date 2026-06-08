package concurrencia;

public interface ControllerLectoresEscritores {
	
	public void empezarEscribir() throws InterruptedException;
	
	public void terminarEscribir() throws InterruptedException;

	public void empezarLeer() throws InterruptedException;

	public void terminarLeer() throws InterruptedException;
}
