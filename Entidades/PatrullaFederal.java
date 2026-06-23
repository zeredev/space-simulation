
package Entidades;

import Localizaciones.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 *
 * @author zerep
 */
public class PatrullaFederal extends Thread {
    private String idPatrulla;
    private SistemaFederal sistema;
    private AtomicBoolean derrotadaEnCombate;
    private AtomicBoolean enCombate;

    public PatrullaFederal(String idPatrulla, SistemaFederal sistema) {
        this.idPatrulla = idPatrulla;
        this.sistema = sistema;
        this.derrotadaEnCombate = new AtomicBoolean(false);
        this.enCombate = new AtomicBoolean(false);
    }

    @Override
    public void run() {
        while (true) {
                try{
                    sistema.getRegistro().escribirFichero(idPatrulla + " preparandose en el Hangar de Patrullas.");
                    sistema.entrarHangar(idPatrulla);
                    try {
                        Thread.sleep(generarAleatorio(3000, 6000));
                    } finally {
                        sistema.salirHangar(idPatrulla);
                    }
                    Localizacion destino = seleccionarZonaAleatoria();
                    sistema.getRegistro().escribirFichero(idPatrulla + " se dirige a patrullar a " + destino.getNombre());
                    
                    destino.entrarPatrulla(this); 
                    try {
                        try {
                            Thread.sleep(generarAleatorio(2000, 4000));
                        } catch (InterruptedException e) {

                        }
                        synchronized (this) {
                            while (enCombate.get()) {
                                try {
                                    wait();
                                } catch (InterruptedException e) {
                                }
                            }
                        }
                        
                        if (derrotadaEnCombate.get()) {
                            irZonaRecuperacion();
                            break;
                        }
                        
                    } finally {
                        destino.salirPatrulla(this);
                    }
                }catch (InterruptedException e) {
                sistema.getRegistro().escribirFichero(idPatrulla + " finalizo su servicio abruptamente.");
            }
        }
    }
    
    public synchronized void setEnCombate(boolean estado) {
        this.enCombate.set(estado);
        if (!estado) {
            notifyAll(); 
        }
    }

    public void setDerrotada(boolean estado) {
        this.derrotadaEnCombate.set(estado);
    }
    
    private void irZonaRecuperacion() throws InterruptedException {
        sistema.getRegistro().escribirFichero("ALERTA MILITAR: " + idPatrulla + " ha sido derrotada. Entra a la Zona de Recuperacion.");
        
        sistema.entrarRecuperacion(idPatrulla);
        try {
            Thread.sleep(generarAleatorio(8000, 12000));
        } finally {
            sistema.salirRecuperacion(idPatrulla);
        }
        
        sistema.getRegistro().escribirFichero(idPatrulla + " sistemas reparados. Regresa al Hangar.");
        this.derrotadaEnCombate.set(false);
        this.enCombate.set(false);
    }

    private Localizacion seleccionarZonaAleatoria() {
        Planeta[] planetas = sistema.getTodosLosPlanetas();
        Deposito[] depositos = sistema.getTodosLosDepositos();
        
        int totalZonas = planetas.length + depositos.length;
        int indiceAleatorio = (int) (Math.random() * totalZonas);
        
        if (indiceAleatorio < planetas.length) {
            return planetas[indiceAleatorio];
        } else {
            return depositos[indiceAleatorio - planetas.length];
        }
    }

    private int generarAleatorio(int min, int max) {
        return min + (int) (Math.random() * ((max - min) + 1));
    }

    public String getIdPatrulla() { return idPatrulla; }
}
