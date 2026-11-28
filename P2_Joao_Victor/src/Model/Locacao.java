package Model;

public class Locacao {
    private int id = -1;
    private Cliente cliente;
    private Carro carro;
    private int dias;
    private double valorTotal;
    private boolean encerrada;

    public Locacao(Cliente cliente, Carro carro, int dias) {
        this.setCliente(cliente);
        this.setCarro(carro);
        this.setDias(dias);
        this.encerrada = false;
        this.calcularValorTotal();
    }

    public Locacao(int id, Cliente cliente, Carro carro, int dias, double valorTotal, boolean encerrada) {
        this.id = id;
        this.cliente = cliente;
        this.carro = carro;
        this.dias = dias;
        this.valorTotal = valorTotal;
        this.encerrada = encerrada;
    }

    public void calcularValorTotal() {
        if (this.carro == null || this.dias <= 0) {
            this.valorTotal = 0.0;
            return;
        }
        double custoDiario = carro.calcularDiaria() + carro.calcularSeguro() + carro.calcularManutencao();
        this.valorTotal = custoDiario * this.dias;
    }

    public int getID() {
        return id;
    }

    public void setID(int id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Selecione um cliente válido.");
        }
        this.cliente = cliente;
    }

    public Carro getCarro() {
        return carro;
    }

    public void setCarro(Carro carro) {
        if (carro == null) {
            throw new IllegalArgumentException("Selecione um veículo válido.");
        }
        this.carro = carro;
        this.calcularValorTotal();
    }

    public int getDias() {
        return dias;
    }

    public void setDias(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("A quantidade de dias deve ser maior que zero.");
        }
        this.dias = dias;
        this.calcularValorTotal();
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public boolean isEncerrada() {
        return encerrada;
    }

    public void setEncerrada(boolean encerrada) {
        this.encerrada = encerrada;
    }

    public String gerarRelatorioEncerramento() {
        String nomeCliente = (cliente != null) ? cliente.getNome() : "Não informado";
        String cpfCliente = (cliente != null) ? cliente.getCpf() : "Não informado";
        String infoCarro = (carro != null)
                ? carro.getTipo() + " - " + carro.getMarca() + " " + carro.getModelo() + " (" + carro.getAno() + ")"
                : "Não informado";
        String relatorioVeiculo = (carro != null) ? carro.gerarRelatorioFechamento() : "";

        return "====== RELATÓRIO DE FECHAMENTO DE CONTRATO ======\n" +
                "Contrato ID: " + id + "\n" +
                "Cliente: " + nomeCliente + " | CPF: " + cpfCliente + "\n" +
                "Veículo: " + infoCarro + "\n" +
                "Diárias contratadas: " + dias + " dia(s)\n" +
                (carro != null
                        ? String.format("Composição diária: Diária R$ %.2f + Seguro R$ %.2f + Manutenção R$ %.2f\n",
                        carro.calcularDiaria(), carro.calcularSeguro(), carro.calcularManutencao())
                        : "") +
                String.format("Valor Total Final: R$ %.2f\n", valorTotal) +
                "Status do Contrato: " + (encerrada ? "Encerrado" : "Em aberto") + "\n" +
                (relatorioVeiculo.isEmpty() ? "" : relatorioVeiculo + "\n") +
                "==================================================";
    }

    @Override
    public String toString() {
        String nomeCliente = (cliente != null) ? cliente.getNome() : "";
        String descCarro = (carro != null) ? (carro.getMarca() + " " + carro.getModelo()) : "";
        return String.format("Locação #%d | %s | %s | %d dia(s) | R$ %.2f",
                id, nomeCliente, descCarro, dias, valorTotal);
    }
}