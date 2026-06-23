
package Controladores;

import Localizaciones.SistemaFederal;
import Entidades.*;

/**
 *
 * @author zerep
 */
public class ControladorRefuerzos extends Thread{
    private SistemaFederal sistema;
    private int idPatrulla = 1;
    
    public ControladorRefuerzos(SistemaFederal sistema){
        this.sistema = sistema;
    }
    
    @Override
    public void run(){
        try{
            for(int i = 0; i < 2; i++){
                crearPatrulla();
                Thread.sleep(5000);
            }
            while(true){
                if (sistema.getPatrullasActivas().get() < 20){
                    if (sistema.intentarDesplegarPatrulla()){
                        crearPatrulla();
                    }
                }
                Thread.sleep(1000);
            }
        }catch(InterruptedException e){
            System.out.println("Controlador de Refuerzos en reposo.");
        }
    }
      
    public void crearPatrulla(){
        String idFormato = String.format("P%03d", idPatrulla++);
        PatrullaFederal patrulla = new PatrullaFederal(idFormato, sistema);
        patrulla.start();
        sistema.getPatrullasActivas().incrementAndGet();
        System.out.println("Patrulla " + idFormato + " generada. Total de patrullas activas: " + sistema.getPatrullasActivas());
    }
}
