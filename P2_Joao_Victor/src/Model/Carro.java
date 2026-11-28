package Model;

import GUI.GeradorRelatorio;

public class Carro implements GeradorRelatorio {
    private int id = -1;
    private Marca marca;
    private String modelo;
    private int ano;
    private String cor;
    private boolean ocupado;
    private static int qtd = 0;

    public static int getQuantidade() {
        return Model.Carro.qtd;
    }

    public Carro(Marca marca, String modelo, int ano, String cor) {
        Model.Carro.qtd += 1;
        this.setMarca(marca);
        this.setModelo(modelo);
        this.setAno(ano);
        this.setCor(cor);
        this.ocupado = false;
    }

    public Carro(String m, String mo, int a, boolean o) {
        Model.Carro.qtd += 1;
        this.setAno(a);
        this.setCor("");
        this.setOcupado(o);
        this.setMarca(m);
        this.setModelo(mo);
    }

    public Carro(String m, String mo, int a, String c, boolean o) {
        Model.Carro.qtd += 1;
        this.setAno(a);
        this.setCor(c);
        this.setOcupado(o);
        this.setMarca(m);
        this.setModelo(mo);
    }

    public Carro(Marca m, String mo, int a, String c, boolean o) {
        Model.Carro.qtd += 1;
        this.setAno(a);
        this.setCor(c);
        this.setOcupado(o);
        this.setMarca(m);
        this.setModelo(mo);
    }

    public String getTipo() {
        return "Carro";
    }

    public int getID() {
        return id;
    }

    public void setID(int id) {
        this.id = id;
    }

    public boolean isOcupado() {
        return ocupado;
    }

    public void setOcupado(boolean ocupado) {
        this.ocupado = ocupado;
    }

    public String getMarca() {
        return (this.marca != null) ? this.marca.getNome() : "";
    }

    public void setMarca(Marca m) {
        this.marca = m;
    }

    public void setMarca(String marca) {
        Marca mc = new Marca(marca);
        this.marca = mc;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        if (ano < 1900 || ano > 2077) {
            throw new IllegalArgumentException("Erro, o carro é muito antigo, só aceitamos carros do ano 1900 para cima");
        }
        this.ano = ano;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    @Override
    public String toString() {
        String desc = "";
        desc += "Categoria: " + this.getTipo() + "\n";
        desc += "Marca: " + this.getMarca() + "\n";
        desc += "Modelo: " + this.getModelo() + "\n";
        desc += "Ano: " + Integer.toString(this.getAno());
        return desc;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !(obj instanceof Carro)) {
            return false;
        }
        Carro cmp = (Carro) obj;
        return this.getMarca().equals(cmp.getMarca()) &&
                this.getModelo().equals(cmp.getModelo()) &&
                (this.getAno() == cmp.getAno());
    }

    public double calcularDiaria() {
        return 100.0;
    }

    public double calcularSeguro() {
        return 150.0;
    }

    public double calcularManutencao() {
        return 500.0;
    }

    @Override
    public void gerarContrato() {
        System.out.println("Gerando contrato padrão para o veículo: " + getModelo());
    }

    @Override
    public String gerarRelatorioFechamento() {
        return "Relatório do Veículo (" + getTipo() + "): " + getModelo() + " | Ano: " + getAno();
    }
}