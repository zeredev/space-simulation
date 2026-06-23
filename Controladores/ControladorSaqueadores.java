
package Controladores;

import Entidades.Saqueador;
import Localizaciones.SistemaFederal;

/**
 *
 * @author zerep
 */
public class ControladorSaqueadores extends Thread{
    private SistemaFederal sistema;
    private int idSaqueador = 1;

    public ControladorSaqueadores(SistemaFederal sistema) {
        this.sistema = sistema;
    }

    @Override
    public void run() {
        try {
            while (true) {
                int tiempoEspera = 10000 + (int) (Math.random() * 10001);
                Thread.sleep(tiempoEspera);
                
                if (sistema.getSaqueadoresActivos().get() < 40) {
                    crearSaqueador();
                }
            }
        } catch (InterruptedException e) {
            System.out.println("Controlador de Saqueadores detenido.");
        }
    }

    private void crearSaqueador() {
        String idFormateado = String.format("S%03d", idSaqueador++);
        Saqueador nuevoSaqueador = new Saqueador(idFormateado, sistema);
        nuevoSaqueador.start();
        sistema.getSaqueadoresActivos().incrementAndGet();
        System.out.println("Saqueador " + idFormateado + " generado");
    }
}
