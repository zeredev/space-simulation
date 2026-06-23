
package Main;

import Controladores.*;
import Localizaciones.SistemaFederal;
import InterfazInicio.*;
import ModuloRemoto.MonitorRemotoImp;

/**
 *
 * @author zerep
 */
public class EspacioPECLEx2026 {

    public static void main(String[] args) {
           // 1. Encendemos la pantalla 
        Interfaz gui = new Interfaz();
        gui.setVisible(true);

        // 2. Creamos el sistema
        SistemaFederal sistema = new SistemaFederal(gui);

        // 3. Instanciamos los tres controladores 
        ControladorDelegados controladorDelegados = new ControladorDelegados(sistema);
        ControladorSaqueadores controladorSaqueadores = new ControladorSaqueadores(sistema);
        ControladorRefuerzos controladorRefuerzos = new ControladorRefuerzos(sistema);
        ActualizadorGUI actualizador = new ActualizadorGUI(sistema, gui);
        actualizador.start();

        // 4. Arrancamos la simulación
        controladorDelegados.start();
        controladorSaqueadores.start();
        controladorRefuerzos.start();
        
        try {
            java.rmi.registry.LocateRegistry.createRegistry(10999);

            MonitorRemotoImp monitorServer = new MonitorRemotoImp(sistema);

            java.rmi.Naming.rebind("rmi://localhost:10999/MonitorFederal", monitorServer);
            
            System.out.println(">>> SERVIDOR RMI: Emisi0n activada en rmi://localhost:10999/MonitorFederal");
        } catch (Exception e) {
            System.err.println("!!! ERROR RMI: No se pudo iniciar el servidor remoto.");
            e.printStackTrace();
        }
    }
}

 
