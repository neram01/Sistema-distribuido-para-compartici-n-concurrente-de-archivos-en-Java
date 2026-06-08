package concurrencia;

public class Entero {
	
	private volatile int valor;
	
	public Entero(int _valor) {
		this.valor = _valor;
	}
	
	public void incrementar() {
		this.valor++;
	}
	
	public void decrementar() {
		this.valor--;
	}
	
	public int getValor() { return valor; }
	public void setValor(int _valor) { this.valor = _valor; } 

}