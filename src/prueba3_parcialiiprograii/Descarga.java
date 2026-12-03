package prueba3_parcialiiprograii;


public class Descarga implements Runnable {

    private final DescargaMultiple ventana;
    private final int indice;
    private final int retardo; 

    public Descarga(DescargaMultiple ventana, int indice) {
        this.ventana = ventana;
        this.indice = indice;
        this.retardo = 30 + (int) (Math.random() * 150);
    }

    @Override
    public void run() {
        int progreso = 0;
        try {
            while (progreso < 100 && !ventana.cancelado) {
                Thread.sleep(retardo);
                progreso++;
                ventana.actualizar(indice, progreso);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        ventana.terminado(indice, progreso == 100);
    }
}
