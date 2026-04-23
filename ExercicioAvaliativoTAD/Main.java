import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Main {
    public static final int escalaMs = 5; // escala de tempo: 1 s simulado = 5 ms reais
    public static final int duracaoSimSeg = 2 * 60 * 60;
    public static final int metaEsperaSeg = 120;

    public static void main(String[] args) throws InterruptedException, IOException {
        System.out.println("Janela: 11:00 as 13:00 Meta: espera media <= 120 s");

        int nMin = 1;
        int nMax = 10;
        int nIdeal = -1;
        Resultado ideal = null;

        for (int n = nMin; n <= nMax; n++) {
            System.out.printf("Cenario com %d atendente(s)%n", n);
            FilaClientes fila = new FilaClientes(2000);
            ListaAtendidos atendidos = new ListaAtendidos(2000);
            simular(n, fila, atendidos);
            Resultado r = calcularMetricas(atendidos, n);
            imprimirResultado(r);
            exportarCsv(atendidos, "clientes_n" + n + ".csv");
            if (nIdeal < 0 && r.mediaEspera <= metaEsperaSeg) {
                nIdeal = n;
                ideal = r;
            }
            System.out.println();
        }

        if (nIdeal > 0) {
            System.out.printf("Numero ideal de atendentes: %d%n", nIdeal);
            System.out.printf("Espera media nesse cenario: %.1f s (meta 120 s)%n",
                    ideal.mediaEspera);
        } else {
            System.out.println("Nenhuma configuracao atendeu a meta no intervalo testado.");
        }
    }

    private static void simular(int n, FilaClientes fila, ListaAtendidos atendidos) throws InterruptedException {
        long inicio = System.currentTimeMillis();

        Gerador g = new Gerador(fila, inicio, duracaoSimSeg);
        Thread tGerador = new Thread(g, "Gerador");
        tGerador.start();

        Thread[] tAtendentes = new Thread[n];
        for (int i = 0; i < n; i++) {
            Atendimento a = new Atendimento(fila, atendidos, inicio);
            tAtendentes[i] = new Thread(a, "Atendente-" + (i + 1));
            tAtendentes[i].start();
        }

        tGerador.join();
        for (Thread t : tAtendentes) {
            t.join();
        }
    }

    private static Resultado calcularMetricas(ListaAtendidos atendidos, int n) {
        Cliente[] cs = atendidos.snapshot();
        int total = cs.length;

        double somaEspera = 0;
        double somaAtend = 0;
        double somaLead = 0;
        long maxEspera = 0;
        long maxAtend = 0;

        for (Cliente c : cs) {
            long espera = c.getEspera() / escalaMs;
            long atend = c.getAtendimento() / escalaMs;
            long lead = c.getLeadTime() / escalaMs;
            somaEspera += espera;
            somaAtend += atend;
            somaLead += lead;
            if (espera > maxEspera) maxEspera = espera;
            if (atend > maxAtend) maxAtend = atend;
        }

        Resultado r = new Resultado();
        r.n = n;
        r.throughput = total;
        r.mediaEspera = total == 0 ? 0 : somaEspera / total;
        r.mediaAtend = total == 0 ? 0 : somaAtend / total;
        r.mediaLead = total == 0 ? 0 : somaLead / total;
        r.maxEspera = maxEspera;
        r.maxAtend = maxAtend;
        return r;
    }

    private static void imprimirResultado(Resultado r) {
        System.out.printf("  Throughput (clientes atendidos): %d%n", r.throughput);
        System.out.printf("  Tempo medio de espera em fila:   %.1f s%n", r.mediaEspera);
        System.out.printf("  Tempo medio de atendimento:      %.1f s%n", r.mediaAtend);
        System.out.printf("  Tempo medio no sistema (lead):   %.1f s%n", r.mediaLead);
        System.out.printf("  Maxima espera observada:         %d s%n", r.maxEspera);
        System.out.printf("  Maximo atendimento observado:    %d s%n", r.maxAtend);
        System.out.printf("  Meta (espera <= 120 s):          %s%n",
                r.mediaEspera <= metaEsperaSeg ? "CUMPRIDA" : "NAO CUMPRIDA");
    }

    private static void exportarCsv(ListaAtendidos atendidos, String arquivo) throws IOException {
        Cliente[] cs = atendidos.snapshot();
        Cliente[] ordenado = new Cliente[cs.length];
        for (int i = 0; i < cs.length; i++) ordenado[i] = cs[i];
        for (int i = 1; i < ordenado.length; i++) {
            Cliente atual = ordenado[i];
            int j = i - 1;
            while (j >= 0 && ordenado[j].getId() > atual.getId()) {
                ordenado[j + 1] = ordenado[j];
                j--;
            }
            ordenado[j + 1] = atual;
        }

        PrintWriter pw = new PrintWriter(new FileWriter(arquivo));
        pw.println("Cliente,tempoEspera,TempoAtendimento,TempoTotal");
        for (Cliente c : ordenado) {
            long espera = c.getEspera() / escalaMs;
            long atend = c.getAtendimento() / escalaMs;
            long total = c.getLeadTime() / escalaMs;
            pw.printf("%d,%d,%d,%d%n", c.getId(), espera, atend, total);
        }
        pw.close();
    }

    static class Resultado {
        int n;
        int throughput;
        double mediaEspera;
        double mediaAtend;
        double mediaLead;
        long maxEspera;
        long maxAtend;
    }
}
