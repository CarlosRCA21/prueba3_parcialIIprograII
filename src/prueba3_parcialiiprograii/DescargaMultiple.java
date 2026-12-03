package prueba3_parcialiiprograii;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.*;

public class DescargaMultiple extends JFrame {

    private static final int TOTAL = 3;

    private final JProgressBar[] barras = new JProgressBar[TOTAL];
    private final JTextArea bitacora = new JTextArea(10, 25);
    private final JButton btnIniciar = new JButton("Iniciar descargas");
    private final JButton btnCancelar = new JButton("Cancelar");

    
    volatile boolean cancelado;
    
    private int completadas;
    private int terminados;

    public DescargaMultiple() {
        super("Descarga Múltiple");

        JPanel panelBarras = new JPanel(new GridLayout(TOTAL, 2, 5, 5));
        for (int i = 0; i < TOTAL; i++) {
            barras[i] = new JProgressBar(0, 100);
            barras[i].setStringPainted(true);
            panelBarras.add(new JLabel("Archivo " + (i + 1)));
            panelBarras.add(barras[i]);
        }

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotones.add(btnIniciar);
        panelBotones.add(btnCancelar);
        btnCancelar.setEnabled(false);

        // Lado izquierdo: barras arriba y botones abajo
        JPanel panelIzquierdo = new JPanel(new BorderLayout());
        panelIzquierdo.add(panelBarras, BorderLayout.NORTH);
        panelIzquierdo.add(panelBotones, BorderLayout.SOUTH);

        bitacora.setEditable(false);

        // Ventana dividida en dos columnas: izquierda y bitácora a la derecha
        setLayout(new GridLayout(1, 2, 10, 0));
        add(panelIzquierdo);
        add(new JScrollPane(bitacora));

        btnIniciar.addActionListener(e -> iniciar());
        btnCancelar.addActionListener(e -> cancelar());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private synchronized void iniciar() {
        cancelado = false;
        completadas = 0;
        terminados = 0;
        bitacora.setText("");
        btnIniciar.setEnabled(false);
        btnCancelar.setEnabled(true);

        for (int i = 0; i < TOTAL; i++) {
            barras[i].setValue(0);
            new Thread(new Descarga(this, i)).start();
        }
    }

    private void cancelar() {
        cancelado = true;
        btnCancelar.setEnabled(false);
        bitacora.append("Descargas canceladas\n");
    }

    void actualizar(int i, int progreso) {
        SwingUtilities.invokeLater(() -> {
            barras[i].setValue(progreso);
            if (progreso % 10 == 0 && progreso < 100) {
                bitacora.append("Archivo " + (i + 1) + ": descarga al " + progreso + "%\n");
            }
        });
    }


    synchronized void terminado(int i, boolean completo) {
        if (completo) {
            completadas++;
        }
        terminados++;
        boolean todasCompletas = completadas == TOTAL;
        boolean finCiclo = terminados == TOTAL;

        SwingUtilities.invokeLater(() -> {
            if (completo) {
                bitacora.append("Archivo " + (i + 1) + ": descarga completada\n");
            }
            if (todasCompletas) {
                bitacora.append("Todas las descargas han finalizado\n");
            }
            if (finCiclo) {
                btnIniciar.setEnabled(true);
                btnCancelar.setEnabled(false);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DescargaMultiple().setVisible(true));
    }
}
