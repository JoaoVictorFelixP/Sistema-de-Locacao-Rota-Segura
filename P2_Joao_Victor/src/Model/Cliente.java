package Model;

public class Cliente {
    private int id = -1;
    private String nome;
    private String cpf;
    private String email;
    private static int qtd = 0;

    public static int getQuantidade() {
        return qtd;
    }

    public Cliente(String n, String c, String e) {
        qtd += 1;
        this.setNome(n);
        this.setCpf(c);
        this.setEmail(e);
    }

    public int getID() {
        return id;
    }

    public void setID(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public String getEmail() {
        return email;
    }

    public void setNome(String n) {
        this.nome = n;
    }

    public void setCpf(String c) {
        this.cpf = c;
    }

    public void setEmail(String e) {
        this.email = e;
    }

    @Override
    public String toString() {
        return "Cliente: " + nome + " | CPF: " + cpf + " | E-mail: " + email;
    }
}