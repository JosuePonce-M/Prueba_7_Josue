
package descargaMultiple;



import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class DescargaMultiple extends JFrame {

    private JProgressBar barra1;
    private JProgressBar barra2;
    private JProgressBar barra3;
    private JTextArea txtBitacora;
    private JButton btnIniciar;
    private JButton btnCancelar;
    private Thread hilo1;
    private Thread hilo2;
    private Thread hilo3;

    private volatile boolean cancelado = false;
    private int completadas = 0;

    public DescargaMultiple() {
        setTitle("Descarga Múltiple");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        barra1 = new JProgressBar(0, 100);
        barra2 = new JProgressBar(0, 100);
        barra3 = new JProgressBar(0, 100);
        barra1.setStringPainted(true);
        barra2.setStringPainted(true);
        barra3.setStringPainted(true);

        JPanel panelBarras = new JPanel(new GridLayout(3, 2, 5, 5));
        panelBarras.add(new JLabel("Archivo 1"));
        panelBarras.add(barra1);
        panelBarras.add(new JLabel("Archivo 2"));
        panelBarras.add(barra2);
        panelBarras.add(new JLabel("Archivo 3"));
        panelBarras.add(barra3);
        add(panelBarras, BorderLayout.NORTH);

        txtBitacora = new JTextArea();
        txtBitacora.setEditable(false);
        add(new JScrollPane(txtBitacora), BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();
        btnIniciar = new JButton("Iniciar descargas");
        btnCancelar = new JButton("Cancelar");
        btnCancelar.setEnabled(false);
        panelBotones.add(btnIniciar);
        panelBotones.add(btnCancelar);
        add(panelBotones, BorderLayout.SOUTH);

        btnIniciar.addActionListener(e -> iniciarDescargas());
        btnCancelar.addActionListener(e -> cancelarDescargas());
    }

    private void iniciarDescargas() {
        cancelado = false;
        synchronized (this) {
            completadas = 0;
        }
        txtBitacora.setText("");
        btnIniciar.setEnabled(false);
        btnCancelar.setEnabled(true);

        barra1.setValue(0);
        barra2.setValue(0);
        barra3.setValue(0);

      hilo1 = new Thread(new Descarga("Archivo 1", barra1, this));
       hilo2 = new Thread(new Descarga("Archivo 2", barra2, this));
        hilo3 = new Thread(new Descarga("Archivo 3", barra3, this));

        hilo1.start();
        hilo2.start();
        hilo3.start();
    }

    private void cancelarDescargas() {
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que quieres cancelar las descargas?",
                "Cancelar", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION || !btnCancelar.isEnabled()) {
            return;
        }
        cancelado = true;
        hilo1.interrupt();
        hilo2.interrupt();
        hilo3.interrupt();
        log("Descargas canceladas por el usuario");
        btnIniciar.setEnabled(true);
        btnCancelar.setEnabled(false);
    }

    public boolean isCancelado() {
        return cancelado;
    }

    public void log(String mensaje) {
        SwingUtilities.invokeLater(() -> txtBitacora.append(mensaje + "\n"));
    }

    public synchronized void descargaCompletada() {
        completadas++;
        if (completadas == 3) {
            log("Todas las descargas han finalizado.");
            SwingUtilities.invokeLater(() -> {
                btnIniciar.setEnabled(true);
                btnCancelar.setEnabled(false);
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DescargaMultiple().setVisible(true));
    }
}