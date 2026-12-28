package main.java.br.edu.ifs.delivery.dominio.model;

public class Endereco{
    private int id;
    private String rua;
    private int numero;
    private String bairro;
    private String cidade;
    private String complemento;

    public Endereco(int id, String rua, int numero, String bairro, String cidade, String complemento) {
        this.id = id;
        this.rua = rua;
        this.numero = numero;
        this.bairro = bairro;
        this.cidade = cidade;
        this.complemento = complemento;
    }

    public int getId() {
        return id;
    }

    public String getRua() {
        return rua;
    }

    public int getNumero() {
        return numero;
    }

    public String getBairro() {
        return bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public String getComplemento() {
        return complemento;
    }

    @java.lang.Override
    public java.lang.String toString() {
        return "Endereco{" +
                "id=" + id +
                ", rua='" + rua + '\'' +
                ", numero=" + numero +
                ", bairro='" + bairro + '\'' +
                ", cidade='" + cidade + '\'' +
                ", complemento='" + complemento + '\'' +
                '}';
    }
}