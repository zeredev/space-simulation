
package Controladores;

import Entidades.DelegadoComercial;
import Localizaciones.SistemaFederal;

/**
 *
 * @author zerep
 */
public class ControladorDelegados extends Thread{
    private SistemaFederal sistema;
    private int idDelegado = 1;

    public ControladorDelegados(SistemaFederal sistema) {
        this.sistema = sistema;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < 10; i++) {
                crearDelegado();
                Thread.sleep(2000);
            }
            while (true) {
                boolean alertaCristal = sistema.getDepCristal().estaEnDesabastecimiento();
                boolean alertaMineral = sistema.getDepMineral().estaEnDesabastecimiento();
                boolean alertaPlasma = sistema.getDepPlasma().estaEnDesabastecimiento();

                if ((alertaCristal || alertaMineral || alertaPlasma) && sistema.getDelegadosActivos().get() < 20) {
                    crearDelegado();
                    Thread.sleep(2000); 
                } else {
                    Thread.sleep(1000); 
                }
            }
        } catch (InterruptedException e) {
            System.out.println("Controlador de Delegados en reposo.");
        }
    }

    private void crearDelegado() {
        String idFormateado = String.format("D%03d", idDelegado++);
        DelegadoComercial nuevoDelegado = new DelegadoComercial(idFormateado, sistema);
        nuevoDelegado.start();
        sistema.getDelegadosActivos().incrementAndGet();
        System.out.println("Delegado " + idFormateado + " generado. Total de Delegados activos: " + sistema.getDelegadosActivos().get());
    }
}
