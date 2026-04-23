public class Gerador implements Runnable {
    private final FilaClientes fila;
    private final long inicioSimulacao;
    private final int duracaoSimSeg;

    public Gerador(FilaClientes fila, long inicioSimulacao, int duracaoSimSeg) {
        this.fila = fila;
        this.inicioSimulacao = inicioSimulacao;
        this.duracaoSimSeg = duracaoSimSeg;
    }

    @Override
    public void run() {
        int id = 1;
        while (true) {
            long agoraMs = System.currentTimeMillis() - inicioSimulacao;
            long agoraSeg = agoraMs / Main.escalaMs;
            if (agoraSeg >= duracaoSimSeg) {
                break;
            }

            Cliente c = new Cliente(id++, agoraMs);
            fila.addCliente(c);

            int intervaloSeg = 5 + (int) (Math.random() * (50 - 5 + 1));
            try {
                Thread.sleep(intervaloSeg * Main.escalaMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        fila.marcarFim();
        System.out.printf("%s terminou (%d clientes gerados)%n",
                Thread.currentThread().getName(), id - 1);
    }
}
