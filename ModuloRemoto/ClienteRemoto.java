
package ModuloRemoto;

import java.awt.*;
import java.rmi.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.TitledBorder;

/**
 *
 * @author zerep
 */
public class ClienteRemoto extends javax.swing.JFrame {
    
    private MonitorRemoto monitor;

    // --- PALETA DE COLORES ---
    private final Color COLOR_FONDO = Color.BLACK; // Negro/verde hiper oscuro
    private final Color COLOR_VERDE_TEXTO = new Color(50, 255, 100); 
    private final Color COLOR_VERDE_OSCURO = new Color(20, 80, 30);
    
    // --- FUENTES ---
    private final Font FONT_TITULOS = new Font("Monospaced", Font.BOLD, 12);
    private final Font FONT_NUMEROS = new Font("Monospaced", Font.BOLD, 28);
    private final Font FONT_PEQUENA = new Font("Monospaced", Font.PLAIN, 11);

    // --- COMPONENTES VISUALES ---
    // Recursos
    private JProgressBar pbCristal, pbMineral, pbPlasma;
    private JLabel lblNumCristal, lblNumMineral, lblNumPlasma;
    
    // Contadores Generales
    private JLabel lblTotalPatrullas, lblCCFederal, lblSaqueadores;
    
    // Arrays para planetas y depósitos
    private JLabel[] lblPlanetasDel = new JLabel[5];
    private JLabel[] lblPlanetasPat = new JLabel[5];
    private JLabel[] lblDepositosDel = new JLabel[3];
    
    // Recuperación
    private JLabel lblRecupDel, lblRecupPat;
    
    // Reloj
    private JLabel lblUltimaAct;

    public ClienteRemoto() {
        setTitle("MÓDULO DE ACCESO REMOTO - FEDERACIÓN UNIDA DE PLANETAS");
        setSize(1400, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(COLOR_FONDO);
        
        // El layout principal será un cajón con 4 filas
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));
        panelPrincipal.setBackground(COLOR_FONDO);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Construimos las 4 filas
        panelPrincipal.add(crearFilaSuperior());
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 10))); // Espaciador
        panelPrincipal.add(crearFilaMedioArriba());
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 10)));
        panelPrincipal.add(crearFilaMedioAbajo());
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 10)));
        panelPrincipal.add(crearFilaInferior());

        add(panelPrincipal, BorderLayout.CENTER);

        // Inicio RMI
        conectarRMI();
        iniciarActualizacionAutomatica();
    }


    private JPanel crearFilaSuperior() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COLOR_FONDO);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 5, 0, 5);
        gbc.weighty = 1.0;

        // 1. RECURSOS
        JPanel pRecursos = crearCajaRetro("RECURSOS ALMACENADOS");
        pRecursos.setLayout(new GridLayout(3, 1, 5, 5));
        
        // Crear las 3 barras (Asumo capacidades de tu imagen: 250, 200, 150)
        JPanel pC = crearFilaRecurso("💎 CRISTAL ENERGÉTICO", 250);
        pbCristal = (JProgressBar) pC.getComponent(1);
        lblNumCristal = (JLabel) pC.getComponent(2);
        
        JPanel pM = crearFilaRecurso("🪨 MINERAL METÁLICO", 200);
        pbMineral = (JProgressBar) pM.getComponent(1);
        lblNumMineral = (JLabel) pM.getComponent(2);
        
        JPanel pP = crearFilaRecurso("🟢 PLASMA COMBUSTIBLE", 150);
        pbPlasma = (JProgressBar) pP.getComponent(1);
        lblNumPlasma = (JLabel) pP.getComponent(2);

        pRecursos.add(pC); pRecursos.add(pM); pRecursos.add(pP);
        
        // 2. CONTADORES MEDIOS
        JPanel pContadores = new JPanel(new GridLayout(2, 1, 0, 10));
        pContadores.setBackground(COLOR_FONDO);
        
        JPanel pPatTotales = crearCajaRetro("PATRULLAS TOTALES EN EL SISTEMA");
        lblTotalPatrullas = crearNumeroGrande("0");
        pPatTotales.add(lblTotalPatrullas);
        
        JPanel pCC = crearCajaRetro("DELEGADOS EN EL CENTRO DE COOR. FEDERAL");
        lblCCFederal = crearNumeroGrande("0");
        pCC.add(lblCCFederal);
        
        pContadores.add(pPatTotales);
        pContadores.add(pCC);

        // 3. SAQUEADORES
        JPanel pSaqueadores = crearCajaRetro("SAQUEADORES EN BASE");
        pSaqueadores.setLayout(new BorderLayout());
        JLabel lblCalavera = new JLabel("☠️", SwingConstants.CENTER);
        lblCalavera.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        lblCalavera.setForeground(COLOR_VERDE_TEXTO);
        lblSaqueadores = crearNumeroGrande("0");
        pSaqueadores.add(lblCalavera, BorderLayout.CENTER);
        pSaqueadores.add(lblSaqueadores, BorderLayout.SOUTH);

        // Añadir a la fila
        gbc.weightx = 0.4; panel.add(pRecursos, gbc);
        gbc.weightx = 0.4; panel.add(pContadores, gbc);
        gbc.weightx = 0.2; panel.add(pSaqueadores, gbc);

        return panel;
    }

    private JPanel crearFilaMedioArriba() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COLOR_FONDO);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; gbc.insets = new Insets(0, 5, 0, 5); gbc.weighty = 1.0;

        // Planetas
        JPanel pPlanetas = crearCajaRetro("DELEGADOS EN CADA PLANETA MINERO");
        pPlanetas.setLayout(new GridLayout(1, 5, 5, 0));
        String[] nombresP = {"CRYON", "VELORA", "FERRUM", "DRAX", "IGNIS"};
        String[] iconosP = {"🪐", "🌍", "🌑", "🔴", "🔥"};
        for (int i = 0; i < 5; i++) {
            JPanel p = crearMiniTarjeta(nombresP[i], iconosP[i]);
            lblPlanetasDel[i] = (JLabel) p.getComponent(2);
            pPlanetas.add(p);
        }

        // Depósitos
        JPanel pDepositos = crearCajaRetro("DELEGADOS EN CADA DEPÓSITO");
        pDepositos.setLayout(new GridLayout(1, 3, 5, 0));
        String[] nombresD = {"DEP. CRISTAL", "DEP. MINERAL", "DEP. PLASMA"};
        String[] iconosD = {"💎", "🪨", "🟢"};
        for (int i = 0; i < 3; i++) {
            JPanel p = crearMiniTarjeta(nombresD[i], iconosD[i]);
            lblDepositosDel[i] = (JLabel) p.getComponent(2);
            pDepositos.add(p);
        }

        gbc.weightx = 0.6; panel.add(pPlanetas, gbc);
        gbc.weightx = 0.4; panel.add(pDepositos, gbc);
        return panel;
    }

    private JPanel crearFilaMedioAbajo() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COLOR_FONDO);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; gbc.insets = new Insets(0, 5, 0, 5); gbc.weighty = 1.0;

        // Planetas Patrullas
        JPanel pPlanetas = crearCajaRetro("PATRULLAS EN CADA ZONA");
        pPlanetas.setLayout(new GridLayout(1, 5, 5, 0));
        String[] nombresP = {"CRYON", "VELORA", "FERRUM", "DRAX", "IGNIS"};
        String[] iconosP = {"🪐", "🌍", "🌑", "🔴", "🔥"};
        for (int i = 0; i < 5; i++) {
            JPanel p = crearMiniTarjeta(nombresP[i], iconosP[i]);
            lblPlanetasPat[i] = (JLabel) p.getComponent(2);
            pPlanetas.add(p);
        }

        // Reparacion
        JPanel pRep = crearCajaRetro("ZONA DE REPARACIÓN Y RECUPERACIÓN");
        pRep.setLayout(new GridLayout(1, 2, 5, 0));
        
        JPanel pRepDel = crearMiniTarjeta("DELEGADOS EN REP.", "🛠️");
        lblRecupDel = (JLabel) pRepDel.getComponent(2);
        
        JPanel pRepPat = crearMiniTarjeta("PATRULLAS EN REP.", "🛡️");
        lblRecupPat = (JLabel) pRepPat.getComponent(2);
        
        pRep.add(pRepDel); pRep.add(pRepPat);

        gbc.weightx = 0.6; panel.add(pPlanetas, gbc);
        gbc.weightx = 0.4; panel.add(pRep, gbc);
        return panel;
    }

    private JPanel crearFilaInferior() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COLOR_FONDO);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; gbc.insets = new Insets(0, 5, 0, 5); gbc.weighty = 1.0;

        // Botonera
        JPanel pBotones = crearCajaRetro("CONTROLES DE VACIADO");
        pBotones.setLayout(new GridLayout(1, 3, 10, 0));
        
        JButton btnCristal = crearBotonRetro("💎⬇ VACIAR CRISTAL");
        JButton btnMineral = crearBotonRetro("🪨⬇ VACIAR MINERAL");
        JButton btnPlasma = crearBotonRetro("🟢⬇ VACIAR PLASMA");
        
        btnCristal.addActionListener(e -> vaciar("CRISTAL"));
        btnMineral.addActionListener(e -> vaciar("MINERAL"));
        btnPlasma.addActionListener(e -> vaciar("PLASMA"));
        
        pBotones.add(btnCristal); pBotones.add(btnMineral); pBotones.add(btnPlasma);

        // Reloj
        JPanel pReloj = crearCajaRetro("");
        pReloj.setLayout(new BorderLayout());
        lblUltimaAct = new JLabel("🕒 ÚLTIMA ACTUALIZACIÓN: --/--/---- --:--:--", SwingConstants.CENTER);
        lblUltimaAct.setFont(FONT_TITULOS);
        lblUltimaAct.setForeground(COLOR_VERDE_TEXTO);
        pReloj.add(lblUltimaAct, BorderLayout.CENTER);

        gbc.weightx = 0.6; panel.add(pBotones, gbc);
        gbc.weightx = 0.4; panel.add(pReloj, gbc);
        return panel;
    }

    private JPanel crearCajaRetro(String titulo) {
        JPanel p = new JPanel();
        p.setBackground(COLOR_FONDO);
        TitledBorder borde = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(COLOR_VERDE_OSCURO, 2), titulo);
        borde.setTitleColor(COLOR_VERDE_TEXTO);
        borde.setTitleFont(FONT_PEQUENA);
        p.setBorder(borde);
        return p;
    }

    private JLabel crearNumeroGrande(String num) {
        JLabel l = new JLabel(num, SwingConstants.CENTER);
        l.setFont(FONT_NUMEROS);
        l.setForeground(COLOR_VERDE_TEXTO);
        return l;
    }

    private JPanel crearMiniTarjeta(String titulo, String icono) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(COLOR_FONDO);
        p.setBorder(BorderFactory.createLineBorder(COLOR_VERDE_OSCURO, 1));
        
        JLabel lTit = new JLabel(titulo, SwingConstants.CENTER);
        lTit.setFont(FONT_PEQUENA); lTit.setForeground(COLOR_VERDE_TEXTO);
        
        JLabel lIcon = new JLabel(icono, SwingConstants.CENTER);
        lIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        
        JLabel lNum = crearNumeroGrande("0");
        
        p.add(lTit, BorderLayout.NORTH);
        p.add(lIcon, BorderLayout.CENTER);
        p.add(lNum, BorderLayout.SOUTH);
        return p;
    }

    private JPanel crearFilaRecurso(String nombre, int max) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(COLOR_FONDO);
        
        JLabel lTit = new JLabel(nombre);
        lTit.setFont(FONT_TITULOS); lTit.setForeground(COLOR_VERDE_TEXTO); lTit.setPreferredSize(new Dimension(170, 20));
        
        JProgressBar pb = new JProgressBar(0, max);
        pb.setBackground(COLOR_VERDE_OSCURO);
        pb.setForeground(COLOR_VERDE_TEXTO);
        pb.setBorderPainted(false);
        
        JLabel lNum = new JLabel("0 / " + max);
        lNum.setFont(FONT_TITULOS); lNum.setForeground(COLOR_VERDE_TEXTO); lNum.setPreferredSize(new Dimension(90, 20));
        lNum.setHorizontalAlignment(SwingConstants.RIGHT);
        
        p.add(lTit, BorderLayout.WEST);
        p.add(pb, BorderLayout.CENTER);
        p.add(lNum, BorderLayout.EAST);
        return p;
    }

    private JButton crearBotonRetro(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(COLOR_FONDO);
        b.setForeground(COLOR_VERDE_TEXTO);
        b.setFont(FONT_TITULOS);
        b.setBorder(BorderFactory.createLineBorder(COLOR_VERDE_TEXTO, 1));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void conectarRMI() {
        try {
            monitor = (MonitorRemoto) Naming.lookup("rmi://localhost:10999/MonitorFederal");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Fallo RMI: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void iniciarActualizacionAutomatica() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
        
        Timer timer = new Timer(500, e -> {
            if (monitor != null) {
                try {
                    // 1. Contadores sueltos
                    lblTotalPatrullas.setText(String.valueOf(monitor.getTotalPatrullas()));
                    lblCCFederal.setText(String.valueOf(monitor.getDelegadosEnCoordinacion()));
                    lblSaqueadores.setText(String.valueOf(monitor.getSaqueadoresEnBase()));
                    lblRecupDel.setText(String.valueOf(monitor.getDelegadosEnRecuperacion()));
                    lblRecupPat.setText(String.valueOf(monitor.getPatrullasEnRecuperacion()));

                    String[] rec = monitor.getEstadoRecursos().split("\\|");
                    actualizarBarra(pbCristal, lblNumCristal, rec[0], 250);
                    if(rec.length > 1) actualizarBarra(pbMineral, lblNumMineral, rec[1], 200);
                    if(rec.length > 2) actualizarBarra(pbPlasma, lblNumPlasma, rec[2], 150);

                    String[] delP = monitor.getInfoDelegadosPlanetas().split("\n");
                    for (int i = 0; i < delP.length && i < 5; i++) lblPlanetasDel[i].setText(extraerNum(delP[i]));

                    String[] delD = monitor.getInfoDelegadosDepositos().split("\n");
                    for (int i = 0; i < delD.length && i < 3; i++) lblDepositosDel[i].setText(extraerNum(delD[i]));

                    String[] patP = monitor.getInfoPatrullasZonas().split("\n");
                    for (int i = 0; i < patP.length && i < 5; i++) lblPlanetasPat[i].setText(extraerNum(patP[i]));

                    // Actualizar Reloj
                    lblUltimaAct.setText("🕒 ÚLTIMA ACTUALIZACIÓN: " + sdf.format(new Date()));

                } catch (Exception ex) {
                    lblUltimaAct.setText("❌ ERROR DE CONEXIÓN RMI");
                }
            }
        });
        timer.start();
    }
    
    // Método para rellenar las barras de progreso
    private void actualizarBarra(JProgressBar pb, JLabel lbl, String texto, int max) {
        try {
            int num = Integer.parseInt(extraerNum(texto));
            pb.setValue(num);
            lbl.setText(num + " / " + max);
        } catch (Exception ignore){}
    }

    private String extraerNum(String texto) {
        return texto.replaceAll("[^0-9]", ""); 
    }

    private void vaciar(String tipo) {
        if (monitor != null) {
            try {
                monitor.vaciarDepositoExterno(tipo);
            } catch (Exception ex) {}
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents


    public static void main(String args[]) {
       
        java.awt.EventQueue.invokeLater(() -> new ClienteRemoto().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
