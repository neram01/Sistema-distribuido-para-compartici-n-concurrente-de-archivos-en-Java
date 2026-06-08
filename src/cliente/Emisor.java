package cliente;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import modelo.tFichero;

public class Emisor extends Thread {

	private ServerSocket serverSocket;
	private tFichero fichero;
	
	public Emisor(ServerSocket _serverSocket, tFichero _fichero) {
		
		this.serverSocket = _serverSocket;
		this.fichero = _fichero;
		
	}
	
	@Override
	public void run() {
		
		try {
			
			Socket socket = serverSocket.accept();
			
			File f = new File(this.fichero.getRuta());
			
			FileInputStream fis = new FileInputStream(f);
            BufferedInputStream bis = new BufferedInputStream(fis);
            OutputStream os = socket.getOutputStream();
            
            // envio por buffer los datos del fichero

            byte[] buffer = new byte[4096];
            int leidos;

            while ((leidos = bis.read(buffer)) != -1) {
                os.write(buffer, 0, leidos);
            }

            os.flush();

            bis.close();
            socket.close();
            serverSocket.close();

            System.out.println("Fichero enviado correctamente");
			
			
		} catch (IOException e) {
			e.printStackTrace();
		}
	
	}

}
