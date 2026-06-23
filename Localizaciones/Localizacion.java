
package Localizaciones;

import Entidades.DelegadoComercial;
import Entidades.PatrullaFederal;
import Entidades.Saqueador;
import java.util.concurrent.Semaphore;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author zerep
 */
public class Localizacion {
    private String nombre;
    private Semaphore aforoPatrullas;
    private CopyOnWriteArrayList<PatrullaFederal> patrullasEnZona;
    CopyOnWriteArrayList<DelegadoComercial> delegadosEnZona;
    private CopyOnWriteArrayList<Saqueador> saqueadoresEnZona;
    private AtomicInteger colaDelegados;
    
    AtomicBoolean bajoAtaque;
    
    public Localizacion(String nombre){
        this.nombre = nombre;
        this.aforoPatrullas = new Semaphore(3, true);
        this.patrullasEnZona = new CopyOnWriteArrayList<>();
        this.delegadosEnZona = new CopyOnWriteArrayList<>();
        this.saqueadoresEnZona = new CopyOnWriteArrayList<>();
        this.bajoAtaque = new AtomicBoolean(false); 
        this.colaDelegados = new AtomicInteger(0);
    }
    
    public synchronized void entrarPatrulla(PatrullaFederal p) throws InterruptedException{
        aforoPatrullas.acquire();  
        synchronized(this){
            while(bajoAtaque.get()){
                wait();
            }
            patrullasEnZona.add(p);
        }
    }
    
    public synchronized void salirPatrulla(PatrullaFederal p){
        if(patrullasEnZona.remove(p)){
            aforoPatrullas.release();
        }
    }
    
    public synchronized void comenzarAtaque(Saqueador s) throws InterruptedException{
        while (bajoAtaque.get()) {
            wait();
        }
        bajoAtaque.set(true);
        saqueadoresEnZona.add(s);
    }
    
    public synchronized void terminarAtaque(Saqueador s){
        bajoAtaque.set(false);
        saqueadoresEnZona.remove(s);
        notifyAll();
    }
    
    public String getNombre(){
        return nombre;
    }
    
    public boolean estaBajoAtaque(){
        return bajoAtaque.get();
    }
    
    public int getDelegadosDentro() {
        return delegadosEnZona.size();
    }
    
    public int getPatrullasDentro() {
        return patrullasEnZona.size();
    }
    
    public int getColaDelegados() {
        return colaDelegados.get();
    }
    
    public void incrementarCola() {
        colaDelegados.incrementAndGet();
    }

    public void decrementarCola() {
        colaDelegados.decrementAndGet();
    }
    
    public CopyOnWriteArrayList<PatrullaFederal> getPatrullasEnZona(){
        return patrullasEnZona;
    }
    
    public CopyOnWriteArrayList<DelegadoComercial> getDelegadosEnZona(){
        return delegadosEnZona;
    }
    
    public CopyOnWriteArrayList<Saqueador> getSaqueadoresEnZona(){
        return saqueadoresEnZona;
    }
    
}
