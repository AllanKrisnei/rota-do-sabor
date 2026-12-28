package main.java.br.edu.ifs.delivery.excecoes;

public class EstadoInvalidoException extends RuntimeException {
    public EstadoInvalidoException(String message) {
        super(message);
    }
}
