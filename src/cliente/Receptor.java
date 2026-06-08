package cliente;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.net.UnknownHostException;

import modelo.tFichero;

public class Receptor extends Thread {

	private Socket socket;
	private String rutaDestino;
	private String nombreFichero;
	private OyenteServidor os;

	public Receptor(String host, int puertoEmisor, String _rutaCarpeta, String _nombreFichero, OyenteServidor _os) throws UnknownHostException, IOException {

		this.socket = new Socket(host, puertoEmisor);
		this.rutaDestino = _rutaCarpeta + "/" + _nombreFichero;
		this.nombreFichero = _nombreFichero;
		this.os = _os;

	}

	@Override
	public void run() {

		InputStream is;
		try {

			is = socket.getInputStream();
			FileOutputStream fos = new FileOutputStream(rutaDestino);
			BufferedOutputStream bos = new BufferedOutputStream(fos);

			byte[] buffer = new byte[4096];
			int leidos;

			while ((leidos = is.read(buffer)) != -1) {
				bos.write(buffer, 0, leidos);
			}

			bos.flush();

			bos.close();
			socket.close();

			System.out.println("Fichero recibido correctamente");
			os.actualizarFicherosServidor(new tFichero(this.nombreFichero));

		} catch (IOException e) {
			e.printStackTrace();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

}
