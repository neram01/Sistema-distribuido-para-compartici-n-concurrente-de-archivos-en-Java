package mensajes;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;

// BufferMensajes implementa productor-consumidor con semáforos justos
// Productor: OyenteCliente, OyenteServidor
// Consumidor: ProcesadorPeticionesCliente, ProcesadorPeticionesServidor

public class BufferMensajes {

	private Queue<PeticionMensaje> cola;
	
    private Semaphore huecos;
    private Semaphore elementos;
    private Semaphore mutex;

    public BufferMensajes(int capacidad) {
        this.cola = new LinkedList<>();

        this.huecos = new Semaphore(capacidad, true);
        this.elementos = new Semaphore(0, true);
        this.mutex = new Semaphore(1, true);
    }

    public void insertar(PeticionMensaje p) throws InterruptedException {
    	
        huecos.acquire();
        mutex.acquire();
        try {
        	cola.add(p);
        }
        finally {
        	mutex.release();
        }
        elementos.release();
    }

    public PeticionMensaje extraer() throws InterruptedException {
        elementos.acquire();
        mutex.acquire();

        PeticionMensaje p;
        
        try {
        	p = cola.poll(); // como remove pero no lanza excepción si esta vacia
        }
        finally {
        	mutex.release();
        }
        huecos.release();

        return p;
    }
    
}
