
package Localizaciones;

/**
 *
 * @author zerep
 */

import InterfazInicio.Interfaz;
import Localizaciones.*;
import Recursos.RegistroEspacial;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class SistemaFederal {
    private Planeta cryon, velora, ferrum, drax, ignis;
    private Deposito depCristal, depMineral, depPlasma;
    private Localizacion hangar, baseSaqueadores, zonaRecuperacion;
    
    private AtomicInteger delegadosActivos;
    private AtomicInteger saqueadoresActivos;
    private AtomicInteger patrullasActivas;
    
    private CopyOnWriteArrayList<String> delegadosEnCoordinacion;
    private CopyOnWriteArrayList<String> patrullasEnHangar;
    private CopyOnWriteArrayList<String> entidadesEnRecuperacion;
    private CopyOnWriteArrayList<String> saqueadoresEnBase;
    private CopyOnWriteArrayList<String> ataquesActivos;
    
    private RegistroEspacial registro;
    
    public SistemaFederal(Interfaz gui){
        this.cryon = new Planeta("Cryon", "Cristal");
        this.velora = new Planeta("Velora", "Cristal");
        this.ferrum = new Planeta("Ferrum", "Mineral");
        this.drax = new Planeta("Drax", "Mineral");
        this.ignis= new Planeta("Ignis", "Plasma");
        
        this.depCristal = new Deposito("Deposito de Cristal", "Cristal", 250, 100);
        this.depMineral = new Deposito("Deposito de Mineral", "Mineral", 200, 80);
        this.depPlasma = new Deposito("Deposito de Plasma", "Plasma", 150, 60);
        
        this.hangar = new Localizacion("Hangar de Patrullas");
        this.baseSaqueadores = new Localizacion("Base de Saqueadores");
        this.zonaRecuperacion = new Localizacion("Zona de Recuperacion");
        
        this.delegadosActivos = new AtomicInteger(0);
        this.saqueadoresActivos = new AtomicInteger(0);
        this.patrullasActivas = new AtomicInteger(0);
        
        this.delegadosEnCoordinacion = new CopyOnWriteArrayList<>();
        this.patrullasEnHangar = new CopyOnWriteArrayList<>();
        this.entidadesEnRecuperacion = new CopyOnWriteArrayList<>();
        this.saqueadoresEnBase = new CopyOnWriteArrayList<>();
        this.ataquesActivos = new CopyOnWriteArrayList<>();
        
        this.registro = new RegistroEspacial(gui);
    }
    
    public boolean intentarDesplegarPatrulla(){
        synchronized (depCristal) {
            synchronized (depMineral) {
                synchronized (depPlasma) {
                    if (depCristal.getCantidadActual() >= 150 && 
                        depMineral.getCantidadActual() >= 100 && 
                        depPlasma.getCantidadActual() >= 75) {
                        
                        depCristal.consumirRecurso(150);
                        depMineral.consumirRecurso(100);
                        depPlasma.consumirRecurso(75);
                        return true;
                    }
                    return false;
                }
            }
        }
    }
    
    public void entrarCentroCoordinacion(String idDelegado) {
        delegadosEnCoordinacion.add(idDelegado);
    }

    public void salirCentroCoordinacion(String idDelegado) {
        delegadosEnCoordinacion.remove(idDelegado);
    }
    
    // --- MÉTODOS DEL HANGAR ---
    public void entrarHangar(String id) { patrullasEnHangar.add(id); }
    public void salirHangar(String id) { patrullasEnHangar.remove(id); }
    public String getTextoHangar() { 
        return patrullasEnHangar.isEmpty() ? "Hangar vacío." : String.join(", ", patrullasEnHangar); 
    }

    // --- MÉTODOS ZONA RECUPERACIÓN ---
    public void entrarRecuperacion(String id) { entidadesEnRecuperacion.add(id); }
    public void salirRecuperacion(String id) { entidadesEnRecuperacion.remove(id); }
    public String getTextoRecuperacion() { 
        return entidadesEnRecuperacion.isEmpty() ? "Nadie en recuperación." : String.join(", ", entidadesEnRecuperacion); 
    }

    // --- MÉTODOS BASE SAQUEADORES ---
    public void entrarBaseSaqueadores(String id) { saqueadoresEnBase.add(id); }
    public void salirBaseSaqueadores(String id) { saqueadoresEnBase.remove(id); }
    public String getTextoBaseSaqueadores() { 
        return saqueadoresEnBase.isEmpty() ? "Base vacía." : String.join(", ", saqueadoresEnBase); 
    }
    
    public int getCantidadSaqueadoresEnBase() {
        return saqueadoresEnBase.size();
    }

    public int getCantidadSaqueadoresAtacando() {
        return ataquesActivos.size();
    }
    
    public void registrarAtaque(String mensaje) { 
        ataquesActivos.add(mensaje); 
    }
    
    public void eliminarAtaque(String mensaje) { 
        ataquesActivos.remove(mensaje); 
    }
    
    public String getTextoAtaquesActivos() { 
        return ataquesActivos.isEmpty() ? "Ninguna amenaza" : String.join("\n", ataquesActivos); 
    }
    
    public String getTextoCentroCoordinacion() {
        if (delegadosEnCoordinacion.isEmpty()) {
            return "Centro de Coordinación vacío.";
        }
        return String.join(" | ", delegadosEnCoordinacion); 
    }
    
    public int getCantidadDelegadosEnCoordinacion() {
        return delegadosEnCoordinacion.size();
    }

    public int getCantidadDelegadosEnRecuperacion() {
        int contador = 0;
        for (String id : entidadesEnRecuperacion) {
            if (id.startsWith("D")) { 
                contador++;
            }
        }
        return contador;
    }

    public int getCantidadPatrullasEnRecuperacion() {
        int contador = 0;
        for (String id : entidadesEnRecuperacion) {
            if (id.startsWith("P")) { 
                contador++;
            }
        }
        return contador;
    }
    
    public Planeta[] getTodosLosPlanetas(){
        return new Planeta[]{cryon, velora, ferrum, drax, ignis};
    }
    
    public Planeta[] getPlanetasConCristales() { 
        return new Planeta[]{cryon, velora}; 
    }
    
    public Planeta[] getPlanetasConMinerales() { 
        return new Planeta[]{ferrum, drax}; 
    }
    
    public Planeta getPlanetaConPlasma() { 
        return ignis; 
    }
    
    public Deposito[] getTodosLosDepositos(){
        return new Deposito[]{depCristal, depMineral, depPlasma};
    }
    
    public Deposito getDepCristal() { 
        return depCristal; 
    }
    
    public Deposito getDepMineral() { 
        return depMineral; 
    }
    
    public Deposito getDepPlasma() { 
        return depPlasma; 
    }
    
    public Localizacion getHangar() { 
        return hangar; 
    }
    
    public Localizacion getBaseSaqueadores() { 
        return baseSaqueadores; 
    }
    public Localizacion getZonaRecuperacion() { 
        return zonaRecuperacion; 
    }

    // Getters de los contadores
    public AtomicInteger getDelegadosActivos() { 
        return delegadosActivos; 
    }
    
    public AtomicInteger getPatrullasActivas() { 
        return patrullasActivas; 
    }
    
    public AtomicInteger getSaqueadoresActivos() { 
        return saqueadoresActivos; 
    }
    
    public RegistroEspacial getRegistro() {
        return registro;
    }   
    
}
