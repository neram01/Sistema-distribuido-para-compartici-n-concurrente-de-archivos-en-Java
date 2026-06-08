package mensajes;

public class MensajeFactory {
	
	public static Mensaje crearMensaje(String texto) {
		
		String[] textoSeparado = texto.split(" ");
		Mensaje mensaje = null;
		
		String comando = textoSeparado[0].toLowerCase();
		
		switch(comando) {
		
		case "pedirlistaficheros":
		case "plf":
			
			if(textoSeparado.length != 1) {
				System.out.println("Número de parámetros incorrecto");
				break;
			}	
			
			mensaje = new MensajeListaInfo();
			
			break;
			
		case "pedirfichero":
		case "pf":	
			
			if(textoSeparado.length != 2) {
				System.out.println("Número de parámetros incorrecto");
				break;
			}	
			
			int idFichero;
			
			try {
				idFichero = Integer.parseInt(textoSeparado[1]);
				
			} catch (NumberFormatException e) {
			    System.out.println("El id introducido no es un número válido.");
			    break;
			}
			
			mensaje = new MensajePedirFichero(idFichero);
			
			break;
		}
		
		return mensaje;		
			
	}

}
