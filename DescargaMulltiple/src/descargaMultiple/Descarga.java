
package descargaMultiple;


import java.util.Random;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

public class Descarga implements Runnable {

    private String nombre;
    private JProgressBar barra;
    private int velocidad;
    private Random random = new Random();

    public Descarga(String nombre, JProgressBar barra) {
        this.nombre = nombre;
        this.barra = barra;
        this.velocidad = 100 + random.nextInt(300);
    }

    @Override
    public void run() {
        int progreso = 0;
        while (progreso < 100) {
            try {
                Thread.sleep(velocidad);
            } catch (InterruptedException e) {
                return;
            }
            progreso += 1 + random.nextInt(5);
            if (progreso > 100) {
                progreso = 100;
            }
            final int valor = progreso;
            SwingUtilities.invokeLater(() -> barra.setValue(valor));
        }
    }
}