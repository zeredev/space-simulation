
package Entidades;

import Localizaciones.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 *
 * @author zerep
 */

public class Saqueador extends Thread {
    private String idSaqueador;
    private SistemaFederal sistema;

    public Saqueador(String idSaqueador, SistemaFederal sistema) {
        this.idSaqueador = idSaqueador;
        this.sistema = sistema;
    }

    @Override
    public void run() {
        while (true) {
            try {
                sistema.getRegistro().escribirFichero(idSaqueador + " esperando en la Base de Saqueadores.");
                sistema.entrarBaseSaqueadores(idSaqueador);
                try {
                    Thread.sleep(generarAleatorio(3000, 6000));
                } finally {
                    sistema.salirBaseSaqueadores(idSaqueador);
                }
                Localizacion objetivo = seleccionarObjetivo();
                sistema.getRegistro().escribirFichero(idSaqueador + " inicia un asalto hacia: " + objetivo.getNombre());

                objetivo.comenzarAtaque(this);
                
                String alertaAtaque = idSaqueador + " atacando " + objetivo.getNombre();
                sistema.registrarAtaque(alertaAtaque);
                Thread.sleep(2500);
                
                try {
                    CopyOnWriteArrayList<PatrullaFederal> patrullas = objetivo.getPatrullasEnZona();
                    
                    if (!patrullas.isEmpty()) {
                        PatrullaFederal patrullaDefensora = patrullas.get(0); 
                        sistema.getRegistro().escribirFichero("COMBATE: " + idSaqueador + " se enfrenta a " + patrullaDefensora.getIdPatrulla() + " en " + objetivo.getNombre());
                        
                        patrullaDefensora.setEnCombate(true);
                        Thread.sleep(6000); 
                        
                        boolean ganaSaqueador = Math.random() < 0.5; 
                        
                        if (!ganaSaqueador) {
                            sistema.getRegistro().escribirFichero("DEFENSA EXITOSA: " + idSaqueador + " ha sido derrotado por " + patrullaDefensora.getIdPatrulla() + ".");
                            patrullaDefensora.setEnCombate(false); 
                            
                            objetivo.terminarAtaque(this); 
                            

                            sistema.getRegistro().escribirFichero(idSaqueador + " huye a la Base para reparaciones de emergencia.");
                            sistema.entrarBaseSaqueadores(idSaqueador);
                            try {
                                Thread.sleep(20000); // Castigo de 20 segundos en base
                            } finally {
                                sistema.salirBaseSaqueadores(idSaqueador);
                            }
                            continue;
                            
                        } else {

                            sistema.getRegistro().escribirFichero("AMENAZA: " + idSaqueador + " ha derrotado a " + patrullaDefensora.getIdPatrulla() + " en " + objetivo.getNombre() + ".");
                            patrullaDefensora.setDerrotada(true);
                            patrullaDefensora.setEnCombate(false);
                            patrullaDefensora.interrupt(); 
                        }
                    }

                    Thread.sleep(1000); 
                    
                    if (objetivo instanceof Deposito) {
                        Deposito dep = (Deposito) objetivo;
                        dep.expulsarDelegadosPorAtaque();
                        
                        int cantidadARobar = generarAleatorio(10, 30);
                        int robado = dep.robarRecurso(cantidadARobar);
                        sistema.getRegistro().escribirFichero("SAQUEO: " + idSaqueador + " ha robado " + robado + " unidades del " + dep.getNombre());
                        
                    } else if (objetivo instanceof Planeta) {
                        Planeta plan = (Planeta) objetivo;
                        plan.expulsarDelegadosPorAtaque();
                        sistema.getRegistro().escribirFichero("SABOTAJE: " + idSaqueador + " ha detenido la extraccion y expulsado a los delegados de " + plan.getNombre());
                    }

                } finally {
 
                    sistema.eliminarAtaque(alertaAtaque); 
                    objetivo.terminarAtaque(this);
                }

                sistema.getRegistro().escribirFichero(idSaqueador + " ha terminado su ataque y se retira.");
                sistema.entrarBaseSaqueadores(idSaqueador);
                try {
                    Thread.sleep(10000);
                } finally {
                    sistema.salirBaseSaqueadores(idSaqueador);
                }

            } catch (InterruptedException e) {
                sistema.getRegistro().escribirFichero(idSaqueador + " ha sido eliminado definitivamente del sistema.");
                break;
            }
        }
    }


    private Localizacion seleccionarObjetivo() {
        boolean prefiereDeposito = Math.random() < 0.70; 
        
        Localizacion[] preferidos = prefiereDeposito ? sistema.getTodosLosDepositos() : sistema.getTodosLosPlanetas();
        Localizacion[] secundarios = prefiereDeposito ? sistema.getTodosLosPlanetas() : sistema.getTodosLosDepositos();
        
        Localizacion libre = buscarZonaLibre(preferidos);
        if (libre != null) return libre;
        
        libre = buscarZonaLibre(secundarios);
        if (libre != null) return libre;
        
        return preferidos[(int) (Math.random() * preferidos.length)];
    }

    private Localizacion buscarZonaLibre(Localizacion[] zonas) {
        List<Localizacion> libres = new ArrayList<>();
        for (Localizacion localizacion : zonas) {
            if (!localizacion.estaBajoAtaque()) {
                libres.add(localizacion);
            }
        }
        
        if (!libres.isEmpty()) {
            return libres.get((int) (Math.random() * libres.size()));
        }
        return null;
    }

    private int generarAleatorio(int min, int max) {
        return min + (int) (Math.random() * ((max - min) + 1));
    }
}
