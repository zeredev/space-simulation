
package ModuloRemoto;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author zerep
 */
public interface MonitorRemoto extends Remote{
    AtomicInteger getTotalPatrullas() throws RemoteException;
    int getDelegadosEnCoordinacion() throws RemoteException;
    
    // Estos métodos pueden devolver un String formateado para que el cliente solo tenga que pintarlo
    String getInfoDelegadosPlanetas() throws RemoteException;
    String getInfoDelegadosDepositos() throws RemoteException;
    String getInfoPatrullasZonas() throws RemoteException;
    
    int getDelegadosEnRecuperacion() throws RemoteException;
    int getPatrullasEnRecuperacion() throws RemoteException;
    int getSaqueadoresEnBase() throws RemoteException;
    
    String getEstadoRecursos() throws RemoteException;
    
    // --- OPERACIONES (BOTONERA) ---
    // Recibe el nombre o tipo del depósito que queremos vaciar
    void vaciarDepositoExterno(String tipoDeposito) throws RemoteException;
}
