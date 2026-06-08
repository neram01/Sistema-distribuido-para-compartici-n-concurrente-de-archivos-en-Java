package cliente;
import java.io.File;
import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import concurrencia.ControllerLESemaforo;
import concurrencia.ListaFicherosConcurrente;
import mensajes.BufferMensajes;
import mensajes.Mensaje;
import mensajes.MensajeConexion;
import mensajes.MensajeDesconexion;
import mensajes.MensajeFactory;
import modelo.tFichero;


public class Cliente {
	
	private Socket s;
	private OyenteServidor os;
	
	private String hostRed;
	private String rutaFicheros;

	private int id;	
	private ListaFicherosConcurrente listaFicheros = new ListaFicherosConcurrente(new ControllerLESemaforo());
	
    public Cliente(String host, int puerto, String nombre, String carpetaUsuario) throws IOException, InterruptedException {

    	this.hostRed = host;
    	
    	// Cargamos la lista de archivos disponibles en la carpeta "usuario"
        cargarFicheros(carpetaUsuario);
        
        s = new Socket(host, puerto);
          
        // Mandamos automaticamente el mensaje de conexion con el servidor
        Mensaje inicio = new MensajeConexion(nombre, host, puerto, listaFicheros.copiarLista());
        
        BufferMensajes buffer = new BufferMensajes(100);
        
        ProcesadorPeticionesCliente procesador = new ProcesadorPeticionesCliente(buffer);
		procesador.start();

        os = new OyenteServidor(this, s, inicio, buffer, this.listaFicheros);
        os.start();

        Scanner sc = new Scanner(System.in);
           
        while (true) {
        	
            String texto = sc.nextLine();
            
            if(texto.equalsIgnoreCase("h") || texto.equalsIgnoreCase("help")) 
            	comandoHelp();
            
            else if(texto.equalsIgnoreCase("e") || texto.equalsIgnoreCase("exit")) {
            	os.enviarMensaje(new MensajeDesconexion(nombre, host, puerto, listaFicheros.copiarLista()));
            	break;
            }
            	           
            else {
            	
                Mensaje msg = MensajeFactory.crearMensaje(texto);
                
                if (msg == null) {
                 	System.out.println("Comando no válido");
    				System.out.println("Presiona 'h' para consultar los comandos disponibles");
                }
                    
                else       	
                    os.enviarMensaje(msg);
            }
        }
    }

	public static void main(String args[]) throws UnknownHostException, IOException, InterruptedException {
		
		try (Scanner sc = new Scanner(System.in)) {
			
			String IP = "localhost";
			boolean IPValido = false;
			
			while (!IPValido) {
	            System.out.print("Introduzca la IP (Opcional: Pulsa enter para usar la predeterminada: localhost): ");
	            String input = sc.nextLine();

	            if (input.isEmpty()) {
	            	IP = "localhost";
	                IPValido = true;             
	            } 
	            
	            else {
                	IP = input;
                    IPValido = true;	                
	            }
	        }	
			
			System.out.print("Introduzca su nombre de usuario: ");
			String nombre = sc.nextLine();
			
			System.out.print("Introduzca el nombre de su carpeta de ficheros: ");
			String carpetaUsuario = sc.nextLine();

			int puerto = 99;
			boolean puertoValido = false;

	        while (!puertoValido) {
	            System.out.print("Introduzca el puerto (Opcional: Pulsa enter para usar el predeterminado: 99): ");
	            String input = sc.nextLine();

	            if (input.isEmpty()) {
	                puerto = 99;
	                puertoValido = true;             
	            } 
	            
	            else {
	                try {
	                    puerto = Integer.parseInt(input);
	                    puertoValido = true;
	                } catch (NumberFormatException e) {
	                    System.out.println("El puerto debe ser un número. Inténtalo de nuevo.");
	                }
	            }
	        }	
	        
	        boolean iniciado = false;

	        while (!iniciado) {
	        	
	            try {
	                new Cliente(IP, puerto, nombre, carpetaUsuario);
	                iniciado = true;
	            } 
	            
	            catch (IOException e) {
	                System.out.println("Error: " + e.getMessage());
	                System.out.print("Introduce otra carpeta: ");
	                carpetaUsuario = sc.nextLine();
	            }
	        }
	        
	        sc.close();
	        
		}

	}
	
	public void cargarFicheros(String carpetaUsuario) throws IOException, InterruptedException {
		
		File carpeta = new File(carpetaUsuario);
		this.rutaFicheros = carpetaUsuario;
		
		if (carpeta.exists() && carpeta.isDirectory()) {
			
			File[] ficheros = carpeta.listFiles();
			
			if (ficheros != null) {
				
				for (File fichero: ficheros) {
					
					tFichero f = new tFichero(fichero.getName());
					f.setRuta(carpetaUsuario + "/" + f.getNombre());
					this.listaFicheros.add(f);
					
				}
				
			}
			
		} else 
			throw new IOException("No se pudo abrir la carpeta de ficheros");
		
	}

	public void setId(int idAsignado) {
		this.id = idAsignado;
	}
	
	public int getId() {
		return this.id;
	}

	public void comandoHelp() {
    	System.out.println("------------------------------------------------ Comandos ------------------------------------------------");
    	System.out.println("- 'help' o 'h' -> Ver los comandos disponibles");
    	System.out.println("- 'pedirListaFicheros' o 'plf' -> Consultar los ficheros disponibles"); 
    	System.out.println("- 'pedirFichero <idFichero>' o 'pf <idFichero>' -> Solicitar un fichero con un id específico al sistema"); 
    	System.out.println("- 'exit' o 'e' -> Terminar la conexión con el servidor"); 
    	System.out.println("----------------------------------------------------------------------------------------------------------\n");
	}

	public String getHost() {
		return this.hostRed;
	}

	public String getRutaFicheros() {
		return this.rutaFicheros;
	}
}



/*
 * La lista de ficheros del servidor se actualiza cuando:
 * 		- Se conecta un nuevo usuario (HECHO)
 *		- Se desconecta un usuario (HECHO)
 * 		- Alguien se descarga un fichero:
 * 			> Usuario A se descarga fichero F
 * 			> Manda un mensaje ACTUALIZAR_LISTA_FICHEROS a Servidor
 * 			> Servidor actualiza su Tabla Ficheros y la Lista Ficheros del Cliente
 * 			> Servidor responde con MENSAJE_CONF_ACTUALIZAR_LISTA_FICHEROS a Cliente
 * 			> Cliente actualiza su Lista Ficheros
 * */

