public class FilaClientes {
    private Cliente[] clientes;
    private volatile int inicio;
    private volatile int fim;
    private volatile int qtde;
    private volatile boolean geradorTerminou;

    public FilaClientes(int capacidade) {
        clientes = new Cliente[capacidade];
    }

    public synchronized void addCliente(Cliente c) {
        while (qtde >= clientes.length) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        clientes[fim] = c;
        fim = (fim + 1) % clientes.length;
        qtde++;
        notifyAll();
    }

    public synchronized Cliente removeCliente() {
        while (qtde == 0 && !geradorTerminou) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (qtde == 0) {
            return null;
        }
        Cliente c = clientes[inicio];
        clientes[inicio] = null;
        inicio = (inicio + 1) % clientes.length;
        qtde--;
        notifyAll();
        return c;
    }

    public synchronized void marcarFim() {
        geradorTerminou = true;
        notifyAll();
    }

    public synchronized int getQtde() {
        return qtde;
    }
}
