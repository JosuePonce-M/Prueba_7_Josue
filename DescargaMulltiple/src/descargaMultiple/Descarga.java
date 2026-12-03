
package descargaMultiple;


import java.util.Random;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

public class Descarga implements Runnable {

    private String nombre;
    private JProgressBar barra;
    private DescargaMultiple ventana;
    private int velocidad;
    private Random random = new Random();

     public Descarga(String nombre, JProgressBar barra, DescargaMultiple ventana) {
    this.nombre = nombre;
    this.barra = barra;
    this.ventana = ventana;
    this.velocidad = 100 + random.nextInt(300);
        }

    @Override
   public void run() {
        int progreso = 0;
        int siguienteAviso = 10;
        while (progreso < 100) {
            if (ventana.isCancelado()) {
                ventana.log(nombre + ": Descarga cancelada");
                return;
            }
            try {
                Thread.sleep(velocidad);
            } catch (InterruptedException e) {
                ventana.log(nombre + ": Descarga cancelada");
                return;
            }
            progreso += 1 + random.nextInt(5);
            if (progreso > 100) {
                progreso = 100;
            }
            final int valor = progreso;
            SwingUtilities.invokeLater(() -> barra.setValue(valor));
            if (progreso >= siguienteAviso && progreso < 100) {
                ventana.log(nombre + ": Descarga al " + progreso + "%");
                siguienteAviso = (progreso / 10 + 1) * 10;
            }
        }
        ventana.log(nombre + ": descarga completada");
        ventana.descargaCompletada();
    }
}