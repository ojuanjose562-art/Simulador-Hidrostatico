import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MuroContencionPRO extends JFrame {

private JLabel lbl1;
private JLabel lbl2;
private JButton btnSimular;
private JTextField txtAlturaAgua;
private JTextField txtAlturaMuro;
private JLabel lblFuerza;
private JLabel lblPresion;
private JLabel lblAlerta;
private JSlider sliderAgua;
private JProgressBar barraRiesgo;
private SimulacionPanel simulacion;
private GraficaPresionPanel graficaPresion;
private Timer timerAlerta;

public MuroContencionPRO() {

        setTitle("Simulador de Muro de Contención — Hidrostática PRO");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(15, 20, 40));

        JPanel panelSuperior = new JPanel(new GridBagLayout()) {
                @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(18, 24, 48), getWidth(), 0, new Color(28, 38, 70)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                }
        };
        panelSuperior.setOpaque(false);
        javax.swing.border.TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(80, 120, 200, 150), 1), "  DATOS HIDROSTÁTICOS  ");
        tb.setTitleColor(new Color(120, 180, 255));
        tb.setTitleFont(new Font("Segoe UI", Font.BOLD, 12));
        panelSuperior.setBorder(tb);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        lbl1 = new JLabel("Altura del agua (m):");
        lbl1.setForeground(new Color(160, 200, 255));
        lbl1.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl2 = new JLabel("Altura del muro (m):");
        lbl2.setForeground(new Color(160, 200, 255));
        lbl2.setFont(new Font("Segoe UI", Font.BOLD, 12));

        txtAlturaAgua = new JTextField(10);
        txtAlturaAgua.setBackground(new Color(25, 35, 65));
        txtAlturaAgua.setForeground(new Color(180, 220, 255));
        txtAlturaAgua.setCaretColor(new Color(120, 200, 255));
        txtAlturaAgua.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 110, 190), 1),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)));
        txtAlturaAgua.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        txtAlturaMuro = new JTextField(10);
        txtAlturaMuro.setBackground(new Color(25, 35, 65));
        txtAlturaMuro.setForeground(new Color(180, 220, 255));
        txtAlturaMuro.setCaretColor(new Color(120, 200, 255));
        txtAlturaMuro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 110, 190), 1),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)));
        txtAlturaMuro.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        btnSimular = new JButton("▶  SIMULAR") {
                @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                        g2.setPaint(new GradientPaint(0,0,new Color(0,80,180),0,getHeight(),new Color(0,50,130)));
                } else if (getModel().isRollover()) {
                        g2.setPaint(new GradientPaint(0,0,new Color(30,130,255),0,getHeight(),new Color(0,90,200)));
                } else {
                        g2.setPaint(new GradientPaint(0,0,new Color(20,100,220),0,getHeight(),new Color(10,65,170)));
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(new Color(100, 180, 255, 120));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                super.paintComponent(g);
                }
        };
        btnSimular.setForeground(Color.WHITE);
        btnSimular.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSimular.setOpaque(false);
        btnSimular.setContentAreaFilled(false);
        btnSimular.setBorderPainted(false);
        btnSimular.setFocusPainted(false);
        btnSimular.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSimular.setPreferredSize(new Dimension(130, 32));

        lblFuerza = new JLabel("Fuerza: —");
        lblFuerza.setForeground(new Color(100, 200, 255));
        lblFuerza.setFont(new Font("Segoe UI", Font.BOLD, 12));

        lblPresion = new JLabel("Presión: —");
        lblPresion.setForeground(new Color(100, 200, 255));
        lblPresion.setFont(new Font("Segoe UI", Font.BOLD, 12));

        lblAlerta = new JLabel("⬤  SISTEMA ESTABLE");
        lblAlerta.setForeground(new Color(80, 220, 120));
        lblAlerta.setFont(new Font("Segoe UI", Font.BOLD, 13));

        sliderAgua = new JSlider(0, 100, 0);
        sliderAgua.setOpaque(false);
        sliderAgua.setForeground(new Color(140, 190, 255));
        UIManager.put("Slider.thumb", new Color(80, 160, 255));

        barraRiesgo = new JProgressBar(0, 100);
        barraRiesgo.setStringPainted(true);
        barraRiesgo.setBackground(new Color(30, 40, 70));
        barraRiesgo.setBorder(BorderFactory.createLineBorder(new Color(60, 90, 160), 1));
        barraRiesgo.setFont(new Font("Segoe UI", Font.BOLD, 11));

        sliderAgua.setMajorTickSpacing(10);
        sliderAgua.setPaintTicks(true);
        sliderAgua.setPaintLabels(true);
        sliderAgua.setBackground(new Color(20, 28, 55));
        sliderAgua.addChangeListener(e -> {
        try {
                double muro = Double.parseDouble(txtAlturaMuro.getText());
                double porcentaje = sliderAgua.getValue() / 100.0;
                double agua = muro * porcentaje;
                txtAlturaAgua.setText(String.format("%.2f", agua));
                calcular();
        } catch (Exception ex) {}
        });

        gbc.gridx = 0; gbc.gridy = 0;
        panelSuperior.add(lbl1, gbc);
        gbc.gridx = 1;
        panelSuperior.add(txtAlturaAgua, gbc);
        gbc.gridx = 2;
        panelSuperior.add(lbl2, gbc);
        gbc.gridx = 3;
        panelSuperior.add(txtAlturaMuro, gbc);
        gbc.gridx = 4;
        panelSuperior.add(btnSimular, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panelSuperior.add(lblFuerza, gbc);
        gbc.gridx = 1;
        panelSuperior.add(lblPresion, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 5;
        panelSuperior.add(sliderAgua, gbc);
        gbc.gridy = 3;
        panelSuperior.add(barraRiesgo, gbc);
        gbc.gridy = 4;
        panelSuperior.add(lblAlerta, gbc);

        add(panelSuperior, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new GridLayout(1, 2));
        panelCentro.setBackground(new Color(15, 20, 40));
        simulacion = new SimulacionPanel();
        graficaPresion = new GraficaPresionPanel();
        panelCentro.add(simulacion);
        panelCentro.add(graficaPresion);
        add(panelCentro, BorderLayout.CENTER);

        btnSimular.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                        calcular();
                }
        });
}

private void calcular() {
        try {
                double hAgua = Double.parseDouble(txtAlturaAgua.getText());
                double hMuro = Double.parseDouble(txtAlturaMuro.getText());

        if (hMuro < 1 || hMuro > 50) {
                JOptionPane.showMessageDialog(null, "La altura del muro debe estar entre 1 m y 50 m.");
                return;
        }
                if (hAgua < 0.1) {
                JOptionPane.showMessageDialog(null, "La altura del agua debe ser mayor a 0.");
                return;
        }
                if (hAgua > hMuro) {
                JOptionPane.showMessageDialog(null, "El agua no puede superar la altura del muro.");
                return;
        }

        final double rho = 1000.0;
        final double g = 9.81;
        final double baseMuro = 1.0;
        double hEfectiva = Math.min(hAgua, hMuro);
        double presion = rho * g * hEfectiva;
        double fuerza = (rho * g * baseMuro * Math.pow(hEfectiva, 2)) / 2.0;
        double relacion = hEfectiva / hMuro;

        lblFuerza.setText("Fuerza: " + String.format("%.2f", fuerza / 1000) + " kN/m");
        lblPresion.setText("Presión: " + String.format("%.2f", presion / 1000) + " kPa");

            int riesgo = (int) (relacion * 100);
                barraRiesgo.setValue(riesgo);
                barraRiesgo.setString(riesgo + "% DE RIESGO");
        if (riesgo < 40) {
                barraRiesgo.setForeground(new Color(46, 204, 113));
        } else if (riesgo < 75) {
                barraRiesgo.setForeground(new Color(241, 196, 15));
        } else {
                barraRiesgo.setForeground(new Color(231, 76, 60));
        }

        String mensajeAlerta;
        Color colorAlerta;
        Font fuenteAlerta = new Font("Segoe UI", Font.BOLD, 18);

        if (relacion <= 0.40) {
                mensajeAlerta = "SEGURO: Operación normal";
                colorAlerta = new Color(46, 204, 113);
        } else if (relacion <= 0.60) {
                mensajeAlerta = "PRECAUCIÓN: Aumento de presión";
                colorAlerta = new Color(241, 196, 15);
        } else if (relacion <= 0.75) {
                mensajeAlerta = "ALERTA: Sobrecarga en el muro";
                colorAlerta = new Color(230, 126, 34);
        } else if (relacion <= 0.89) {
                mensajeAlerta = "RIESGO: Posibles grietas";
                colorAlerta = new Color(255, 120, 0);
        } else if (relacion < 1.0) {
                mensajeAlerta = "PELIGRO: ¡Colapso inminente!";
                colorAlerta = new Color(231, 76, 60);
                Toolkit.getDefaultToolkit().beep();
        } else {
                mensajeAlerta = "COLAPSO: Falla total del muro";
                colorAlerta = new Color(120, 0, 0);
                Toolkit.getDefaultToolkit().beep();
        }

                if (timerAlerta != null) timerAlerta.stop();
                mostrarAlerta(mensajeAlerta, colorAlerta, fuenteAlerta);

        simulacion.actualizar(hAgua, hMuro, fuerza, mensajeAlerta);
        graficaPresion.actualizar(hAgua, hMuro);

        } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Ingrese valores válidos.");
        }
}

private void mostrarAlerta(String mensaje, Color color, Font fuente) {
        lblAlerta.setText(mensaje);
        lblAlerta.setForeground(color);
        lblAlerta.setFont(fuente);
        timerAlerta = new Timer(2500, e -> {
                lblAlerta.setText("Sistema monitoreando estructura...");
                lblAlerta.setForeground(new Color(44, 62, 80));
                lblAlerta.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        });
        timerAlerta.setRepeats(false);
        timerAlerta.start();
}

private double nivelAgua() {
        if (simulacion != null) return simulacion.nivelAgua;
        try { return Double.parseDouble(txtAlturaAgua.getText()); }
        catch (Exception e) { return 0; }
}

private double alturaMuro() {
        if (simulacion != null) return simulacion.alturaMuro;
        try { return Double.parseDouble(txtAlturaMuro.getText()); }
        catch (Exception e) { return 0; }
}

class SimulacionPanel extends JPanel {

        double nivelAgua = 0;
        double alturaMuro = 0;
        double fuerzaActual = 0;
        String estadoActual = "";

        public void actualizar(double hAgua, double hMuro, double fuerza, String estado) {
                this.nivelAgua = hAgua;
                this.alturaMuro = hMuro;
                this.fuerzaActual = fuerza;
                this.estadoActual = estado;
                repaint();
        }

@Override
protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,         RenderingHints.VALUE_RENDER_QUALITY);

        int W = getWidth();
        int H = getHeight();

        GradientPaint bgGrad = new GradientPaint(0, 0, new Color(15, 20, 40),
                                                0, H, new Color(25, 35, 65));
        g2.setPaint(bgGrad);
        g2.fillRect(0, 0, W, H);

        int mL = 68, mR = 24, mT = 52, mB = 165;
        int simLeft   = mL;
        int simRight  = W - mR;
        int simBottom = H - mB;
        int simTop    = mT;
        int simW      = simRight - simLeft;
        int simH      = simBottom - simTop;

        double alturaMaxima = Math.max(nivelAgua, alturaMuro);
        if (alturaMaxima < 1) alturaMaxima = 1;
        double escala      = (double) simH / alturaMaxima;
        int alturaAguaPx   = (int)(nivelAgua  * escala);
        int alturaMuroPx   = (int)(alturaMuro * escala);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        g2.setColor(new Color(120, 200, 255));
        g2.drawString("SIMULACIÓN HIDROSTÁTICA", simLeft, 28);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(new Color(140, 160, 200));
        g2.drawString("Sección transversal — Vista frontal", simLeft, 44);

        GradientPaint ambGrad = new GradientPaint(
                simLeft, simTop,    new Color(30, 45, 80, 180),
                simLeft, simBottom, new Color(10, 20, 40, 200));
        g2.setPaint(ambGrad);
        g2.fillRect(simLeft, simTop, simW, simH);

        g2.setColor(new Color(80, 110, 160, 80));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRect(simLeft, simTop, simW, simH);

        int maxMetros = (int)Math.ceil(alturaMaxima);
        g2.setStroke(new BasicStroke(0.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0, new float[]{3, 5}, 0));
        for (int i = 1; i <= maxMetros; i++) {
                int gy = simBottom - (int)(i * escala);
                if (gy >= simTop) {
                g2.setColor(new Color(255, 255, 255, 18));
                g2.drawLine(simLeft, gy, simRight, gy);
                }
        }
        g2.setStroke(new BasicStroke(1f));

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        for (int i = 0; i <= maxMetros; i++) {
                int ty = simBottom - (int)(i * escala);
                if (ty < simTop) continue;

                g2.setColor(new Color(160, 200, 255, 180));
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine(simLeft - 6, ty, simLeft, ty);

                g2.setColor(new Color(180, 210, 240));
                String lbl = i + " m";
                int lblW = g2.getFontMetrics().stringWidth(lbl);
                g2.drawString(lbl, simLeft - lblW - 10, ty + 4);
        }
        g2.setColor(new Color(160, 200, 255, 120));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawLine(simLeft, simTop, simLeft, simBottom);
        g2.setStroke(new BasicStroke(1f));

        int sueloH = 18;
        GradientPaint sueloGrad = new GradientPaint(
                simLeft, simBottom, new Color(90, 65, 35),
                simLeft, simBottom + sueloH, new Color(55, 38, 18));
        g2.setPaint(sueloGrad);
        g2.fillRect(simLeft, simBottom, simW, sueloH);

        g2.setColor(new Color(140, 105, 55));
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(simLeft, simBottom, simRight, simBottom);
        g2.setStroke(new BasicStroke(1f));

        g2.setColor(new Color(110, 85, 50, 160));
        int[] gx = {simLeft+20, simLeft+60, simLeft+110, simLeft+160, simLeft+200};
        int[] gw = {14, 10, 16, 12, 18};
        for (int i = 0; i < gx.length; i++) {
                g2.fillOval(gx[i], simBottom + 4, gw[i], 6);
        }

        int aguaX     = simLeft;
        int muroW     = 46;
        int aguaAncho = simW - muroW;

        if (alturaAguaPx > 0) {
                GradientPaint gradAgua = new GradientPaint(
                        aguaX, simBottom - alturaAguaPx, new Color(10, 100, 220, 200),
                        aguaX, simBottom,                new Color(0,  60, 150, 240));
                g2.setPaint(gradAgua);
                g2.fillRect(aguaX, simBottom - alturaAguaPx, aguaAncho, alturaAguaPx);

                GradientPaint reflejo = new GradientPaint(
                        aguaX, simBottom - alturaAguaPx,
                        new Color(100, 200, 255, 80),
                        aguaX, simBottom - alturaAguaPx + 12,
                        new Color(100, 200, 255, 0));
                g2.setPaint(reflejo);
                g2.fillRect(aguaX, simBottom - alturaAguaPx, aguaAncho, 12);

                g2.setStroke(new BasicStroke(1.2f));
                g2.setColor(new Color(150, 220, 255, 140));
                int wy = simBottom - alturaAguaPx;
                for (int ox = aguaX + 10; ox < aguaX + aguaAncho - 20; ox += 30) {
                g2.drawArc(ox, wy - 3, 20, 6, 0, 180);
                }
                g2.setStroke(new BasicStroke(1f));

                g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        0, new float[]{5, 3}, 0));
                g2.setColor(new Color(100, 180, 255, 160));
                g2.drawLine(simLeft - 5, simBottom - alturaAguaPx,
                        simRight + 5, simBottom - alturaAguaPx);
                g2.setStroke(new BasicStroke(1f));

                String lblAgua = String.format("N.A. = %.2f m", nivelAgua);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                int laW = g2.getFontMetrics().stringWidth(lblAgua) + 8;
                int laY = simBottom - alturaAguaPx - 18;
                g2.setColor(new Color(10, 60, 130, 200));
                g2.fillRoundRect(aguaX + aguaAncho / 2 - laW / 2, laY - 2, laW, 16, 6, 6);
                g2.setColor(new Color(140, 210, 255));
                g2.drawString(lblAgua, aguaX + aguaAncho / 2 - laW / 2 + 4, laY + 11);
        }

        int muroX = simLeft + aguaAncho;
        int muroY = simBottom - alturaMuroPx;

        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRect(muroX + 4, muroY + 4, muroW, alturaMuroPx);

        GradientPaint gradMuro = new GradientPaint(
                muroX,        0, new Color(175, 168, 155),
                muroX + muroW, 0, new Color(115, 108,  95));
        g2.setPaint(gradMuro);
        g2.fillRect(muroX, muroY, muroW, alturaMuroPx);

        g2.setColor(new Color(100, 95, 85, 80));
        g2.setStroke(new BasicStroke(0.6f));
        for (int jj = muroY + 20; jj < simBottom; jj += 20) {
                g2.drawLine(muroX + 2, jj, muroX + muroW - 2, jj);
        }
        g2.setStroke(new BasicStroke(1f));

        g2.setColor(new Color(180, 80, 40, 120));
        g2.setStroke(new BasicStroke(1.5f));
        int[] armX = {muroX + 10, muroX + 22, muroX + 34};
        for (int ax : armX) {
        g2.drawLine(ax, muroY + 4, ax, simBottom - 4);
        }
        g2.setStroke(new BasicStroke(1f));

        g2.setColor(new Color(80, 75, 65));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRect(muroX, muroY, muroW, alturaMuroPx);
        g2.setStroke(new BasicStroke(1f));

        
        if (alturaMuroPx > 20) {
                int cotaX = muroX + muroW + 16;

                g2.setColor(new Color(200, 220, 255, 160));
                g2.setStroke(new BasicStroke(0.8f));
                g2.drawLine(muroX + muroW + 2, muroY,    cotaX + 8, muroY);
                g2.drawLine(muroX + muroW + 2, simBottom, cotaX + 8, simBottom);

                g2.setStroke(new BasicStroke(1.2f));
                g2.drawLine(cotaX, muroY, cotaX, simBottom);

                int[] cxA1 = {cotaX - 4, cotaX + 4, cotaX};
                int[] cyA1 = {muroY + 8,  muroY + 8,  muroY};
                g2.fillPolygon(cxA1, cyA1, 3);
                int[] cxA2 = {cotaX - 4, cotaX + 4, cotaX};
                int[] cyA2 = {simBottom - 8, simBottom - 8, simBottom};
                g2.fillPolygon(cxA2, cyA2, 3);
                g2.setStroke(new BasicStroke(1f));

                String cotaMuro = String.format("H = %.2f m", alturaMuro);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                int cmW = g2.getFontMetrics().stringWidth(cotaMuro);
                int cmY = muroY + alturaMuroPx / 2;
                g2.setColor(new Color(20, 30, 60, 200));
                g2.fillRoundRect(cotaX + 6, cmY - 8, cmW + 8, 16, 5, 5);
                g2.setColor(new Color(200, 220, 255));
                g2.drawString(cotaMuro, cotaX + 10, cmY + 5);
        }

if (alturaAguaPx > 0) {
        int nFlechas = 6;
        for (int i = 1; i <= nFlechas; i++) {
                double fraccion = (double) i / nFlechas;
                int fy       = simBottom - (int)(alturaAguaPx * fraccion);
                int longitud = (int)(fraccion * 55) + 8;
                int cr = (int)(255 * fraccion);
                int cg = (int)(160 * (1 - fraccion));
                g2.setColor(new Color(cr, cg, 30, 220));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawLine(muroX - longitud, fy, muroX - 4, fy);
                int[] xPts = {muroX - 3, muroX - 11, muroX - 11};
                int[] yPts = {fy,         fy - 5,      fy + 5};
                g2.fillPolygon(xPts, yPts, 3);
                }
                g2.setStroke(new BasicStroke(1f));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.setColor(new Color(255, 160, 60, 200));
                g2.drawString("Presión", muroX - 68, simBottom - alturaAguaPx - 6);
                g2.drawString("hidrostática →", muroX - 68, simBottom - alturaAguaPx + 6);
        }

        double hVal   = Math.min(nivelAgua, alturaMuro);
        double rho    = 1000.0;
        double gAcc   = 9.81;
        double fuerza = (rho * gAcc * Math.pow(hVal, 2)) / 2.0;
        double pMax   = rho * gAcc * hVal / 1000.0;
        double pct    = alturaMuro > 0 ? nivelAgua / alturaMuro * 100.0 : 0;

        String[][] cards = {
                { "Fuerza",   String.format("%.2f kN/m", fuerza / 1000) },
                { "P máx",    String.format("%.2f kPa",  pMax)          },
                { "Llenado",  String.format("%.0f %%",   pct)           },
                { "Estado",   estadoActual.isEmpty() ? "—" : estadoActual.replaceAll("[^\\x20-\\x7E]", "").trim() },
        };
        Color[] cardColors = {
                new Color(0,   130, 210),
                new Color(180,  60,  60),
                new Color(60,  150,  80),
                new Color(140,  80, 180),
        };

        int cardW = (W - 16) / 4;
        int cardH = 44;
        int cardY = H - cardH - 8;
        for (int i = 0; i < cards.length; i++) {
                int cx = 8 + i * cardW;
                g2.setColor(new Color(cardColors[i].getRed(),
                                cardColors[i].getGreen(),
                                cardColors[i].getBlue(), 45));
                g2.fillRoundRect(cx, cardY, cardW - 6, cardH, 8, 8);
                g2.setColor(new Color(cardColors[i].getRed(),
                                cardColors[i].getGreen(),
                                cardColors[i].getBlue(), 170));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(cx, cardY, cardW - 6, cardH, 8, 8);
                g2.setStroke(new BasicStroke(1f));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.setColor(new Color(160, 180, 210));
                g2.drawString(cards[i][0], cx + 8, cardY + 14);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.setColor(Color.WHITE);
                String val = cards[i][1];
                FontMetrics fm = g2.getFontMetrics();
                while (val.length() > 3 && fm.stringWidth(val) > cardW - 18)
                val = val.substring(0, val.length() - 1);
                g2.drawString(val, cx + 8, cardY + 32);
        }

        dibujarIntegral(g2, simRight - 360, H - cardH - 125);
        }

private void dibujarIntegral(Graphics2D g2, int x, int y) {
        double hVal   = Math.min(nivelAgua, alturaMuro);
        double rho    = 1000.0;
        double gVal   = 9.81;
        double b      = 1.0;
        double fuerza = (rho * gVal * b * Math.pow(hVal, 2)) / 2.0;

        int fw = 355, fh = 78;

        g2.setColor(new Color(8, 20, 45, 225));
        g2.fillRoundRect(x - 6, y - 14, fw, fh, 12, 12);

        g2.setColor(new Color(80, 130, 210, 100));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x - 6, y - 14, fw, fh, 12, 12);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.setColor(new Color(180, 225, 255));
        g2.drawString("INTEGRAL HIDROSTÁTICA", x + 12, y + 10);

        g2.setFont(new Font("Serif", Font.ITALIC, 15));
        g2.setColor(new Color(220, 235, 255));
        g2.drawString("F = ∫₀^h ρ · g · y · b , dy", x + 12, y + 33);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(new Color(160, 190, 235));
        g2.drawString(String.format("= (%.0f × %.2f × %.1f × (%.2f)²) / 2", 
                rho, gVal, b, hVal), x + 12, y + 52);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.setColor(new Color(90, 255, 190));
        g2.drawString(String.format("= %.2f kN/m", fuerza / 1000), x + 12, y + 71);
                }
        }

class GraficaPresionPanel extends JPanel {

private double nivelAgua = 0;
private double alturaMuro = 0;

public void actualizar(double hAgua, double hMuro) {
        this.nivelAgua = hAgua;
        this.alturaMuro = hMuro;
        repaint();
}

@Override
protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,        RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,   RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,           RenderingHints.VALUE_RENDER_QUALITY);

        int W = getWidth();
        int H = getHeight();

        GradientPaint bgGrad = new GradientPaint(0, 0, new Color(15, 20, 40),
                                                0, H, new Color(25, 35, 65));
        g2.setPaint(bgGrad);
        g2.fillRect(0, 0, W, H);

        int mL = 62, mR = 20, mT = 52, mB = 90;
        int pX = mL, pY = mT;
        int pW = W - mL - mR;
        int pH = H - mT - mB;

        double hAgua    = nivelAgua;
        double hMuroVal = alturaMuro;
        double h        = Math.min(hAgua, hMuroVal);
        double rho      = 1000.0;
        double gVal     = 9.81;
        double maxProf  = Math.max(1.0, hMuroVal);
        double maxPres  = rho * gVal * maxProf / 1000.0; // kPa
        int    pasos    = 5;

        g2.setColor(new Color(255, 255, 255, 12));
        g2.fillRoundRect(pX, pY, pW, pH, 6, 6);

        g2.setStroke(new BasicStroke(0.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0, new float[]{4, 4}, 0));
        g2.setColor(new Color(255, 255, 255, 30));
        for (int i = 1; i <= pasos; i++) {
                // horizontales (profundidad)
                int gy = pY + pH - (int)(pH * (double)i / pasos);
                g2.drawLine(pX, gy, pX + pW, gy);
                // verticales (presión)
                int gx = pX + (int)(pW * (double)i / pasos);
                g2.drawLine(gx, pY, gx, pY + pH);
        }
        g2.setStroke(new BasicStroke(1f));

        if (h > 0) {
                int stepsAgua = (int)(100.0 * h / maxProf);
                if (stepsAgua < 2) stepsAgua = 2;
                int polyLen = stepsAgua + 3;
                int[] polyX = new int[polyLen];
                int[] polyY = new int[polyLen];
                polyX[0] = pX;
                polyY[0] = pY + pH;
                for (int i = 0; i <= stepsAgua; i++) {
                    double prof = h * i / stepsAgua;
                    double pres = rho * gVal * prof / 1000.0;
                    polyX[i + 1] = pX + (int)(pW * (pres / maxPres));
                    polyY[i + 1] = pY + pH - (int)(pH * (prof / maxProf));
                }
                polyX[polyLen - 1] = pX;
                polyY[polyLen - 1] = pY + pH - (int)(pH * (h / maxProf));

                java.awt.Shape oldClip = g2.getClip();
                g2.setClip(pX, pY, pW, pH + 1);
                GradientPaint areaGrad = new GradientPaint(
                        pX, pY + pH, new Color(0, 150, 255, 180),
                        pX + pW, pY, new Color(0, 220, 255, 30));
                g2.setPaint(areaGrad);
                g2.fillPolygon(polyX, polyY, polyLen);
                g2.setClip(oldClip);

                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int prevCx = pX, prevCy = pY + pH;
                for (int i = 0; i <= 100; i++) {
                    double prof = maxProf * i / 100.0;
                    double pres = rho * gVal * prof / 1000.0;
                    int cx = pX + (int)(pW * (pres / maxPres));
                    int cy = pY + pH - (int)(pH * (prof / maxProf));
                if (i > 0) {
                        float t = (float) i / 100f;
                        if (prof <= h) {
                        g2.setColor(new Color(
                                (int)(0),
                                (int)(140 + t * 80),
                                255));
                } else {
                g2.setColor(new Color(80, 100, 140, 120));
                }
                g2.drawLine(prevCx, prevCy, cx, cy);
                }
                prevCx = cx; prevCy = cy;
        }
                g2.setStroke(new BasicStroke(1f));

                int yNivel = pY + pH - (int)(pH * (h / maxProf));
                int xNivel = pX + (int)(pW * (rho * gVal * h / 1000.0 / maxPres));
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        0, new float[]{6, 4}, 0));
                g2.setColor(new Color(255, 80, 80, 200));
                g2.drawLine(pX, yNivel, xNivel, yNivel);
                g2.setStroke(new BasicStroke(1f));

                g2.setColor(new Color(255, 60, 60));
                g2.fillOval(xNivel - 5, yNivel - 5, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(xNivel - 5, yNivel - 5, 10, 10);
                g2.setStroke(new BasicStroke(1f));

                double presNivel = rho * gVal * h / 1000.0;
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.setColor(new Color(255, 120, 120));
                String lblPres = String.format("%.1f kPa", presNivel);
                g2.drawString(lblPres, xNivel + 8, yNivel - 4);
        }

        g2.setColor(new Color(255, 255, 255, 180));
        g2.setStroke(new BasicStroke(1.8f));
        g2.drawLine(pX, pY, pX, pY + pH);           
        g2.drawLine(pX, pY + pH, pX + pW, pY + pH); 
        g2.setStroke(new BasicStroke(1f));

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        for (int i = 0; i <= pasos; i++) {
                double prof = maxProf * i / pasos;
                int ty = pY + pH - (int)(pH * (prof / maxProf));
                g2.setColor(new Color(255, 255, 255, 120));
                g2.drawLine(pX - 4, ty, pX, ty);
                g2.setColor(new Color(200, 210, 230));
                g2.drawString(String.format("%.1f", prof), pX - 40, ty + 4);
        }

        for (int i = 0; i <= pasos; i++) {
                double pres = maxPres * i / pasos;
                int tx = pX + (int)(pW * (pres / maxPres));
                g2.setColor(new Color(255, 255, 255, 120));
                g2.drawLine(tx, pY + pH, tx, pY + pH + 4);
                g2.setColor(new Color(200, 210, 230));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                String lbl = String.format("%.0f", pres);
                int lblW = g2.getFontMetrics().stringWidth(lbl);
                g2.drawString(lbl, tx - lblW / 2, pY + pH + 16);
        }

        g2.setColor(new Color(160, 180, 220));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        String lblX = "Presión (kPa)";
        int lblXW = g2.getFontMetrics().stringWidth(lblX);
        g2.drawString(lblX, pX + pW / 2 - lblXW / 2, pY + pH + 32);

        java.awt.geom.AffineTransform orig = g2.getTransform();
        g2.rotate(-Math.PI / 2, pX - 48, pY + pH / 2);
        String lblY = "Profundidad (m)";
        int lblYW = g2.getFontMetrics().stringWidth(lblY);
        g2.drawString(lblY, pX - 48 - lblYW / 2, pY + pH / 2 + 4);
        g2.setTransform(orig);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.setColor(new Color(120, 200, 255));
        g2.drawString("PRESIÓN HIDROSTÁTICA", pX, pY - 28);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(new Color(140, 160, 200));
        g2.drawString("P(h) = ρ · g · h", pX, pY - 12);

        double fuerzaTotal = (rho * gVal * Math.pow(h, 2)) / 2.0;
        String[][] cards = {
                { "H agua",   String.format("%.2f m",  hAgua)    },
                { "H muro",   String.format("%.2f m",  hMuroVal) },
                { "P máx",    String.format("%.1f kPa", maxPres)   },
                { "Fuerza",   String.format("%.1f kN/m", fuerzaTotal / 1000.0) },
        };
        Color[] cardColors = {
                new Color(0, 120, 200),
                new Color(60, 140, 80),
                new Color(180, 60, 60),
                new Color(140, 80, 180),
        };

        int cardW   = (W - 20) / 4;
        int cardH   = 44;
        int cardY   = H - cardH - 8;
        for (int i = 0; i < cards.length; i++) {
                int cx = 10 + i * cardW;
                g2.setColor(new Color(cardColors[i].getRed(),
                                        cardColors[i].getGreen(),
                                        cardColors[i].getBlue(), 50));
                g2.fillRoundRect(cx, cardY, cardW - 6, cardH, 8, 8);
                
                g2.setColor(new Color(cardColors[i].getRed(),
                                        cardColors[i].getGreen(),
                                        cardColors[i].getBlue(), 160));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(cx, cardY, cardW - 6, cardH, 8, 8);
                g2.setStroke(new BasicStroke(1f));

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.setColor(new Color(160, 180, 210));
                g2.drawString(cards[i][0], cx + 8, cardY + 14);

                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g2.setColor(Color.WHITE);
                g2.drawString(cards[i][1], cx + 8, cardY + 32);
                }
        }
}

public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
        @Override
        public void run() {
                new MuroContencionPRO().setVisible(true);
                }
        });
}
}