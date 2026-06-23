
package Entidades;

import Localizaciones.*;

/**
 *
 * @author zerep
 */
public class DelegadoComercial extends Thread {
    private String idDelegado;
    private SistemaFederal sistema;
    private int cantidadExtraida;
    private String tipoRecurso;

    public DelegadoComercial(String idDelegado, SistemaFederal sistema) {
        this.idDelegado = idDelegado;
        this.sistema = sistema;
        this.cantidadExtraida = 0;
    }

    @Override
    public void run() {
        while (true) {
            try {
                sistema.getRegistro().escribirFichero(idDelegado + " preparando solicitud en Centro de Coordinación.");
                sistema.entrarCentroCoordinacion(idDelegado);
                try {
                    Thread.sleep(generarAleatorio(2000, 4000));
                } finally {
                    sistema.salirCentroCoordinacion(idDelegado);
                }

                Planeta planetaDestino = seleccionarPlanetaYRecurso();
                sistema.getRegistro().escribirFichero(idDelegado + " viaja a " + planetaDestino.getNombre() + " a por " + tipoRecurso + ".");

                planetaDestino.entrarDelegado(this);
                boolean fueAtacado = false;
                try {
                    sistema.getRegistro().escribirFichero(idDelegado + " empieza a extraer en " + planetaDestino.getNombre());
                    Thread.sleep(generarAleatorio(3000, 5000));
                    
                    cantidadExtraida = generarAleatorio(10, 25);
                    sistema.getRegistro().escribirFichero(idDelegado + " extrajo " + cantidadExtraida + " de " + tipoRecurso + " en " + planetaDestino.getNombre());
                } catch (InterruptedException e) {
                    sistema.getRegistro().escribirFichero("ALERTA: " + idDelegado + " fue expulsado de " + planetaDestino.getNombre() + " por un ataque.");
                    cantidadExtraida = 0; 
                    fueAtacado = true;
                } finally {
                    planetaDestino.salirDelegado(this);
                }
                
                if (fueAtacado) {
                    irZonaRecuperacion(); 
                    continue; 
                }
                
                Deposito depositoDestino = obtenerDepositoCorrespondiente();
                sistema.getRegistro().escribirFichero(idDelegado + " llega al " + depositoDestino.getNombre() + " con " + cantidadExtraida + " unidades.");
                
                depositoDestino.entrarADepositar(this); 
                try {
                    depositoDestino.almacenarRecurso(this, cantidadExtraida);
                    
                    Thread.sleep(generarAleatorio(2000, 3000));
                    sistema.getRegistro().escribirFichero(idDelegado + " deposito con exito. " + depositoDestino.getNombre() + " tiene: " + depositoDestino.getCantidadActual() + " unidades.");
                }finally {
                    depositoDestino.salirDeDepositar(this);
                    cantidadExtraida = 0; 
                }

                } catch (InterruptedException e) {
                sistema.getRegistro().escribirFichero(idDelegado + " finalizo su jornada abruptamente.");
                }
        }
    }

    private void irZonaRecuperacion() throws InterruptedException {
        sistema.getRegistro().escribirFichero(idDelegado + " entra a la Zona de Recuperacion.");
        
        sistema.entrarRecuperacion(idDelegado);
        try {
            Thread.sleep(generarAleatorio(10000, 15000));
        } finally {
            sistema.salirRecuperacion(idDelegado);
        }
        
        sistema.getRegistro().escribirFichero(idDelegado + " se ha recuperado y vuelve al trabajo.");
    }

    private Planeta seleccionarPlanetaYRecurso() {
        int eleccion = (int) (Math.random() * 3); 
        Planeta[] opciones;

        if (eleccion == 0) {
            tipoRecurso = "Cristal";
            opciones = sistema.getPlanetasConCristales();
            return opciones[(int) (Math.random() * opciones.length)]; 
        } else if (eleccion == 1) {
            tipoRecurso = "Mineral";
            opciones = sistema.getPlanetasConMinerales();
            return opciones[(int) (Math.random() * opciones.length)]; 
        } else {
            tipoRecurso = "Plasma";
            return sistema.getPlanetaConPlasma(); 
        }
    }

    private Deposito obtenerDepositoCorrespondiente() {
        switch (tipoRecurso) {
            case "Cristal": return sistema.getDepCristal();
            case "Mineral": return sistema.getDepMineral();
            case "Plasma":  return sistema.getDepPlasma();
            default: return null;
        }
    }

    private int generarAleatorio(int min, int max) {
        return min + (int) (Math.random() * ((max - min) + 1));
    }

    public String getIdDelegado() { 
        return idDelegado; 
    }
}