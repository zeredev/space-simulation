
package InterfazInicio;

import Localizaciones.*;
import javax.swing.SwingUtilities;

/**
 *
 * @author zerep
 */
public class ActualizadorGUI extends Thread{
    private SistemaFederal sistema;
    private Interfaz gui;

    public ActualizadorGUI(SistemaFederal sistema, Interfaz gui) {
        this.sistema = sistema;
        this.gui = gui;
    }

    @Override
    public void run() {
        while (true) {
            try {
                int totalCristal = sistema.getDepCristal().getCantidadActual();
                int totalMineral = sistema.getDepMineral().getCantidadActual();
                int totalPlasma = sistema.getDepPlasma().getCantidadActual();
                gui.actualizarRecursoGlobal(totalCristal, totalMineral, totalPlasma);

                actualizarDatosDeposito(sistema.getDepCristal(), "CRISTAL", 250);
                actualizarDatosDeposito(sistema.getDepMineral(), "MINERAL", 200);
                actualizarDatosDeposito(sistema.getDepPlasma(), "PLASMA", 150);

                for (Planeta p : sistema.getTodosLosPlanetas()) {
                    String estado = p.estaBajoAtaque() ? "ATAQUE" : "LIBRE";
                    int delegadosDentro = p.getDelegadosEnZona().size(); 
                    int patrullasDentro = p.getPatrullasEnZona().size();
                    int enCola = p.getColaDelegados(); 
                    
                    gui.actualizarPlaneta(p.getNombre(), delegadosDentro, enCola, patrullasDentro, estado);
                }


                int saqueadoresTotales = sistema.getSaqueadoresActivos().get();
                int delegadosTotales = sistema.getDelegadosActivos().get();
                
                String estadoRefuerzos = (totalCristal >= 150 && totalMineral >= 100 && totalPlasma >= 75) ? "ACTIVO" : "INACTIVO";
                
                int saqEnBase = sistema.getCantidadSaqueadoresEnBase();
                int saqAtacando = sistema.getCantidadSaqueadoresAtacando();
                String alertasActivas = sistema.getTextoAtaquesActivos();
                

                gui.actualizarFuerzasDerecha(
                    estadoRefuerzos, 
                    "Patrullas activas: " + sistema.getPatrullasActivas().get(), 
                    saqEnBase,       
                    saqAtacando,     
                    saqueadoresTotales, 
                    alertasActivas
                );

                String textoCoordinacion = sistema.getTextoCentroCoordinacion();
                String textoHangar = sistema.getTextoHangar();
                String textoRecuperacion = sistema.getTextoRecuperacion();
                String textoBaseSaqueadores = sistema.getTextoBaseSaqueadores();
                
                gui.actualizarListasPaneles(textoCoordinacion, textoHangar, textoRecuperacion, textoBaseSaqueadores);
                
                Thread.sleep(500);

            } catch (InterruptedException e) {
                System.out.println("Actualizador de Interfaz detenido.");
                break;
            } catch (Exception e) {
            }
        }
    }

    private void actualizarDatosDeposito(Deposito dep, String tipo, int max) {
        gui.actualizarDeposito(tipo, dep.getCantidadActual(), max, dep.getDelegadosDentro(), dep.getColaDelegados());
    }
    
}
