import javax.swing.*;
import java.awt.*;
import java.awt.event.*;


public class MuroContencionPRO extends JFrame {


    private JTextField txtAlturaAgua;
    private JTextField txtAlturaMuro;


    private JLabel lblFuerza;
    private JLabel lblEstado;
    private JLabel lblPresion;


    private SimulacionPanel simulacion;

    

    public MuroContencionPRO() {

        setTitle("Simulador de Muro de Contención");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        


        JPanel panelSuperior = new JPanel(new GridLayout(2, 4, 10, 10));
        panelSuperior.setBorder(BorderFactory.createTitledBorder("DATOS"));

        txtAlturaAgua = new JTextField();
        txtAlturaMuro = new JTextField();

        JButton btnCalcular = new JButton("SIMULAR");

        lblFuerza = new JLabel("Fuerza: ");
        lblEstado = new JLabel("Estado: ");
        lblPresion = new JLabel("Presión: ");

        panelSuperior.add(new JLabel("Altura del agua (m):"));
        panelSuperior.add(txtAlturaAgua);

        panelSuperior.add(new JLabel("Altura del muro (m):"));
        panelSuperior.add(txtAlturaMuro);

        panelSuperior.add(btnCalcular);
        panelSuperior.add(lblFuerza);
        panelSuperior.add(lblPresion);
        panelSuperior.add(lblEstado);

        add(panelSuperior, BorderLayout.NORTH);


        simulacion = new SimulacionPanel();
        add(simulacion, BorderLayout.CENTER);


        btnCalcular.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                try {
                    // Datos ingresados
                    double hAgua = Double.parseDouble(txtAlturaAgua.getText());
                    double hMuro = Double.parseDouble(txtAlturaMuro.getText());

                    if (hAgua <= 0 || hMuro <= 0 || hAgua > hMuro) {
                        throw new Exception();
                    }

                    final double rho = 1000.0;   
                    final double g = 9.81;       
                    final double baseMuro = 1.0; 

                    if (hAgua < 0 || hMuro <= 0) {
                    lblEstado.setText("Datos inválidos");
                    return;
                    }
    double hEfectiva = Math.min(hAgua, hMuro);
    double presion = rho * g * hEfectiva;
    double fuerza = (rho * g * baseMuro * Math.pow(hEfectiva, 2)) / 2.0;
    double relacion = hEfectiva / hMuro;

    lblFuerza.setText(
        "Fuerza: " + String.format("%.2f", fuerza / 1000) + " kN/m"
    );

    lblPresion.setText(
        "Presión: " + String.format("%.2f", presion / 1000) + " kPa"
    );

    String estado;

    if (relacion <= 0.30) {
        estado = "SEGURO";
    } else if (relacion <= 0.55) {
        estado = "ESTABLE";
    } else if (relacion <= 0.75) {
        estado = "PRECAUCIÓN";
    } else if (relacion <= 0.89) {
        estado = "RIESGO";
    } else if (relacion < 1.0) {
        estado = "CRÍTICO";
    } else {
        estado = "COLAPSO";
    }

    if (relacion >= 0.85 &&
    relacion < 1.0) {

    estado += " | PRESIÓN EXTREMA";
}


    lblEstado.setText("Estado: " + estado);

simulacion.actualizar(hAgua, hMuro, fuerza, estado);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Ingrese valores válidos. La altura del agua debe ser menor o igual a la altura del muro y ambas mayores a 0."
                    );
                }
            }
        });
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
            setBackground(Color.WHITE);

            // Escala dinámica
            int panelTop = 80;
            int panelBottom = 450;
            int alturaDisponible = panelBottom - panelTop;
            double alturaMaxima = Math.max(nivelAgua, alturaMuro);
            if (alturaMaxima < 1) alturaMaxima = 1; // evitar división por cero
            double escala = alturaDisponible / alturaMaxima;
            int alturaAgua = (int) (nivelAgua * escala);
            int alturaMuroPx = (int) (alturaMuro * escala);

            GradientPaint gradAgua = new GradientPaint(
                    150, panelBottom - alturaAgua, new Color(0, 120, 255, 200),
                    150, panelBottom, new Color(0, 180, 255, 120));
            g2.setPaint(gradAgua);
            g2.fillRect(150, panelBottom - alturaAgua, 250, alturaAgua);

            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font("Arial", Font.PLAIN, 13));
            int maxAltura = (int) Math.ceil(alturaMaxima);
            for (int i = 0; i <= maxAltura; i++) {
                int y = panelBottom - (int) (i * escala);
                g2.drawLine(140, y, 150, y);
                g2.drawString(i + " m", 110, y + 5);
            }

            int muroX = 400;
            int muroY = panelBottom - alturaMuroPx;
            int muroAncho = 60;
            int muroBase = 30;
            int muroBaseAncho = 90;

            g2.setColor(new Color(80, 80, 80, 80));
            g2.fillRoundRect(muroX + 10, muroY + 20, muroAncho, alturaMuroPx, 20, 20);

            g2.setColor(new Color(130, 130, 130));
            g2.fillRoundRect(muroX, muroY, muroAncho, alturaMuroPx, 20, 20);
            
            g2.setColor(new Color(100, 100, 100));
            g2.fillRect(muroX - 15, panelBottom, muroBaseAncho, muroBase);
            
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(muroX, muroY, muroAncho, alturaMuroPx, 20, 20);
            g2.setStroke(new BasicStroke(1));
            
            g2.setColor(new Color(160, 160, 160));
            int bloques = Math.max(3, alturaMuroPx / 30);
            for (int i = 0; i < bloques; i++) {
                int y1 = muroY + 10 + i * (alturaMuroPx / bloques);
                int y2 = y1 + 10;
                g2.drawLine(muroX + 5, y1, muroX + muroAncho - 5, y2);
            }
            
            g2.setFont(new Font("Arial", Font.BOLD, 22));
            g2.setColor(new Color(30, 30, 90));
            g2.drawString("SIMULACIÓN HIDROSTÁTICA", 270, 45);

            
            for (int i = 1; i <= 6; i++) {
                int y = panelBottom - (alturaAgua * i / 6);
                int longitud = 20 + (i * 15);
                g2.setColor(new Color(200, 0, 0, 180));
                g2.setStroke(new BasicStroke(2));
                g2.drawLine(muroX - longitud, y, muroX, y);
                g2.drawLine(muroX, y, muroX - 10, y - 5);
                g2.drawLine(muroX, y, muroX - 10, y + 5);
            }
            g2.setStroke(new BasicStroke(1));

            
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("PRESIÓN", 650, 80);
            g2.drawLine(600, 100, 600, 450);
            g2.drawLine(600, 450, 850, 450);

            
            for (int i = 0; i <= alturaAgua; i++) {
                float ratio = (float) i / (float) (escala * 5);
                if (ratio > 1) ratio = 1;
                Color colorPresion = new Color(
                        (int) (100 + 155 * ratio),
                        (int) (100 + 80 * (1 - ratio)),
                        (int) (255 * (1 - ratio)));
                g2.setColor(colorPresion);
                int largo = (int) (i * 1.2);
                g2.drawLine(600, panelBottom - i, 600 + largo, panelBottom - i);
            }

            
            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            for (int i = 0; i <= 5; i++) {
                int y = panelBottom - (int) (i * escala);
                g2.drawLine(595, y, 600, y);
                g2.drawString(i + " m", 570, y + 5);
            }

            
            Color colorEstado;
            switch (estadoActual) {
                case "SEGURO":
                    colorEstado = new Color(46, 204, 113);
                    break;
                case "ESTABLE":
                    colorEstado = new Color(39, 174, 96);
                    break;
                case "PRECAUCIÓN":
                    colorEstado = new Color(241, 196, 15);
                    break;
                case "RIESGO":
                    colorEstado = new Color(230, 126, 34);
                    break;
                case "CRÍTICO":
                    colorEstado = new Color(231, 76, 60);
                    break;
                default:
                    colorEstado = new Color(120, 0, 0);
            }
            g2.setColor(colorEstado);
            g2.fillRoundRect(700, 500, 200, 50, 20, 20);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(700, 500, 200, 50, 20, 20);
            g2.setStroke(new BasicStroke(1));
            g2.setFont(new Font("Arial", Font.BOLD, 22));
            g2.drawString("Estado: " + estadoActual, 715, 535);


            g2.setFont(new Font("Arial", Font.PLAIN, 13));
            g2.setColor(Color.GRAY);
            g2.drawString("Escala y colores mejorados para visualización", 570, 580);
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