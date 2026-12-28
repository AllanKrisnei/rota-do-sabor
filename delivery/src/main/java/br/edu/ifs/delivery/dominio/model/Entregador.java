package main.java.br.edu.ifs.delivery.dominio.model;

import main.java.br.edu.ifs.delivery.dominio.enums.StatusEntregador;
import main.java.br.edu.ifs.delivery.excecoes.EstadoInvalidoException;


public class Entregador {
    private int id;
    private String nome;
    private String telefone;
    private StatusEntregador status;

    public Entregador(int id, String nome, String telefone, StatusEntregador status) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public StatusEntregador getStatus() {
        return status;
    }

    public StatusEntregador ocupar(){
        if (status == StatusEntregador.OCUPADO){
            throw new EstadoInvalidoException("Esse entregador ja esta ocupado");
        }
       this.status = StatusEntregador.OCUPADO;
        return this.status;
    }

    public StatusEntregador liberar(){
        if (status == StatusEntregador.DISPONIVEL){
            throw new EstadoInvalidoException("Esse entregador ja esta disponivel");
        }
        this.status = StatusEntregador.DISPONIVEL;
        return this.status;
    }

}