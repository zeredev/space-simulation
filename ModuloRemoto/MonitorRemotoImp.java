
package ModuloRemoto;

import Localizaciones.*;
import java.rmi.*;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author zerep
 */
public class MonitorRemotoImp extends UnicastRemoteObject implements MonitorRemoto{
    private SistemaFederal sistema;

    public MonitorRemotoImp(SistemaFederal sistema) throws RemoteException {
        super(); 
        this.sistema = sistema;
    }

    @Override
    public AtomicInteger getTotalPatrullas() throws RemoteException {
        return sistema.getPatrullasActivas(); 
    }

    @Override
    public int getDelegadosEnCoordinacion() throws RemoteException {
        return sistema.getCantidadDelegadosEnCoordinacion(); 
    }

    @Override
    public String getInfoDelegadosPlanetas() throws RemoteException {
        StringBuilder info = new StringBuilder();
        for (Planeta p : sistema.getTodosLosPlanetas()) {
            info.append(p.getNombre()).append(": ").append(p.getDelegadosEnZona().size()).append(" delegados\n");
        }
        return info.toString();
    }

    @Override
    public String getInfoDelegadosDepositos() throws RemoteException {
        StringBuilder info = new StringBuilder();
        info.append("Cristal: ").append(sistema.getDepCristal().getDelegadosDentro()).append(" delegados\n");
        info.append("Mineral: ").append(sistema.getDepMineral().getDelegadosDentro()).append(" delegados\n");
        info.append("Plasma: ").append(sistema.getDepPlasma().getDelegadosDentro()).append(" delegados\n");
        return info.toString();
    }

    @Override
    public String getInfoPatrullasZonas() throws RemoteException {
        StringBuilder info = new StringBuilder();
        for (Planeta p : sistema.getTodosLosPlanetas()) {
            info.append(p.getNombre()).append(": ").append(p.getPatrullasEnZona().size()).append(" patrullas\n");
        }
        return info.toString();
    }

    @Override
    public int getDelegadosEnRecuperacion() throws RemoteException {
        return sistema.getCantidadDelegadosEnRecuperacion();
    }

    @Override
    public int getPatrullasEnRecuperacion() throws RemoteException {
        return sistema.getCantidadPatrullasEnRecuperacion(); 
    }

    @Override
    public int getSaqueadoresEnBase() throws RemoteException {
        return sistema.getCantidadSaqueadoresEnBase(); 
    }

    @Override
    public String getEstadoRecursos() throws RemoteException {
        return "Cristal: " + sistema.getDepCristal().getCantidadActual() + " | " +
               "Mineral: " + sistema.getDepMineral().getCantidadActual() + " | " +
               "Plasma: " + sistema.getDepPlasma().getCantidadActual();
    }

    @Override
    public void vaciarDepositoExterno(String tipoDeposito) throws RemoteException {
        // La botonera del cliente llama aquí
        if (tipoDeposito.equalsIgnoreCase("CRISTAL")) {
            sistema.getDepCristal().vaciar();
        } else if (tipoDeposito.equalsIgnoreCase("MINERAL")) {
            sistema.getDepMineral().vaciar();
        } else if (tipoDeposito.equalsIgnoreCase("PLASMA")) {
            sistema.getDepPlasma().vaciar();
        }
        sistema.getRegistro().escribirFichero("ORDEN EXTERNA: Vaciado manual del depósito de " + tipoDeposito);
    }
}
