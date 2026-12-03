/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package itson;

/**
 *
 * @author usuario
 */
public class Principal extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Principal.class.getName());
    private static final java.awt.Color COLOR_ASIENTO_DISPONIBLE = new java.awt.Color(204, 255, 204);
    private static final java.awt.Color COLOR_ASIENTO_SELECCIONADO = new java.awt.Color(255, 255, 0);
    private static final java.awt.Color COLOR_ASIENTO_OCUPADO = new java.awt.Color(255, 51, 51);
    private static final double PRECIO_ASIENTO = 100.0;
    private static final String[][] HORARIOS = {
        {"15:00", "17:00", "19:00"},
        {"15:00", "17:00", "19:00", "19:45", "20:00", "20:30", "21:00", "21:30", "22:00"},
        {"15:00", "17:00", "19:00"}
    };
    private boolean[][][] asientosOcupados;
    private int peliculaActual;
    private int horarioActual;
    private final java.util.Deque<String> pilaCompras = new java.util.ArrayDeque<>();

    /**
     * Creates new form Principal
     */
    public Principal() {
   
    initComponents();
    this.setResizable(false);
    jPanel2.setLayout(new java.awt.CardLayout());
    jPanel2.add(panelInicio, "panelInicio");
    jPanel2.add(panelHorarios1, "panelHorarios1");
    jPanel2.add(panelSala1, "panelSala1");
    jPanel2.add(panelHorarios3, "panelHorarios3");
    jPanel2.add(panelSala2, "panelSala2");
    jPanel2.add(panelHorarios6, "panelHorarios6");
    jPanel2.add(panelSala3, "panelSala3");
    jPanel2.add(panelHistorial, "panelHistorial");
    this.setLocationRelativeTo(null);
    inicializarDisponibilidad();
    configurarAsientos(0, panelAsientos1, txtAsientos1, lblTotal1);
    configurarAsientos(1, panelAsientos2, txtAsientos2, lblTotal2);
    configurarAsientos(2, panelAsientos3, txtAsientos3, lblTotal3);

    }

    private void inicializarDisponibilidad() {
        asientosOcupados = new boolean[3][][];
        for (int pelicula = 0; pelicula < 3; pelicula++) {
            java.awt.Component[] asientos = panelAsientosDe(pelicula).getComponents();
            boolean[] estadoInicial = new boolean[asientos.length];
            for (int asiento = 0; asiento < asientos.length; asiento++) {
                estadoInicial[asiento] = COLOR_ASIENTO_OCUPADO.equals(asientos[asiento].getBackground());
            }
            asientosOcupados[pelicula] = new boolean[HORARIOS[pelicula].length][];
            for (int horario = 0; horario < HORARIOS[pelicula].length; horario++) {
                asientosOcupados[pelicula][horario] = java.util.Arrays.copyOf(estadoInicial, estadoInicial.length);
            }
        }
    }

    private javax.swing.JPanel panelAsientosDe(int pelicula) {
        if (pelicula == 0) {
            return panelAsientos1;
        }
        if (pelicula == 1) {
            return panelAsientos2;
        }
        return panelAsientos3;
    }

    private void mostrarSala(int pelicula, int horario, String nombrePanel) {
        peliculaActual = pelicula;
        horarioActual = horario;
        java.awt.Component[] asientos = panelAsientosDe(pelicula).getComponents();
        for (int asiento = 0; asiento < asientos.length; asiento++) {
            asientos[asiento].setBackground(asientosOcupados[pelicula][horario][asiento]
                    ? COLOR_ASIENTO_OCUPADO : COLOR_ASIENTO_DISPONIBLE);
            if (asientos[asiento] instanceof javax.swing.JToggleButton) {
                ((javax.swing.JToggleButton) asientos[asiento]).setSelected(false);
            }
        }
        actualizarResumen(pelicula);
        cambiarPantalla(nombrePanel);
    }

    private void confirmarCompra() {
        java.awt.Component[] asientos = panelAsientosDe(peliculaActual).getComponents();
        java.util.List<String> seleccionados = obtenerAsientosSeleccionados(peliculaActual);
        if (seleccionados.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona al menos un asiento antes de confirmar la compra.",
                    "Sin asientos seleccionados", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        double total = seleccionados.size() * PRECIO_ASIENTO;
        String ticket = "Película: " + tituloPelicula(peliculaActual)
                + "\nHorario: " + HORARIOS[peliculaActual][horarioActual]
                + "\nAsientos: " + String.join(", ", seleccionados)
                + "\nTotal: " + String.format(java.util.Locale.US, "$%.2f", total);
        pilaCompras.push(ticket);

        for (int asiento = 0; asiento < asientos.length; asiento++) {
            if (asientos[asiento] instanceof javax.swing.JToggleButton) {
                javax.swing.JToggleButton boton = (javax.swing.JToggleButton) asientos[asiento];
                if (boton.isSelected()) {
                    asientosOcupados[peliculaActual][horarioActual][asiento] = true;
                }
            }
        }
        limpiarSeleccion(peliculaActual);
        javax.swing.JOptionPane.showMessageDialog(this, "¡Compra realizada con éxito!\n\n" + ticket);
        cambiarPantalla("panelInicio");
    }

    private String tituloPelicula(int pelicula) {
        if (pelicula == 0) {
            return jLabel5.getText();
        }
        if (pelicula == 1) {
            return jLabel6.getText();
        }
        return jLabel7.getText();
    }

    private void configurarAsientos(int pelicula, javax.swing.JPanel panelAsientos,
            javax.swing.JTextArea txtAsientos, javax.swing.JLabel lblTotal) {
        java.awt.Component[] asientos = panelAsientos.getComponents();
        for (int indice = 0; indice < asientos.length; indice++) {
            if (asientos[indice] instanceof javax.swing.JToggleButton) {
                javax.swing.JToggleButton boton = (javax.swing.JToggleButton) asientos[indice];
                boton.setActionCommand("♿".equals(boton.getText()) ? "A4" : boton.getText());
                final int numeroAsiento = indice;
                boton.addActionListener(e -> {
                    if (asientosOcupados[pelicula][horarioActual][numeroAsiento]) {
                        boton.setSelected(false);
                        boton.setBackground(COLOR_ASIENTO_OCUPADO);
                        javax.swing.JOptionPane.showMessageDialog(this, "Este asiento ya está ocupado.",
                                "Asiento no disponible", javax.swing.JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    boton.setBackground(boton.isSelected()
                            ? COLOR_ASIENTO_SELECCIONADO : COLOR_ASIENTO_DISPONIBLE);
                    actualizarResumen(pelicula, txtAsientos, lblTotal);
                });
            }
        }
    }

    private java.util.List<String> obtenerAsientosSeleccionados(int pelicula) {
        java.util.List<String> seleccionados = new java.util.ArrayList<>();
        for (java.awt.Component componente : panelAsientosDe(pelicula).getComponents()) {
            if (componente instanceof javax.swing.JToggleButton) {
                javax.swing.JToggleButton boton = (javax.swing.JToggleButton) componente;
                if (boton.isSelected()) {
                    seleccionados.add(boton.getActionCommand());
                }
            }
        }
        return seleccionados;
    }

    private void actualizarResumen(int pelicula) {
        actualizarResumen(pelicula, txtAsientosDe(pelicula), lblTotalDe(pelicula));
    }

    private void actualizarResumen(int pelicula, javax.swing.JTextArea txtAsientos, javax.swing.JLabel lblTotal) {
        java.util.List<String> seleccionados = obtenerAsientosSeleccionados(pelicula);
        txtAsientos.setText(String.join(", ", seleccionados));
        double total = seleccionados.size() * PRECIO_ASIENTO;
        lblTotal.setText(String.format(java.util.Locale.US, "Total: $%.2f", total));
    }

    private javax.swing.JTextArea txtAsientosDe(int pelicula) {
        if (pelicula == 0) {
            return txtAsientos1;
        }
        if (pelicula == 1) {
            return txtAsientos2;
        }
        return txtAsientos3;
    }

    private javax.swing.JLabel lblTotalDe(int pelicula) {
        if (pelicula == 0) {
            return lblTotal1;
        }
        if (pelicula == 1) {
            return lblTotal2;
        }
        return lblTotal3;
    }

    private void limpiarSeleccion(int pelicula) {
        java.awt.Component[] asientos = panelAsientosDe(pelicula).getComponents();
        for (int asiento = 0; asiento < asientos.length; asiento++) {
            if (asientos[asiento] instanceof javax.swing.JToggleButton) {
                javax.swing.JToggleButton boton = (javax.swing.JToggleButton) asientos[asiento];
                boton.setSelected(false);
                boton.setBackground(asientosOcupados[pelicula][horarioActual][asiento]
                        ? COLOR_ASIENTO_OCUPADO : COLOR_ASIENTO_DISPONIBLE);
            }
        }
        txtAsientosDe(pelicula).setText("");
        lblTotalDe(pelicula).setText("Total: $0.00");
    }

    private void cambiarPantalla(String nombrePanel) {
    java.awt.CardLayout card = (java.awt.CardLayout) jPanel2.getLayout();
    card.show(jPanel2, nombrePanel);
    
}
    private void mostrarHistorial() {
    if (pilaCompras.isEmpty()) {
        txtHistorial.setText("Aún no se han realizado compras.");
    } else {
        StringBuilder sb = new StringBuilder();
        int numeroCompra = pilaCompras.size();
        for (String ticket : pilaCompras) {
            sb.append("=== COMPRA #").append(numeroCompra--).append(" ===\n");
            sb.append(ticket).append("\n\n");
        }
        txtHistorial.setText(sb.toString());
        txtHistorial.setCaretPosition(0);
    }
    cambiarPantalla("panelHistorial");
}
    private void finalizarSistema() {
    int opcion = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "¿Seguro que deseas finalizar y cerrar la taquilla?",
            "Finalizar sistema",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.QUESTION_MESSAGE
    );

    if (opcion == javax.swing.JOptionPane.YES_OPTION) {
        int totalVentas = pilaCompras.size();
        javax.swing.JOptionPane.showMessageDialog(
                this,
                "Corte de caja listo.\nTotal de compras registradas: " + totalVentas + "\n¡Hasta luego!",
                "Cierre de Cine ITSON",
                javax.swing.JOptionPane.INFORMATION_MESSAGE
        );
        System.exit(0);
    }
}
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHistorial = new javax.swing.JPanel();
        jButton19 = new javax.swing.JButton();
        jLabel16 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtHistorial = new javax.swing.JTextArea();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        panelInicio = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        btnPelicula1 = new javax.swing.JButton();
        btnPelicula2 = new javax.swing.JButton();
        btnPelicula3 = new javax.swing.JButton();
        jButton20 = new javax.swing.JButton();
        jButton21 = new javax.swing.JButton();
        panelHorarios1 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jLabel10 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        panelSala1 = new javax.swing.JPanel();
        jButton4 = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        panelAsientos1 = new javax.swing.JPanel();
        jToggleButton1 = new javax.swing.JToggleButton();
        jToggleButton2 = new javax.swing.JToggleButton();
        jToggleButton3 = new javax.swing.JToggleButton();
        jToggleButton4 = new javax.swing.JToggleButton();
        jToggleButton5 = new javax.swing.JToggleButton();
        jToggleButton6 = new javax.swing.JToggleButton();
        jToggleButton7 = new javax.swing.JToggleButton();
        jToggleButton8 = new javax.swing.JToggleButton();
        jToggleButton9 = new javax.swing.JToggleButton();
        jToggleButton10 = new javax.swing.JToggleButton();
        jToggleButton11 = new javax.swing.JToggleButton();
        jToggleButton12 = new javax.swing.JToggleButton();
        jToggleButton13 = new javax.swing.JToggleButton();
        jToggleButton14 = new javax.swing.JToggleButton();
        jToggleButton15 = new javax.swing.JToggleButton();
        jToggleButton16 = new javax.swing.JToggleButton();
        jToggleButton17 = new javax.swing.JToggleButton();
        jToggleButton18 = new javax.swing.JToggleButton();
        jToggleButton19 = new javax.swing.JToggleButton();
        jToggleButton20 = new javax.swing.JToggleButton();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtAsientos1 = new javax.swing.JTextArea();
        lblTotal1 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        panelSala2 = new javax.swing.JPanel();
        jButton11 = new javax.swing.JButton();
        jLabel19 = new javax.swing.JLabel();
        panelAsientos2 = new javax.swing.JPanel();
        jToggleButton21 = new javax.swing.JToggleButton();
        jToggleButton22 = new javax.swing.JToggleButton();
        jToggleButton23 = new javax.swing.JToggleButton();
        jToggleButton24 = new javax.swing.JToggleButton();
        jToggleButton25 = new javax.swing.JToggleButton();
        jToggleButton26 = new javax.swing.JToggleButton();
        jToggleButton27 = new javax.swing.JToggleButton();
        jToggleButton28 = new javax.swing.JToggleButton();
        jToggleButton29 = new javax.swing.JToggleButton();
        jToggleButton30 = new javax.swing.JToggleButton();
        jToggleButton31 = new javax.swing.JToggleButton();
        jToggleButton32 = new javax.swing.JToggleButton();
        jToggleButton33 = new javax.swing.JToggleButton();
        jToggleButton34 = new javax.swing.JToggleButton();
        jToggleButton35 = new javax.swing.JToggleButton();
        jToggleButton36 = new javax.swing.JToggleButton();
        jToggleButton37 = new javax.swing.JToggleButton();
        jToggleButton38 = new javax.swing.JToggleButton();
        jToggleButton39 = new javax.swing.JToggleButton();
        jToggleButton40 = new javax.swing.JToggleButton();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        txtAsientos2 = new javax.swing.JTextArea();
        lblTotal2 = new javax.swing.JLabel();
        jButton12 = new javax.swing.JButton();
        panelHorarios3 = new javax.swing.JPanel();
        jButton13 = new javax.swing.JButton();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTextArea3 = new javax.swing.JTextArea();
        jLabel26 = new javax.swing.JLabel();
        jButton14 = new javax.swing.JButton();
        jButton15 = new javax.swing.JButton();
        jButton16 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jButton9 = new javax.swing.JButton();
        jButton10 = new javax.swing.JButton();
        jButton17 = new javax.swing.JButton();
        jButton18 = new javax.swing.JButton();
        panelSala3 = new javax.swing.JPanel();
        jButton25 = new javax.swing.JButton();
        jLabel33 = new javax.swing.JLabel();
        panelAsientos3 = new javax.swing.JPanel();
        jToggleButton41 = new javax.swing.JToggleButton();
        jToggleButton42 = new javax.swing.JToggleButton();
        jToggleButton43 = new javax.swing.JToggleButton();
        jToggleButton44 = new javax.swing.JToggleButton();
        jToggleButton45 = new javax.swing.JToggleButton();
        jToggleButton46 = new javax.swing.JToggleButton();
        jToggleButton47 = new javax.swing.JToggleButton();
        jToggleButton48 = new javax.swing.JToggleButton();
        jToggleButton49 = new javax.swing.JToggleButton();
        jToggleButton50 = new javax.swing.JToggleButton();
        jToggleButton51 = new javax.swing.JToggleButton();
        jToggleButton52 = new javax.swing.JToggleButton();
        jToggleButton53 = new javax.swing.JToggleButton();
        jToggleButton54 = new javax.swing.JToggleButton();
        jToggleButton55 = new javax.swing.JToggleButton();
        jToggleButton56 = new javax.swing.JToggleButton();
        jToggleButton57 = new javax.swing.JToggleButton();
        jToggleButton58 = new javax.swing.JToggleButton();
        jToggleButton59 = new javax.swing.JToggleButton();
        jToggleButton60 = new javax.swing.JToggleButton();
        jLabel34 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jLabel37 = new javax.swing.JLabel();
        jScrollPane8 = new javax.swing.JScrollPane();
        txtAsientos3 = new javax.swing.JTextArea();
        lblTotal3 = new javax.swing.JLabel();
        jButton26 = new javax.swing.JButton();
        panelHorarios6 = new javax.swing.JPanel();
        jButton27 = new javax.swing.JButton();
        jLabel38 = new javax.swing.JLabel();
        jLabel39 = new javax.swing.JLabel();
        jScrollPane9 = new javax.swing.JScrollPane();
        jTextArea6 = new javax.swing.JTextArea();
        jLabel40 = new javax.swing.JLabel();
        jButton28 = new javax.swing.JButton();
        jButton29 = new javax.swing.JButton();
        jButton30 = new javax.swing.JButton();

        panelHistorial.setBackground(new java.awt.Color(204, 0, 51));

        jButton19.setText("<- Regresar ");
        jButton19.addActionListener(this::jButton19ActionPerformed);

        jLabel16.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 1, 24)); // NOI18N
        jLabel16.setText("HISTORIAL DE COMPRAS");

        txtHistorial.setColumns(20);
        txtHistorial.setRows(5);
        jScrollPane3.setViewportView(txtHistorial);

        javax.swing.GroupLayout panelHistorialLayout = new javax.swing.GroupLayout(panelHistorial);
        panelHistorial.setLayout(panelHistorialLayout);
        panelHistorialLayout.setHorizontalGroup(
            panelHistorialLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHistorialLayout.createSequentialGroup()
                .addGroup(panelHistorialLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHistorialLayout.createSequentialGroup()
                        .addGap(31, 31, 31)
                        .addComponent(jButton19)
                        .addGap(132, 132, 132)
                        .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelHistorialLayout.createSequentialGroup()
                        .addGap(128, 128, 128)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 559, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(438, Short.MAX_VALUE))
        );
        panelHistorialLayout.setVerticalGroup(
            panelHistorialLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHistorialLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(panelHistorialLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton19)
                    .addComponent(jLabel16))
                .addGap(40, 40, 40)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 305, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(100, Short.MAX_VALUE))
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setLayout(new java.awt.CardLayout());

        jPanel2.setLayout(new java.awt.CardLayout());

        panelInicio.setBackground(new java.awt.Color(204, 0, 51));
        panelInicio.setForeground(new java.awt.Color(204, 153, 0));

        jPanel3.setLayout(new java.awt.GridLayout(1, 0));

        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/itson/IMG-20261127-WA0054.jpg"))); // NOI18N
        jLabel3.setText("jLabel3");

        jLabel5.setFont(new java.awt.Font("Tw Cen MT Condensed", 1, 18)); // NOI18N
        jLabel5.setText("Secreto en las montañas");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addComponent(jLabel5)))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        jPanel3.add(jPanel6);

        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/itson/IMG-20261127-WA0052.jpg"))); // NOI18N
        jLabel2.setText("jLabel2");

        jLabel6.setFont(new java.awt.Font("Tw Cen MT Condensed", 1, 18)); // NOI18N
        jLabel6.setText("El capitan America ");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 222, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 26, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.add(jPanel5);

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/itson/1000372013.jpg"))); // NOI18N

        jLabel7.setFont(new java.awt.Font("Tw Cen MT Condensed", 1, 18)); // NOI18N
        jLabel7.setText("Chilaquil");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(35, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(92, 92, 92))))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 7, Short.MAX_VALUE)
                .addComponent(jLabel7)
                .addContainerGap())
        );

        jPanel3.add(jPanel4);

        jLabel4.setFont(new java.awt.Font("Sitka Text", 0, 18)); // NOI18N
        jLabel4.setText("CARTELERA - CINE ITSON");

        btnPelicula1.setText("Entradas");
        btnPelicula1.addActionListener(this::btnPelicula1ActionPerformed);

        btnPelicula2.setText("Entradas");
        btnPelicula2.addActionListener(this::btnPelicula2ActionPerformed);

        btnPelicula3.setText("Entradas");
        btnPelicula3.addActionListener(this::btnPelicula3ActionPerformed);

        jButton20.setText("Ver Historial ");
        jButton20.addActionListener(this::jButton20ActionPerformed);

        jButton21.setText("Finalizar ");
        jButton21.addActionListener(this::jButton21ActionPerformed);

        javax.swing.GroupLayout panelInicioLayout = new javax.swing.GroupLayout(panelInicio);
        panelInicio.setLayout(panelInicioLayout);
        panelInicioLayout.setHorizontalGroup(
            panelInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelInicioLayout.createSequentialGroup()
                .addContainerGap(114, Short.MAX_VALUE)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 701, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(310, 310, 310))
            .addGroup(panelInicioLayout.createSequentialGroup()
                .addGap(112, 112, 112)
                .addComponent(btnPelicula1)
                .addGap(174, 174, 174)
                .addComponent(btnPelicula2)
                .addGap(148, 148, 148)
                .addComponent(btnPelicula3)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(panelInicioLayout.createSequentialGroup()
                .addGroup(panelInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelInicioLayout.createSequentialGroup()
                        .addGap(268, 268, 268)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 257, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelInicioLayout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addComponent(jButton20)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton21)
                .addGap(216, 216, 216))
        );
        panelInicioLayout.setVerticalGroup(
            panelInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelInicioLayout.createSequentialGroup()
                .addGroup(panelInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelInicioLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jButton20)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelInicioLayout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jButton21)))
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(panelInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPelicula1)
                    .addComponent(btnPelicula2)
                    .addComponent(btnPelicula3))
                .addContainerGap(98, Short.MAX_VALUE))
        );

        jPanel2.add(panelInicio, "card2");

        panelHorarios1.setBackground(new java.awt.Color(204, 0, 51));

        jButton1.setText("<- Regresar ");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/itson/IMG-20261127-WA0054.jpg"))); // NOI18N
        jLabel8.setText("jLabel8");

        jLabel9.setFont(new java.awt.Font("Segoe UI Emoji", 1, 18)); // NOI18N
        jLabel9.setText("Secreto en las montañas");

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jTextArea1.setText("Durante el aislamiento del trabajo, desarrollan un vínculo emocional y físico que se convierte en una relación \níntima y secreta, oculta frente a sus familias y a la sociedad de la época.");
        jScrollPane1.setViewportView(jTextArea1);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setText("Selecciona el Horario");

        jButton2.setText("15:00");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setText("17:00");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jButton6.setText("19:00");
        jButton6.addActionListener(this::jButton6ActionPerformed);

        javax.swing.GroupLayout panelHorarios1Layout = new javax.swing.GroupLayout(panelHorarios1);
        panelHorarios1.setLayout(panelHorarios1Layout);
        panelHorarios1Layout.setHorizontalGroup(
            panelHorarios1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHorarios1Layout.createSequentialGroup()
                .addGroup(panelHorarios1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHorarios1Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(panelHorarios1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelHorarios1Layout.createSequentialGroup()
                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(190, 190, 190)
                                .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(panelHorarios1Layout.createSequentialGroup()
                                .addGroup(panelHorarios1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jButton1)
                                    .addGroup(panelHorarios1Layout.createSequentialGroup()
                                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(103, 103, 103)
                                        .addComponent(jButton2)
                                        .addGap(91, 91, 91)
                                        .addComponent(jButton3)))
                                .addGap(0, 65, Short.MAX_VALUE))))
                    .addGroup(panelHorarios1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 590, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20)
                .addComponent(jButton6)
                .addContainerGap(385, Short.MAX_VALUE))
        );
        panelHorarios1Layout.setVerticalGroup(
            panelHorarios1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHorarios1Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jButton1)
                .addGap(18, 18, 18)
                .addGroup(panelHorarios1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jLabel10))
                .addGroup(panelHorarios1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHorarios1Layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelHorarios1Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(panelHorarios1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton2)
                            .addComponent(jButton3)
                            .addComponent(jButton6))))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        jPanel2.add(panelHorarios1, "card3");

        panelSala1.setBackground(new java.awt.Color(51, 51, 51));

        jButton4.setText("<- Regresar ");
        jButton4.addActionListener(this::jButton4ActionPerformed);

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel11.setText("PANTALLA");

        panelAsientos1.setLayout(new java.awt.GridLayout(4, 5, 8, 8));

        jToggleButton1.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton1.setText("A1");
        panelAsientos1.add(jToggleButton1);

        jToggleButton2.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton2.setText("A2");
        panelAsientos1.add(jToggleButton2);

        jToggleButton3.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton3.setText("A3");
        panelAsientos1.add(jToggleButton3);

        jToggleButton4.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton4.setText("A4");
        panelAsientos1.add(jToggleButton4);

        jToggleButton5.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton5.setText("A5");
        panelAsientos1.add(jToggleButton5);

        jToggleButton6.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton6.setText("B1");
        panelAsientos1.add(jToggleButton6);

        jToggleButton7.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton7.setText("B2");
        panelAsientos1.add(jToggleButton7);

        jToggleButton8.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton8.setText("B3");
        panelAsientos1.add(jToggleButton8);

        jToggleButton9.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton9.setText("B4");
        panelAsientos1.add(jToggleButton9);

        jToggleButton10.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton10.setText("B5");
        panelAsientos1.add(jToggleButton10);

        jToggleButton11.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton11.setText("C1");
        panelAsientos1.add(jToggleButton11);

        jToggleButton12.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton12.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton12.setText("C2");
        panelAsientos1.add(jToggleButton12);

        jToggleButton13.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton13.setText("C3");
        panelAsientos1.add(jToggleButton13);

        jToggleButton14.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton14.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton14.setForeground(new java.awt.Color(102, 102, 102));
        jToggleButton14.setText("C4");
        panelAsientos1.add(jToggleButton14);

        jToggleButton15.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton15.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton15.setForeground(new java.awt.Color(102, 102, 102));
        jToggleButton15.setText("C5");
        panelAsientos1.add(jToggleButton15);

        jToggleButton16.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton16.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton16.setText("D1");
        panelAsientos1.add(jToggleButton16);

        jToggleButton17.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton17.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton17.setText("D2");
        panelAsientos1.add(jToggleButton17);

        jToggleButton18.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton18.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton18.setText("D3");
        panelAsientos1.add(jToggleButton18);

        jToggleButton19.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton19.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton19.setText("D4");
        panelAsientos1.add(jToggleButton19);

        jToggleButton20.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton20.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton20.setText("D5");
        panelAsientos1.add(jToggleButton20);

        jLabel12.setText("Entrada");

        jLabel13.setText("Salida de emergencia ");

        jLabel14.setText("📤");

        jLabel15.setText("Asientos seleccionados:");

        txtAsientos1.setColumns(20);
        txtAsientos1.setRows(5);
        jScrollPane2.setViewportView(txtAsientos1);

        lblTotal1.setText("Total: $0.00");

        jButton5.setText("Confirmar compra");
        jButton5.addActionListener(this::jButton5ActionPerformed);

        javax.swing.GroupLayout panelSala1Layout = new javax.swing.GroupLayout(panelSala1);
        panelSala1.setLayout(panelSala1Layout);
        panelSala1Layout.setHorizontalGroup(
            panelSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSala1Layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addGroup(panelSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelSala1Layout.createSequentialGroup()
                        .addComponent(jButton4)
                        .addGap(186, 186, 186)
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(panelSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelSala1Layout.createSequentialGroup()
                                .addGap(161, 161, 161)
                                .addComponent(jLabel13))
                            .addGroup(panelSala1Layout.createSequentialGroup()
                                .addGap(204, 204, 204)
                                .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(panelSala1Layout.createSequentialGroup()
                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel15)))
                .addGap(45, 45, 45))
            .addGroup(panelSala1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(panelAsientos1, javax.swing.GroupLayout.PREFERRED_SIZE, 662, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 89, Short.MAX_VALUE)
                .addGroup(panelSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panelSala1Layout.createSequentialGroup()
                        .addComponent(lblTotal1, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton5))))
        );
        panelSala1Layout.setVerticalGroup(
            panelSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSala1Layout.createSequentialGroup()
                .addGroup(panelSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelSala1Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jButton4))
                    .addGroup(panelSala1Layout.createSequentialGroup()
                        .addGap(42, 42, 42)
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelSala1Layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addComponent(jLabel13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel14)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 47, Short.MAX_VALUE)
                .addGroup(panelSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(jLabel15))
                .addGap(34, 34, 34)
                .addGroup(panelSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(panelAsientos1, javax.swing.GroupLayout.DEFAULT_SIZE, 266, Short.MAX_VALUE)
                        .addComponent(jTextField1))
                    .addGroup(panelSala1Layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTotal1)
                            .addComponent(jButton5))))
                .addContainerGap(53, Short.MAX_VALUE))
        );

        jPanel2.add(panelSala1, "card4");

        panelSala2.setBackground(new java.awt.Color(51, 51, 51));

        jButton11.setText("<- Regresar ");
        jButton11.addActionListener(this::jButton11ActionPerformed);

        jLabel19.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel19.setText("PANTALLA");

        panelAsientos2.setLayout(new java.awt.GridLayout(4, 5, 8, 8));

        jToggleButton21.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton21.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton21.setText("A1");
        panelAsientos2.add(jToggleButton21);

        jToggleButton22.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton22.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton22.setText("A2");
        panelAsientos2.add(jToggleButton22);

        jToggleButton23.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton23.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton23.setText("A3");
        panelAsientos2.add(jToggleButton23);

        jToggleButton24.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton24.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton24.setText("A4");
        panelAsientos2.add(jToggleButton24);

        jToggleButton25.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton25.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton25.setText("A5");
        panelAsientos2.add(jToggleButton25);

        jToggleButton26.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton26.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton26.setText("B1");
        panelAsientos2.add(jToggleButton26);

        jToggleButton27.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton27.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton27.setText("B2");
        panelAsientos2.add(jToggleButton27);

        jToggleButton28.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton28.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton28.setText("B3");
        panelAsientos2.add(jToggleButton28);

        jToggleButton29.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton29.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton29.setText("B4");
        panelAsientos2.add(jToggleButton29);

        jToggleButton30.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton30.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton30.setText("B5");
        panelAsientos2.add(jToggleButton30);

        jToggleButton31.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton31.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton31.setText("C1");
        panelAsientos2.add(jToggleButton31);

        jToggleButton32.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton32.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton32.setText("C2");
        panelAsientos2.add(jToggleButton32);

        jToggleButton33.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton33.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton33.setText("C3");
        panelAsientos2.add(jToggleButton33);

        jToggleButton34.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton34.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton34.setForeground(new java.awt.Color(102, 102, 102));
        jToggleButton34.setText("C4");
        panelAsientos2.add(jToggleButton34);

        jToggleButton35.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton35.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton35.setForeground(new java.awt.Color(102, 102, 102));
        jToggleButton35.setText("C5");
        panelAsientos2.add(jToggleButton35);

        jToggleButton36.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton36.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton36.setText("D1");
        panelAsientos2.add(jToggleButton36);

        jToggleButton37.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton37.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton37.setText("D2");
        panelAsientos2.add(jToggleButton37);

        jToggleButton38.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton38.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton38.setText("D3");
        panelAsientos2.add(jToggleButton38);

        jToggleButton39.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton39.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton39.setText("D4");
        panelAsientos2.add(jToggleButton39);

        jToggleButton40.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton40.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton40.setText("D5");
        panelAsientos2.add(jToggleButton40);

        jLabel20.setText("Entrada");

        jLabel21.setText("Salida de emergencia ");

        jLabel22.setText("📤");

        jLabel23.setText("Asientos seleccionados:");

        txtAsientos2.setColumns(20);
        txtAsientos2.setRows(5);
        jScrollPane4.setViewportView(txtAsientos2);

        lblTotal2.setText("Total: $0.00");

        jButton12.setText("Confirmar compra");
        jButton12.addActionListener(this::jButton12ActionPerformed);

        javax.swing.GroupLayout panelSala2Layout = new javax.swing.GroupLayout(panelSala2);
        panelSala2.setLayout(panelSala2Layout);
        panelSala2Layout.setHorizontalGroup(
            panelSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSala2Layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addGroup(panelSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelSala2Layout.createSequentialGroup()
                        .addComponent(panelAsientos2, javax.swing.GroupLayout.PREFERRED_SIZE, 662, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(80, 80, 80)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(panelSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panelSala2Layout.createSequentialGroup()
                                .addComponent(lblTotal2, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jButton12))))
                    .addGroup(panelSala2Layout.createSequentialGroup()
                        .addComponent(jButton11)
                        .addGap(18, 18, 18)
                        .addGroup(panelSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel21)
                            .addGroup(panelSala2Layout.createSequentialGroup()
                                .addGap(43, 43, 43)
                                .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(50, 50, 50)
                        .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelSala2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(panelSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelSala2Layout.createSequentialGroup()
                                .addComponent(jLabel23)
                                .addGap(45, 45, 45))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelSala2Layout.createSequentialGroup()
                                .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(258, 258, 258))))))
        );
        panelSala2Layout.setVerticalGroup(
            panelSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSala2Layout.createSequentialGroup()
                .addGroup(panelSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelSala2Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jButton11))
                    .addGroup(panelSala2Layout.createSequentialGroup()
                        .addGap(42, 42, 42)
                        .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelSala2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel21)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel22)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 44, Short.MAX_VALUE)
                .addComponent(jLabel23)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel20)
                .addGap(18, 18, 18)
                .addGroup(panelSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(panelAsientos2, javax.swing.GroupLayout.DEFAULT_SIZE, 266, Short.MAX_VALUE)
                        .addComponent(jTextField2))
                    .addGroup(panelSala2Layout.createSequentialGroup()
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTotal2)
                            .addComponent(jButton12))))
                .addContainerGap(50, Short.MAX_VALUE))
        );

        jPanel2.add(panelSala2, "card4");

        panelHorarios3.setBackground(new java.awt.Color(204, 0, 51));

        jButton13.setText("<- Regresar ");
        jButton13.addActionListener(this::jButton13ActionPerformed);

        jLabel24.setIcon(new javax.swing.ImageIcon(getClass().getResource("/itson/IMG-20261127-WA0052.jpg"))); // NOI18N
        jLabel24.setText("jLabel8");

        jLabel25.setFont(new java.awt.Font("Segoe UI Emoji", 1, 18)); // NOI18N
        jLabel25.setText("El capitan America");

        jTextArea3.setColumns(20);
        jTextArea3.setRows(5);
        jTextArea3.setText("Tras infiltrarse en México para recuperar un artefacto oculto en el Estadio Azteca\nel Capitán América portando los colores del Club América\n deberá abrirse paso a golpes de escudo contra los capitanes y mascotas de los 17 clubes restantes de la Liga MX\n quienes han formado una alianza secreta\n en la Liguilla para arrebatarle la copa y dominar el fútbol nacional.\n");
        jScrollPane5.setViewportView(jTextArea3);

        jLabel26.setText("Selecciona el Horario");

        jButton14.setText("15:00");
        jButton14.addActionListener(this::jButton14ActionPerformed);

        jButton15.setText("17:00");
        jButton15.addActionListener(this::jButton15ActionPerformed);

        jButton16.setText("19:00");
        jButton16.addActionListener(this::jButton16ActionPerformed);

        jButton7.setText("19:45");
        jButton7.addActionListener(this::jButton7ActionPerformed);

        jButton8.setText("20:00");
        jButton8.addActionListener(this::jButton8ActionPerformed);

        jButton9.setText("20:30");
        jButton9.addActionListener(this::jButton9ActionPerformed);

        jButton10.setText("22:00");
        jButton10.addActionListener(this::jButton10ActionPerformed);

        jButton17.setText("21:30");
        jButton17.addActionListener(this::jButton17ActionPerformed);

        jButton18.setText("21:00");
        jButton18.addActionListener(this::jButton18ActionPerformed);

        javax.swing.GroupLayout panelHorarios3Layout = new javax.swing.GroupLayout(panelHorarios3);
        panelHorarios3.setLayout(panelHorarios3Layout);
        panelHorarios3Layout.setHorizontalGroup(
            panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHorarios3Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHorarios3Layout.createSequentialGroup()
                        .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(190, 190, 190)
                        .addComponent(jLabel26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panelHorarios3Layout.createSequentialGroup()
                        .addGroup(panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton13)
                            .addGroup(panelHorarios3Layout.createSequentialGroup()
                                .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(103, 103, 103)
                                .addGroup(panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addGroup(panelHorarios3Layout.createSequentialGroup()
                                        .addComponent(jButton18)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jButton17))
                                    .addGroup(panelHorarios3Layout.createSequentialGroup()
                                        .addGroup(panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jButton14)
                                            .addComponent(jButton7))
                                        .addGap(88, 88, 88)
                                        .addGroup(panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jButton8)
                                            .addComponent(jButton15))))))
                        .addGap(0, 70, Short.MAX_VALUE)))
                .addGap(8, 8, 8)
                .addGroup(panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jButton16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(395, Short.MAX_VALUE))
            .addGroup(panelHorarios3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 609, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelHorarios3Layout.setVerticalGroup(
            panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHorarios3Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jButton13)
                .addGap(18, 18, 18)
                .addGroup(panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(jLabel26))
                .addGroup(panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHorarios3Layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelHorarios3Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton14)
                            .addComponent(jButton15)
                            .addComponent(jButton16))
                        .addGap(18, 18, 18)
                        .addGroup(panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton7)
                            .addComponent(jButton8)
                            .addComponent(jButton9))
                        .addGap(36, 36, 36)
                        .addGroup(panelHorarios3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton17)
                            .addComponent(jButton18)
                            .addComponent(jButton10))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(30, Short.MAX_VALUE))
        );

        jPanel2.add(panelHorarios3, "card3");

        panelSala3.setBackground(new java.awt.Color(51, 51, 51));

        jButton25.setText("<- Regresar ");
        jButton25.addActionListener(this::jButton25ActionPerformed);

        jLabel33.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel33.setText("PANTALLA");

        panelAsientos3.setLayout(new java.awt.GridLayout(4, 5, 8, 8));

        jToggleButton41.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton41.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton41.setText("A1");
        panelAsientos3.add(jToggleButton41);

        jToggleButton42.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton42.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton42.setText("A2");
        panelAsientos3.add(jToggleButton42);

        jToggleButton43.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton43.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton43.setText("A3");
        panelAsientos3.add(jToggleButton43);

        jToggleButton44.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton44.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton44.setText("A4");
        panelAsientos3.add(jToggleButton44);

        jToggleButton45.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton45.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton45.setText("A5");
        panelAsientos3.add(jToggleButton45);

        jToggleButton46.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton46.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton46.setText("B1");
        panelAsientos3.add(jToggleButton46);

        jToggleButton47.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton47.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton47.setText("B2");
        panelAsientos3.add(jToggleButton47);

        jToggleButton48.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton48.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton48.setText("B3");
        panelAsientos3.add(jToggleButton48);

        jToggleButton49.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton49.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton49.setText("B4");
        panelAsientos3.add(jToggleButton49);

        jToggleButton50.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton50.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton50.setText("B5");
        panelAsientos3.add(jToggleButton50);

        jToggleButton51.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton51.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton51.setText("C1");
        panelAsientos3.add(jToggleButton51);

        jToggleButton52.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton52.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton52.setText("C2");
        panelAsientos3.add(jToggleButton52);

        jToggleButton53.setBackground(new java.awt.Color(255, 51, 51));
        jToggleButton53.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton53.setText("C3");
        panelAsientos3.add(jToggleButton53);

        jToggleButton54.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton54.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton54.setForeground(new java.awt.Color(102, 102, 102));
        jToggleButton54.setText("C4");
        panelAsientos3.add(jToggleButton54);

        jToggleButton55.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton55.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton55.setForeground(new java.awt.Color(102, 102, 102));
        jToggleButton55.setText("C5");
        panelAsientos3.add(jToggleButton55);

        jToggleButton56.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton56.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton56.setText("D1");
        panelAsientos3.add(jToggleButton56);

        jToggleButton57.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton57.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton57.setText("D2");
        panelAsientos3.add(jToggleButton57);

        jToggleButton58.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton58.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton58.setText("D3");
        panelAsientos3.add(jToggleButton58);

        jToggleButton59.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton59.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton59.setText("D4");
        panelAsientos3.add(jToggleButton59);

        jToggleButton60.setBackground(new java.awt.Color(204, 255, 204));
        jToggleButton60.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton60.setText("D5");
        panelAsientos3.add(jToggleButton60);

        jLabel34.setText("Entrada");

        jLabel35.setText("Salida de emergencia ");

        jLabel36.setText("📤");

        jTextField3.addActionListener(this::jTextField3ActionPerformed);

        jLabel37.setText("Asientos seleccionados:");

        txtAsientos3.setColumns(20);
        txtAsientos3.setRows(5);
        jScrollPane8.setViewportView(txtAsientos3);

        lblTotal3.setText("Total: $0.00");

        jButton26.setText("Confirmar compra");
        jButton26.addActionListener(this::jButton26ActionPerformed);

        javax.swing.GroupLayout panelSala3Layout = new javax.swing.GroupLayout(panelSala3);
        panelSala3.setLayout(panelSala3Layout);
        panelSala3Layout.setHorizontalGroup(
            panelSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSala3Layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addGroup(panelSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelSala3Layout.createSequentialGroup()
                        .addComponent(jButton25)
                        .addGap(186, 186, 186)
                        .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(panelSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelSala3Layout.createSequentialGroup()
                                .addGap(161, 161, 161)
                                .addComponent(jLabel35))
                            .addGroup(panelSala3Layout.createSequentialGroup()
                                .addGap(204, 204, 204)
                                .addComponent(jLabel36, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(panelSala3Layout.createSequentialGroup()
                        .addComponent(jLabel34, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel37)))
                .addGap(45, 45, 45))
            .addGroup(panelSala3Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(panelAsientos3, javax.swing.GroupLayout.PREFERRED_SIZE, 662, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 89, Short.MAX_VALUE)
                .addGroup(panelSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panelSala3Layout.createSequentialGroup()
                        .addComponent(lblTotal3, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton26))))
        );
        panelSala3Layout.setVerticalGroup(
            panelSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSala3Layout.createSequentialGroup()
                .addGroup(panelSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelSala3Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jButton25))
                    .addGroup(panelSala3Layout.createSequentialGroup()
                        .addGap(42, 42, 42)
                        .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelSala3Layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addComponent(jLabel35)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel36)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 47, Short.MAX_VALUE)
                .addGroup(panelSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel34)
                    .addComponent(jLabel37))
                .addGap(34, 34, 34)
                .addGroup(panelSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(panelAsientos3, javax.swing.GroupLayout.DEFAULT_SIZE, 266, Short.MAX_VALUE)
                        .addComponent(jTextField3))
                    .addGroup(panelSala3Layout.createSequentialGroup()
                        .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTotal3)
                            .addComponent(jButton26))))
                .addContainerGap(53, Short.MAX_VALUE))
        );

        jPanel2.add(panelSala3, "card4");

        panelHorarios6.setBackground(new java.awt.Color(204, 0, 51));

        jButton27.setText("<- Regresar ");
        jButton27.addActionListener(this::jButton27ActionPerformed);

        jLabel38.setIcon(new javax.swing.ImageIcon(getClass().getResource("/itson/1000372013.jpg"))); // NOI18N

        jLabel39.setFont(new java.awt.Font("Segoe UI Emoji", 1, 18)); // NOI18N
        jLabel39.setText("Chilaquil");

        jTextArea6.setColumns(20);
        jTextArea6.setRows(5);
        jTextArea6.setText("Escondido abajo de una gorra bien tumbada y jalando greñas como si fueran palancas,\nun ratón bien trucha llamado Chilaquil agarra de títere a un morro todo menso y sin jale para convertirlo,\n a base de puros greñazos y maña de la calle, en el mero mero de la cuadra y la sensación más pesada de todo\n el barrio.");
        jScrollPane9.setViewportView(jTextArea6);

        jLabel40.setText("Selecciona el Horario");

        jButton28.setText("15:00");
        jButton28.addActionListener(this::jButton28ActionPerformed);

        jButton29.setText("17:00");
        jButton29.addActionListener(this::jButton29ActionPerformed);

        jButton30.setText("19:00");
        jButton30.addActionListener(this::jButton30ActionPerformed);

        javax.swing.GroupLayout panelHorarios6Layout = new javax.swing.GroupLayout(panelHorarios6);
        panelHorarios6.setLayout(panelHorarios6Layout);
        panelHorarios6Layout.setHorizontalGroup(
            panelHorarios6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHorarios6Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(panelHorarios6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHorarios6Layout.createSequentialGroup()
                        .addComponent(jLabel39, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(190, 190, 190)
                        .addComponent(jLabel40, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panelHorarios6Layout.createSequentialGroup()
                        .addGroup(panelHorarios6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton27)
                            .addGroup(panelHorarios6Layout.createSequentialGroup()
                                .addComponent(jLabel38, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(103, 103, 103)
                                .addComponent(jButton28)
                                .addGap(91, 91, 91)
                                .addComponent(jButton29)))
                        .addGap(0, 65, Short.MAX_VALUE)))
                .addGap(20, 20, 20)
                .addComponent(jButton30)
                .addContainerGap(385, Short.MAX_VALUE))
            .addGroup(panelHorarios6Layout.createSequentialGroup()
                .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 598, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        panelHorarios6Layout.setVerticalGroup(
            panelHorarios6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHorarios6Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jButton27)
                .addGap(18, 18, 18)
                .addGroup(panelHorarios6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel39)
                    .addComponent(jLabel40))
                .addGroup(panelHorarios6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHorarios6Layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addComponent(jLabel38, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelHorarios6Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(panelHorarios6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton28)
                            .addComponent(jButton29)
                            .addComponent(jButton30))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(30, Short.MAX_VALUE))
        );

        jPanel2.add(panelHorarios6, "card3");

        jPanel1.add(jPanel2, "card2");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
     cambiarPantalla("panelInicio");
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
      limpiarSeleccion(0);
      cambiarPantalla("panelHorarios1");
    }//GEN-LAST:event_jButton4ActionPerformed

    private void btnPelicula1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPelicula1ActionPerformed
        cambiarPantalla("panelHorarios1");
    }//GEN-LAST:event_btnPelicula1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        mostrarSala(0, 0, "panelSala1");
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
       mostrarSala(0, 1, "panelSala1");
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
       mostrarSala(0, 2, "panelSala1");
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        confirmarCompra();
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
         limpiarSeleccion(1);
         cambiarPantalla("panelInicio");
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
        confirmarCompra();
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
     cambiarPantalla("panelInicio");
    }//GEN-LAST:event_jButton13ActionPerformed

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
      mostrarSala(1, 0, "panelSala2");
    }//GEN-LAST:event_jButton14ActionPerformed

    private void jButton15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton15ActionPerformed
        mostrarSala(1, 1, "panelSala2");
    }//GEN-LAST:event_jButton15ActionPerformed

    private void jButton16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton16ActionPerformed
        mostrarSala(1, 2, "panelSala2");
    }//GEN-LAST:event_jButton16ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        mostrarSala(1, 3, "panelSala2");
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        mostrarSala(1, 4, "panelSala2");
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        mostrarSala(1, 5, "panelSala2");
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
        mostrarSala(1, 8, "panelSala2");
    }//GEN-LAST:event_jButton10ActionPerformed

    private void jButton17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton17ActionPerformed
        mostrarSala(1, 7, "panelSala2");
    }//GEN-LAST:event_jButton17ActionPerformed

    private void jButton18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton18ActionPerformed
        mostrarSala(1, 6, "panelSala2");
    }//GEN-LAST:event_jButton18ActionPerformed

    private void btnPelicula2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPelicula2ActionPerformed
     cambiarPantalla("panelHorarios3");
    }//GEN-LAST:event_btnPelicula2ActionPerformed

    private void jButton25ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton25ActionPerformed
         limpiarSeleccion(2);
         cambiarPantalla("panelInicio");
    }//GEN-LAST:event_jButton25ActionPerformed

    private void jButton26ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton26ActionPerformed
       confirmarCompra();
    }//GEN-LAST:event_jButton26ActionPerformed

    private void jButton27ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton27ActionPerformed
        cambiarPantalla("panelInicio");
    }//GEN-LAST:event_jButton27ActionPerformed

    private void jButton28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton28ActionPerformed
        mostrarSala(2, 0, "panelSala3");
        
    }//GEN-LAST:event_jButton28ActionPerformed

    private void jButton29ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton29ActionPerformed
        mostrarSala(2, 1, "panelSala3");
    }//GEN-LAST:event_jButton29ActionPerformed

    private void jButton30ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton30ActionPerformed
        mostrarSala(2, 2, "panelSala3");
    }//GEN-LAST:event_jButton30ActionPerformed

    private void btnPelicula3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPelicula3ActionPerformed
        cambiarPantalla("panelHorarios6");
    }//GEN-LAST:event_btnPelicula3ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jButton19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton19ActionPerformed
        cambiarPantalla("panelInicio");
    }//GEN-LAST:event_jButton19ActionPerformed

    private void jButton20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton20ActionPerformed
       mostrarHistorial();
    }//GEN-LAST:event_jButton20ActionPerformed

    private void jButton21ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton21ActionPerformed
        finalizarSistema();
    }//GEN-LAST:event_jButton21ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Principal().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnPelicula1;
    private javax.swing.JButton btnPelicula2;
    private javax.swing.JButton btnPelicula3;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton14;
    private javax.swing.JButton jButton15;
    private javax.swing.JButton jButton16;
    private javax.swing.JButton jButton17;
    private javax.swing.JButton jButton18;
    private javax.swing.JButton jButton19;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton20;
    private javax.swing.JButton jButton21;
    private javax.swing.JButton jButton25;
    private javax.swing.JButton jButton26;
    private javax.swing.JButton jButton27;
    private javax.swing.JButton jButton28;
    private javax.swing.JButton jButton29;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton30;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextArea jTextArea3;
    private javax.swing.JTextArea jTextArea6;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JToggleButton jToggleButton1;
    private javax.swing.JToggleButton jToggleButton10;
    private javax.swing.JToggleButton jToggleButton11;
    private javax.swing.JToggleButton jToggleButton12;
    private javax.swing.JToggleButton jToggleButton13;
    private javax.swing.JToggleButton jToggleButton14;
    private javax.swing.JToggleButton jToggleButton15;
    private javax.swing.JToggleButton jToggleButton16;
    private javax.swing.JToggleButton jToggleButton17;
    private javax.swing.JToggleButton jToggleButton18;
    private javax.swing.JToggleButton jToggleButton19;
    private javax.swing.JToggleButton jToggleButton2;
    private javax.swing.JToggleButton jToggleButton20;
    private javax.swing.JToggleButton jToggleButton21;
    private javax.swing.JToggleButton jToggleButton22;
    private javax.swing.JToggleButton jToggleButton23;
    private javax.swing.JToggleButton jToggleButton24;
    private javax.swing.JToggleButton jToggleButton25;
    private javax.swing.JToggleButton jToggleButton26;
    private javax.swing.JToggleButton jToggleButton27;
    private javax.swing.JToggleButton jToggleButton28;
    private javax.swing.JToggleButton jToggleButton29;
    private javax.swing.JToggleButton jToggleButton3;
    private javax.swing.JToggleButton jToggleButton30;
    private javax.swing.JToggleButton jToggleButton31;
    private javax.swing.JToggleButton jToggleButton32;
    private javax.swing.JToggleButton jToggleButton33;
    private javax.swing.JToggleButton jToggleButton34;
    private javax.swing.JToggleButton jToggleButton35;
    private javax.swing.JToggleButton jToggleButton36;
    private javax.swing.JToggleButton jToggleButton37;
    private javax.swing.JToggleButton jToggleButton38;
    private javax.swing.JToggleButton jToggleButton39;
    private javax.swing.JToggleButton jToggleButton4;
    private javax.swing.JToggleButton jToggleButton40;
    private javax.swing.JToggleButton jToggleButton41;
    private javax.swing.JToggleButton jToggleButton42;
    private javax.swing.JToggleButton jToggleButton43;
    private javax.swing.JToggleButton jToggleButton44;
    private javax.swing.JToggleButton jToggleButton45;
    private javax.swing.JToggleButton jToggleButton46;
    private javax.swing.JToggleButton jToggleButton47;
    private javax.swing.JToggleButton jToggleButton48;
    private javax.swing.JToggleButton jToggleButton49;
    private javax.swing.JToggleButton jToggleButton5;
    private javax.swing.JToggleButton jToggleButton50;
    private javax.swing.JToggleButton jToggleButton51;
    private javax.swing.JToggleButton jToggleButton52;
    private javax.swing.JToggleButton jToggleButton53;
    private javax.swing.JToggleButton jToggleButton54;
    private javax.swing.JToggleButton jToggleButton55;
    private javax.swing.JToggleButton jToggleButton56;
    private javax.swing.JToggleButton jToggleButton57;
    private javax.swing.JToggleButton jToggleButton58;
    private javax.swing.JToggleButton jToggleButton59;
    private javax.swing.JToggleButton jToggleButton6;
    private javax.swing.JToggleButton jToggleButton60;
    private javax.swing.JToggleButton jToggleButton7;
    private javax.swing.JToggleButton jToggleButton8;
    private javax.swing.JToggleButton jToggleButton9;
    private javax.swing.JLabel lblTotal1;
    private javax.swing.JLabel lblTotal2;
    private javax.swing.JLabel lblTotal3;
    private javax.swing.JPanel panelAsientos1;
    private javax.swing.JPanel panelAsientos2;
    private javax.swing.JPanel panelAsientos3;
    private javax.swing.JPanel panelHistorial;
    private javax.swing.JPanel panelHorarios1;
    private javax.swing.JPanel panelHorarios3;
    private javax.swing.JPanel panelHorarios6;
    private javax.swing.JPanel panelInicio;
    private javax.swing.JPanel panelSala1;
    private javax.swing.JPanel panelSala2;
    private javax.swing.JPanel panelSala3;
    private javax.swing.JTextArea txtAsientos1;
    private javax.swing.JTextArea txtAsientos2;
    private javax.swing.JTextArea txtAsientos3;
    private javax.swing.JTextArea txtHistorial;
    // End of variables declaration//GEN-END:variables
}
