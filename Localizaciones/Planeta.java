
package Localizaciones;

import Entidades.DelegadoComercial;
import java.util.concurrent.Semaphore;

/**
 *
 * @author zerep
 */
public class Planeta extends Localizacion{
    private Semaphore aforoDelegados;
    private String recurso;
    
    public Planeta(String nombre, String recurso){
        super(nombre);
        this.recurso = recurso;
        this.aforoDelegados = new Semaphore(4, true);
    }
    
    public void entrarDelegado(DelegadoComercial d) throws InterruptedException{
        incrementarCola();
        aforoDelegados.acquire();
        decrementarCola();       
        synchronized(this){
            while(bajoAtaque.get()){
                wait();
            }
            delegadosEnZona.add(d);
        }
    }
    
    public synchronized void salirDelegado(DelegadoComercial d){
        if(delegadosEnZona.remove(d)){
            aforoDelegados.release();
        }
    }
    
    public synchronized void expulsarDelegadosPorAtaque(){
        for(DelegadoComercial d: delegadosEnZona){
            d.interrupt();
        }
    }
    
    public String getTipoRecurso(){
        return recurso;
    }
}
