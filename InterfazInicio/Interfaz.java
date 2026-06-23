
package InterfazInicio;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.HashMap;   

/**
 *
 * @author zerep
 */
public class Interfaz extends JFrame {
    
    // Paleta de colores estilo terminal
    private final Color FONDO = Color.BLACK;
    private final Color TEXTO_VERDE = new Color(50, 255, 100);
    private final Color TEXTO_ROJO = Color.RED;
    private final Font FUENTE_TERMINAL = new Font("Monospaced", Font.PLAIN, 12);
    private final Font FUENTE_TITULOS = new Font("Monospaced", Font.BOLD, 14);

    // --- ATRIBUTOS DE ACTUALIZACIÓN EN TIEMPO REAL ---
    // Recursos Globales
    private JLabel lblResCristal, lblResMineral, lblResPlasma;
    
    // Centro de Coordinación
    private JTextArea areaCoordinacion;
    
    // Depósitos
    private JLabel lblDepCristalCant, lblDepCristalDep, lblDepCristalEsp;
    private JLabel lblDepMineralCant, lblDepMineralDep, lblDepMineralEsp;
    private JLabel lblDepPlasmaCant, lblDepPlasmaDep, lblDepPlasmaEsp;
    
    // Zonas Bajas
    private JTextArea areaHangar, areaRecuperacion, areaBaseSaqueadores;
    
    // Columna Derecha
    private JLabel lblRefuerzosEstado;
    private JTextArea areaPatrullas;
    private JLabel lblSaqueadoresBase, lblSaqueadoresAtacando, lblSaqueadoresCola, lblSaqueadoresTotal;
    private JTextArea areaAtaques;
    private JTextArea areaRegistro;

    // Diccionario para localizar las etiquetas de cada planeta rápidamente
    private HashMap<String, JLabel[]> planetaLabels = new HashMap<>();
    
    /**
     * Creates new form Interfaz
     */
    public Interfaz() {
        super("GALACTIC RESOURCE CONTROL SYSTEM v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 850);
        getContentPane().setBackground(FONDO);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; // Que ocupen todo el alto y ancho disponible
        gbc.insets = new Insets(15, 5, 5, 15); // Margen de 10px entre columnas
        gbc.weighty = 1.0;

        JPanel columnaIzquierda = crearPanelBase();
        JPanel columnaCentral = crearPanelBase();
        JPanel columnaDerecha = crearPanelBase();
        
        columnaIzquierda.setPreferredSize(new Dimension(0, 0));
        columnaCentral.setPreferredSize(new Dimension(0, 0));
        columnaDerecha.setPreferredSize(new Dimension(0, 0));

        construirColumnaIzquierda(columnaIzquierda);
        construirColumnaCentral(columnaCentral);
        construirColumnaDerecha(columnaDerecha);
        
        gbc.gridx = 0;
        gbc.weightx = 0.30; 
        add(columnaIzquierda, gbc);

        // Columna Central: 45% del ancho
        gbc.gridx = 1;
        gbc.weightx = 0.45; 
        add(columnaCentral, gbc);

        // Columna Derecha: 20% del ancho
        gbc.gridx = 2;
        gbc.weightx = 0.25; 
        add(columnaDerecha, gbc);

        setLocationRelativeTo(null);
    }
    
    public void actualizarRecursoGlobal(int cristal, int mineral, int plasma) {
        SwingUtilities.invokeLater(() -> {
            lblResCristal.setText(cristal + " / 250");
            lblResMineral.setText(mineral + " / 200");
            lblResPlasma.setText(plasma + " / 150");
        });
    }
    
    public void actualizarPlaneta(String nombre, int delegados, int cola, int patrullas, String estado) {
        SwingUtilities.invokeLater(() -> {
            JLabel[] labels = planetaLabels.get(nombre.toUpperCase());
            if (labels != null) {
                labels[0].setText("Delegados: " + delegados + " / 4 | Cola: " + cola);
                labels[1].setText("Patrullas: " + patrullas + " / 3");
                labels[2].setText("Estado: " + estado);
                if (estado.equalsIgnoreCase("ATAQUE")) {
                    labels[2].setForeground(TEXTO_ROJO);
                } else {
                    labels[2].setForeground(TEXTO_VERDE);
                }
            }
        });
    }
    
    public void actualizarDeposito(String tipo, int actual, int max, int depositando, int esperando) {
        SwingUtilities.invokeLater(() -> {
            if (tipo.equalsIgnoreCase("CRISTAL")) {
                lblDepCristalCant.setText(String.valueOf(actual)); // Solo ponemos el número
                lblDepCristalDep.setText("Depositando: " + depositando + " / 3");
                lblDepCristalEsp.setText("Esperando: " + esperando);
            } else if (tipo.equalsIgnoreCase("MINERAL")) {
                lblDepMineralCant.setText(String.valueOf(actual));
                lblDepMineralDep.setText("Depositando: " + depositando + " / 3");
                lblDepMineralEsp.setText("Esperando: " + esperando);
            } else if (tipo.equalsIgnoreCase("PLASMA")) {
                lblDepPlasmaCant.setText(String.valueOf(actual));
                lblDepPlasmaDep.setText("Depositando: " + depositando + " / 3");
                lblDepPlasmaEsp.setText("Esperando: " + esperando);
            }
        });
    }
    
    public void actualizarListasPaneles(String coord, String hangar, String recup, String base) {
        SwingUtilities.invokeLater(() -> {
            
            // OJO: Asegúrate de que tu variable de la caja central se llama 'areaCoordinacion'. 
            // Si le pusiste otro nombre al crearla, pon el tuyo aquí.
            if (areaCoordinacion != null && coord != null) {
                areaCoordinacion.setText(coord);
            }
            if (areaHangar != null && hangar != null) {
                areaHangar.setText(hangar);
            }
            if (areaRecuperacion != null && recup != null) {
                areaRecuperacion.setText(recup);
            }
            if (areaBaseSaqueadores != null && base != null) {
                areaBaseSaqueadores.setText(base);
            }
        });
    }

    public void actualizarFuerzasDerecha(String estadoRefuerzos, String listaPatrullas, int sBase, int sAtacando, int sTotal, String listaAtaques) {
        SwingUtilities.invokeLater(() -> {
            lblRefuerzosEstado.setText("ESTADO: " + estadoRefuerzos);
            areaPatrullas.setText(listaPatrullas);
            lblSaqueadoresBase.setText("En base: " + sBase);
            lblSaqueadoresAtacando.setText("Atacando: " + sAtacando);
            lblSaqueadoresTotal.setText("Total saqueadores: " + sTotal + " / 40");
            areaAtaques.setText(listaAtaques);
        });
    }

    public void escribirEnRegistro(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            areaRegistro.append(mensaje + "\n");
            areaRegistro.setCaretPosition(areaRegistro.getDocument().getLength());
        });
    }
    
    private void construirColumnaIzquierda(JPanel panel) {
        panel.setLayout(new BorderLayout(0, 10));

        JPanel panelPlanetas = crearPanelConBorde("PLANETAS MINEROS");
        panelPlanetas.setLayout(new GridLayout(5, 1, 0, 5));
        
        String[] nombresPlanetas = {"CRYON", "VELORA", "FERRUM", "DRAX", "IGNIS"};
        for (String nombre : nombresPlanetas) {
            panelPlanetas.add(registrarYCrearCajaPlaneta(nombre));
        }

        JPanel panelRegistro = crearPanelConBorde("REGISTRO DE EVENTOS");
        panelRegistro.setLayout(new BorderLayout());
        areaRegistro = crearAreaTextoArea();
        areaRegistro.setText("Sistemas listos.\n");
        panelRegistro.add(new JScrollPane(areaRegistro), BorderLayout.CENTER);

        panel.add(panelPlanetas, BorderLayout.NORTH);
        panel.add(panelRegistro, BorderLayout.CENTER);
    }
    
    private void construirColumnaCentral(JPanel panel) {
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; 
        gbc.insets = new Insets(5, 0, 5, 0);  
        gbc.weightx = 1.0;                  

        // 1. RECURSOS FEDERALES (Vuelven arriba, ocupan poco alto: 10%)
        JPanel panelRecursos = crearPanelConBorde("RECURSOS FEDERALES");
        panelRecursos.setLayout(new GridLayout(1, 3, 10, 0));
        
        // Creamos una fuente específica más grande y llamativa para estos números
        Font fuenteGigante = new Font("Monospaced", Font.BOLD, 32); 
        
        JPanel pC = crearPanelConBorde("CRISTAL ENERGETICO"); 
        pC.setLayout(new BorderLayout()); // Usamos BorderLayout para centrar fácilmente
        lblResCristal = crearEtiqueta("0 / 250"); 
        lblResCristal.setFont(fuenteGigante);
        lblResCristal.setHorizontalAlignment(SwingConstants.CENTER); // Centramos el texto
        pC.add(lblResCristal, BorderLayout.CENTER); 
        panelRecursos.add(pC);
        
        JPanel pM = crearPanelConBorde("MINERAL METALICO"); 
        pM.setLayout(new BorderLayout());
        lblResMineral = crearEtiqueta("0 / 200"); 
        lblResMineral.setFont(fuenteGigante);
        lblResMineral.setHorizontalAlignment(SwingConstants.CENTER);
        pM.add(lblResMineral, BorderLayout.CENTER); 
        panelRecursos.add(pM);
        
        JPanel pP = crearPanelConBorde("PLASMA COMBUSTIBLE"); 
        pP.setLayout(new BorderLayout());
        lblResPlasma = crearEtiqueta("0 / 150"); 
        lblResPlasma.setFont(fuenteGigante);
        lblResPlasma.setHorizontalAlignment(SwingConstants.CENTER);
        pP.add(lblResPlasma, BorderLayout.CENTER); 
        panelRecursos.add(pP);
        
        gbc.gridy = 0;
        gbc.weighty = 0.10; 
        panel.add(panelRecursos, gbc);

        // 2. CENTRO DE COORDINACIÓN FEDERAL (25%)
        JPanel panelCoordinacion = crearPanelConBorde("CENTRO DE COORDINACION FEDERAL");
        panelCoordinacion.setLayout(new BorderLayout());
        areaCoordinacion = crearAreaTextoArea();
        panelCoordinacion.add(new JScrollPane(areaCoordinacion), BorderLayout.CENTER);
        
        gbc.gridy = 1;
        gbc.weighty = 0.25; 
        panel.add(panelCoordinacion, gbc);

        // 3. DEPÓSITOS (Se reduce el alto a 30% y se juntan los textos arriba)
        JPanel panelDepositos = crearPanelConBorde("DEPOSITOS");
        panelDepositos.setLayout(new GridLayout(1, 3, 10, 0));
        
        // Creamos una fuente gigante para los números del centro (puedes subir el 48 si los quieres más grandes)
        Font fuenteNumerosGigantes = new Font("Monospaced", Font.BOLD, 48); 
        
        // --- DEPÓSITO DE CRISTAL ---
        JPanel dC = crearPanelConBorde("DEP. CRISTAL"); 
        dC.setLayout(new BorderLayout()); // BorderLayout para separar centro y abajo
        
        lblDepCristalCant = crearEtiqueta("0"); 
        lblDepCristalCant.setFont(fuenteNumerosGigantes);
        lblDepCristalCant.setHorizontalAlignment(SwingConstants.CENTER);
        dC.add(lblDepCristalCant, BorderLayout.CENTER); // Número gigante al centro
        
        JPanel inC = crearPanelBase(); 
        inC.setLayout(new GridLayout(2,1)); // Panel inferior con 2 filas
        lblDepCristalDep = crearEtiqueta("Depositando: 0 / 3"); 
        lblDepCristalDep.setHorizontalAlignment(SwingConstants.CENTER);
        lblDepCristalEsp = crearEtiqueta("Esperando: 0"); 
        lblDepCristalEsp.setHorizontalAlignment(SwingConstants.CENTER);
        inC.add(lblDepCristalDep); 
        inC.add(lblDepCristalEsp); 
        dC.add(inC, BorderLayout.SOUTH); // Textos empujados al sur
        
        panelDepositos.add(dC);
        
        // --- DEPÓSITO DE MINERAL ---
        JPanel dM = crearPanelConBorde("DEP. MINERAL"); 
        dM.setLayout(new BorderLayout());
        
        lblDepMineralCant = crearEtiqueta("0"); 
        lblDepMineralCant.setFont(fuenteNumerosGigantes);
        lblDepMineralCant.setHorizontalAlignment(SwingConstants.CENTER);
        dM.add(lblDepMineralCant, BorderLayout.CENTER);
        
        JPanel inM = crearPanelBase(); 
        inM.setLayout(new GridLayout(2,1)); 
        lblDepMineralDep = crearEtiqueta("Depositando: 0 / 3"); 
        lblDepMineralDep.setHorizontalAlignment(SwingConstants.CENTER);
        lblDepMineralEsp = crearEtiqueta("Esperando: 0"); 
        lblDepMineralEsp.setHorizontalAlignment(SwingConstants.CENTER);
        inM.add(lblDepMineralDep); 
        inM.add(lblDepMineralEsp); 
        dM.add(inM, BorderLayout.SOUTH); 
        
        panelDepositos.add(dM);
        
        // --- DEPÓSITO DE PLASMA ---
        JPanel dP = crearPanelConBorde("DEP. PLASMA"); 
        dP.setLayout(new BorderLayout());
        
        lblDepPlasmaCant = crearEtiqueta("0"); 
        lblDepPlasmaCant.setFont(fuenteNumerosGigantes);
        lblDepPlasmaCant.setHorizontalAlignment(SwingConstants.CENTER);
        dP.add(lblDepPlasmaCant, BorderLayout.CENTER);
        
        JPanel inP = crearPanelBase(); 
        inP.setLayout(new GridLayout(2,1)); 
        lblDepPlasmaDep = crearEtiqueta("Depositando: 0 / 3"); 
        lblDepPlasmaDep.setHorizontalAlignment(SwingConstants.CENTER);
        lblDepPlasmaEsp = crearEtiqueta("Esperando: 0"); 
        lblDepPlasmaEsp.setHorizontalAlignment(SwingConstants.CENTER);
        inP.add(lblDepPlasmaDep); 
        inP.add(lblDepPlasmaEsp); 
        dP.add(inP, BorderLayout.SOUTH); 
        
        panelDepositos.add(dP);
        
        gbc.gridy = 2;
        gbc.weighty = 0.30;
        panel.add(panelDepositos, gbc);

        // 4. ZONAS BAJAS (35%)
        JPanel panelZonasBajas = crearPanelBase();
        panelZonasBajas.setLayout(new GridLayout(1, 3, 10, 0));
        
        JPanel hP = crearPanelConBorde("HANGAR PATRULLAS");
        hP.setLayout(new BorderLayout()); // <--- ¡CLAVE PARA QUE SE VEA!
        areaHangar = crearAreaTextoArea(); 
        hP.add(new JScrollPane(areaHangar), BorderLayout.CENTER); // Añadir al CENTER
        panelZonasBajas.add(hP);
        
        JPanel zR = crearPanelConBorde("ZONA RECUPERACION");
        zR.setLayout(new BorderLayout()); // <--- ¡CLAVE!
        areaRecuperacion = crearAreaTextoArea(); 
        zR.add(new JScrollPane(areaRecuperacion), BorderLayout.CENTER);
        panelZonasBajas.add(zR);
        
        JPanel bS = crearPanelConBorde("BASE SAQUEADORES");
        bS.setLayout(new BorderLayout()); // <--- ¡CLAVE!
        areaBaseSaqueadores = crearAreaTextoArea(); 
        bS.add(new JScrollPane(areaBaseSaqueadores), BorderLayout.CENTER);
        panelZonasBajas.add(bS);
        
        gbc.gridy = 3;
        gbc.weighty = 0.35;
        panel.add(panelZonasBajas, gbc);
    }
    
    private void construirColumnaDerecha(JPanel panel) {
        // GridLayout(filas, columnas, gapX, gapY) fuerza a que las 4 cajas sean idénticas
        panel.setLayout(new GridLayout(4, 1, 0, 10));

        // --- 1. REFUERZOS AUTOMÁTICOS (LETRA GRANDE Y ESPACIO AJUSTADO) ---
        JPanel panelRefuerzos = crearPanelConBorde("REFUERZOS AUTOMATICOS");
        // Bajamos a 5 filas, eliminando la fila vacía gigante
        panelRefuerzos.setLayout(new GridLayout(5, 1)); 
        
        // Creamos una fuente específica más grande para esta caja
        Font fuenteRefuerzos = new Font("Monospaced", Font.BOLD, 16);
        
        JLabel lblReqTit = crearEtiqueta("REQUISITOS");
        lblReqTit.setFont(fuenteRefuerzos);
        lblReqTit.setHorizontalAlignment(SwingConstants.CENTER);
        panelRefuerzos.add(lblReqTit);
        
        JLabel lblReqC = crearEtiqueta("150 Cristal");
        lblReqC.setFont(fuenteRefuerzos);
        lblReqC.setHorizontalAlignment(SwingConstants.CENTER);
        panelRefuerzos.add(lblReqC);
        
        JLabel lblReqM = crearEtiqueta("100 Mineral");
        lblReqM.setFont(fuenteRefuerzos);
        lblReqM.setHorizontalAlignment(SwingConstants.CENTER);
        panelRefuerzos.add(lblReqM);
        
        JLabel lblReqP = crearEtiqueta("75 Plasma");
        lblReqP.setFont(fuenteRefuerzos);
        lblReqP.setHorizontalAlignment(SwingConstants.CENTER);
        panelRefuerzos.add(lblReqP);
        
        // Inicializamos la etiqueta del Estado
        lblRefuerzosEstado = crearEtiqueta("ESTADO: INACTIVO");
        lblRefuerzosEstado.setFont(fuenteRefuerzos);
        lblRefuerzosEstado.setHorizontalAlignment(SwingConstants.CENTER);
        // Le añadimos un pequeño margen de 15 píxeles por arriba para separarlo del Plasma
        lblRefuerzosEstado.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0)); 
        panelRefuerzos.add(lblRefuerzosEstado);
        
        panel.add(panelRefuerzos);

        JPanel panelPatrullas = crearPanelConBorde("PATRULLAS FEDERALES");
        panelPatrullas.setLayout(new BorderLayout());
        areaPatrullas = crearAreaTextoArea();
        panelPatrullas.add(new JScrollPane(areaPatrullas), BorderLayout.CENTER);
        panel.add(panelPatrullas);

        JPanel panelSaqueadores = crearPanelConBorde("SAQUEADORES");
        panelSaqueadores.setLayout(new GridLayout(4, 1));
        lblSaqueadoresBase = crearEtiqueta("En base: 0"); panelSaqueadores.add(lblSaqueadoresBase);
        lblSaqueadoresAtacando = crearEtiqueta("Atacando: 0"); panelSaqueadores.add(lblSaqueadoresAtacando);
        lblSaqueadoresTotal = crearEtiqueta("Total saqueadores: 0 / 40"); panelSaqueadores.add(lblSaqueadoresTotal);
        panel.add(panelSaqueadores);

        JPanel panelAtaques = crearPanelConBorde("ATAQUES ACTIVOS");
        panelAtaques.setLayout(new BorderLayout());
        areaAtaques = crearAreaTextoArea();
        areaAtaques.setForeground(TEXTO_ROJO);
        panelAtaques.add(new JScrollPane(areaAtaques), BorderLayout.CENTER);
        panel.add(panelAtaques);
    }
    
    private JPanel crearPanelBase() {
        JPanel panel = new JPanel();
        panel.setBackground(FONDO);
        return panel;
    }

    private JPanel crearPanelConBorde(String titulo) {
        JPanel panel = crearPanelBase();
        TitledBorder borde = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TEXTO_VERDE, 1), titulo, TitledBorder.LEFT, TitledBorder.TOP, FUENTE_TITULOS, TEXTO_VERDE
        );
        panel.setBorder(borde);
        return panel;
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(TEXTO_VERDE);
        etiqueta.setFont(FUENTE_TERMINAL);
        return etiqueta;
    }

    private JTextArea crearAreaTextoArea() {
        JTextArea area = new JTextArea();
        area.setBackground(FONDO);
        area.setForeground(TEXTO_VERDE);
        area.setFont(FUENTE_TERMINAL);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private JPanel registrarYCrearCajaPlaneta(String nombre) {
        JPanel panel = crearPanelBase();
        panel.setLayout(new GridLayout(4, 1));
        
        JLabel lblNombre = crearEtiqueta(nombre);
        JLabel lblDels = crearEtiqueta("Delegados: 0 / 4 | Cola: 0");
        JLabel lblPats = crearEtiqueta("Patrullas: 0 / 3");
        JLabel lblEst = crearEtiqueta("Estado: LIBRE");

        panel.add(lblNombre);
        panel.add(lblDels);
        panel.add(lblPats);
        panel.add(lblEst);

        // Guardamos las referencias en el mapa indexado por el nombre del planeta
        planetaLabels.put(nombre.toUpperCase(), new JLabel[]{lblDels, lblPats, lblEst});
        return panel;
    }   
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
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

    /**
     * @param args the command line arguments
     */
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
