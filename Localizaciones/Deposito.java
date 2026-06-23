
package Localizaciones;

import Entidades.DelegadoComercial;
import java.util.concurrent.Semaphore;

/**
 *
 * @author zerep
 */
public class Deposito extends Localizacion{
    private Semaphore aforoDepositar;
    private int capacidadMaxima;
    private int cantidadActual;
    private String tipoRecurso;
    
    public Deposito(String nombre, String tipoRecurso, int capacidadMaxima, int cantidadInicial){
           super(nombre);
           this.tipoRecurso = tipoRecurso;
           this.capacidadMaxima = capacidadMaxima;
           this.cantidadActual = cantidadInicial;
           this.aforoDepositar = new Semaphore(3, true);         
    }
    
    public void entrarADepositar(DelegadoComercial d) throws InterruptedException{
        incrementarCola();
        aforoDepositar.acquire();
        decrementarCola();
        synchronized(this){
            while(bajoAtaque.get()){
                wait();
            }
            delegadosEnZona.add(d);
        }
    }
    
    public synchronized void almacenarRecurso(DelegadoComercial d, int cantidad) throws InterruptedException{
        while(cantidad + cantidadActual >= capacidadMaxima){
            wait();
        }
        cantidadActual += cantidad;
        notifyAll();
    }
    
    public void salirDeDepositar(DelegadoComercial d) {
        synchronized (this) {
            delegadosEnZona.remove(d);
        }
        aforoDepositar.release();
    }
    
    public synchronized boolean consumirRecurso(int cantidad) {
        if (cantidadActual >= cantidad) {
            cantidadActual -= cantidad;
            notifyAll();
            return true;
        }
        return false;
    }
    
    public synchronized int robarRecurso(int cantidadARobar) {
        int robado = Math.min(cantidadActual, cantidadARobar);
        cantidadActual -= robado;
        notifyAll();
        return robado;
    }
    
    public synchronized void expulsarDelegadosPorAtaque() {
        for (DelegadoComercial d : delegadosEnZona) {
            d.interrupt(); 
        }
    }
    
    public synchronized int getCantidadActual(){
        return cantidadActual;
    }
    
    public int getCapacidadMaxima(){
        return capacidadMaxima;
    }
    
    public synchronized boolean estaEnDesabastecimiento(){
        return cantidadActual < (capacidadMaxima * 0.10);
    }   
    
    public synchronized void vaciar(){
        int cantidadVaciada = this.cantidadActual;
        this.cantidadActual = 0;
        System.out.println(">>> [SISTEMA] Depósito de " + tipoRecurso + " vaciado externamente. Se han retirado " + cantidadVaciada + " unidades.");
    }
}
