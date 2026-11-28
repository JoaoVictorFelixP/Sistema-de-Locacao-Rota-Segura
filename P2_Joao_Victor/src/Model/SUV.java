package Model;

public class SUV extends Carro {

    public SUV(Marca marca, String modelo, int ano, String cor) {
        super(marca, modelo, ano, cor);
    }

    public SUV(Marca marca, String modelo, int ano, String cor, boolean ocupado) {
        super(marca, modelo, ano, cor, ocupado);
    }

    public SUV(String marca, String modelo, int ano, String cor, boolean ocupado) {
        super(marca, modelo, ano, cor, ocupado);
    }

    @Override
    public String getTipo() {
        return "SUV";
    }

    @Override
    public double calcularDiaria() {
        return 120.0;
    }

    @Override
    public double calcularSeguro() {
        return 160.0;
    }

    @Override
    public double calcularManutencao() {
        return 400.0;
    }
}