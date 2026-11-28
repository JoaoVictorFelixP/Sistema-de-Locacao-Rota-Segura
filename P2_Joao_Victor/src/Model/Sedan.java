package Model;

public class Sedan extends Carro {

    public Sedan(Marca marca, String modelo, int ano, String cor) {
        super(marca, modelo, ano, cor);
    }

    public Sedan(Marca marca, String modelo, int ano, String cor, boolean ocupado) {
        super(marca, modelo, ano, cor, ocupado);
    }

    public Sedan(String marca, String modelo, int ano, String cor, boolean ocupado) {
        super(marca, modelo, ano, cor, ocupado);
    }

    @Override
    public String getTipo() {
        return "Sedan";
    }

    @Override
    public double calcularDiaria() {
        return 180.0;
    }

    @Override
    public double calcularSeguro() {
        return 250.0;
    }

    @Override
    public double calcularManutencao() {
        return 700.0;
    }
}