public class Cliente {
    private int id;
    private Estado estado;
    private long tempoChegada;
    private long tempoInicioAtendimento;
    private long tempoFimAtendimento;

    public Cliente(int id, long tempoChegada) {
        this.id = id;
        this.estado = Estado.ESPERANDO;
        this.tempoChegada = tempoChegada;
    }

    public int getId() {
        return id;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public long getTempoChegada() {
        return tempoChegada;
    }

    public long getTempoInicioAtendimento() {
        return tempoInicioAtendimento;
    }

    public void setTempoInicioAtendimento(long t) {
        this.tempoInicioAtendimento = t;
    }

    public long getTempoFimAtendimento() {
        return tempoFimAtendimento;
    }

    public void setTempoFimAtendimento(long t) {
        this.tempoFimAtendimento = t;
    }

    public long getEspera() {
        return tempoInicioAtendimento - tempoChegada;
    }

    public long getAtendimento() {
        return tempoFimAtendimento - tempoInicioAtendimento;
    }

    public long getLeadTime() {
        return tempoFimAtendimento - tempoChegada;
    }

    @Override
    public String toString() {
        return id + ":" + estado;
    }
}
