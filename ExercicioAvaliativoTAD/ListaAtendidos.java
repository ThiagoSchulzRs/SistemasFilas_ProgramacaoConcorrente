public class ListaAtendidos {
    private Cliente[] clientes;
    private volatile int qtde;

    public ListaAtendidos(int capacidade) {
        clientes = new Cliente[capacidade];
    }

    public synchronized void add(Cliente c) {
        if (qtde >= clientes.length) {
            Cliente[] maior = new Cliente[clientes.length * 2];
            for (int i = 0; i < qtde; i++) {
                maior[i] = clientes[i];
            }
            clientes = maior;
        }
        clientes[qtde++] = c;
    }

    public synchronized int getQtde() {
        return qtde;
    }

    public synchronized Cliente[] snapshot() {
        Cliente[] copia = new Cliente[qtde];
        for (int i = 0; i < qtde; i++) {
            copia[i] = clientes[i];
        }
        return copia;
    }
}
