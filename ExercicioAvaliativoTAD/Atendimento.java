public class Atendimento implements Runnable {
    private final FilaClientes fila;
    private final ListaAtendidos atendidos;
    private final long inicioSimulacao;

    public Atendimento(FilaClientes fila, ListaAtendidos atendidos, long inicioSimulacao) {
        this.fila = fila;
        this.atendidos = atendidos;
        this.inicioSimulacao = inicioSimulacao;
    }

    @Override
    public void run() {
        Cliente cliente;
        while ((cliente = fila.removeCliente()) != null) {
            atender(cliente);
            atendidos.add(cliente);
        }
        System.out.printf("%s terminou%n", Thread.currentThread().getName());
    }

    private void atender(Cliente cliente) {
        long agora = System.currentTimeMillis() - inicioSimulacao;
        cliente.setTempoInicioAtendimento(agora);
        cliente.setEstado(Estado.EM_ATENDIMENTO);

        int duracaoSeg = 30 + (int) (Math.random() * (120 - 30 + 1));
        try {
            Thread.sleep(duracaoSeg * Main.escalaMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        long fim = System.currentTimeMillis() - inicioSimulacao;
        cliente.setTempoFimAtendimento(fim);
        cliente.setEstado(Estado.ATENDIDO);
    }
}
