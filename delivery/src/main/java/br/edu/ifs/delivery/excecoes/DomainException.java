package main.java.br.edu.ifs.delivery.excecoes;

public class DomainException extends RuntimeException {
    public DomainException(String mensagem) {
            super(mensagem);
    }
}

