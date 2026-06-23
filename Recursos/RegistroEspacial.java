
package Recursos;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import InterfazInicio.*;

/**
 *
 * @author zerep
 */
public class RegistroEspacial {
    private PrintWriter escritor;
    private DateTimeFormatter fechaFormato;
    private Interfaz gui; 

    public RegistroEspacial(Interfaz gui) { 
        this.gui = gui;
        try {
            FileWriter fw = new FileWriter("federacion_galactica.txt", true);
            this.escritor = new PrintWriter(fw, true);
            this.fechaFormato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); 
        } catch(IOException e) {
            System.out.println("Ha ocurrido un error al crear el archivo log."); 
        } 
    }

    public synchronized void escribirFichero(String mensaje) {
        if (escritor != null) {
            String tiempoSuceso = LocalDateTime.now().format(fechaFormato);
            String mensajeFinal = "[" + tiempoSuceso + "] " + mensaje; 
            
            escritor.println(mensajeFinal);
            System.out.println(mensajeFinal); 
            
            if (gui != null) {
                gui.escribirEnRegistro(mensajeFinal);
            }
        }
    }
    
    public void terminarRegistro(){
        if(escritor != null){
            escritor.close();
        }   
    }
}
