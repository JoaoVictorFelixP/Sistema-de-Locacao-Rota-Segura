package Model;

public class Popular extends Carro {

    public Popular(Marca marca, String modelo, int ano, String cor) {
        super(marca, modelo, ano, cor);
    }

    public Popular(Marca marca, String modelo, int ano, String cor, boolean ocupado) {
        super(marca, modelo, ano, cor, ocupado);
    }

    public Popular(String marca, String modelo, int ano, String cor, boolean ocupado) {
        super(marca, modelo, ano, cor, ocupado);
    }

    @Override
    public String getTipo() {
        return "Popular";
    }

    @Override
    public double calcularDiaria() {
        return 150.0;
    }

    @Override
    public double calcularSeguro() {
        return 200.0;
    }

    @Override
    public double calcularManutencao() {
        return 600.0;
    }
}