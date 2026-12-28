package main.java.br.edu.ifs.delivery.dominio.model;

import main.java.br.edu.ifs.delivery.excecoes.EntidadeNaoEncontradaException;
import main.java.br.edu.ifs.delivery.excecoes.OperacaoInvalidaException;
import main.java.br.edu.ifs.delivery.excecoes.ValidacaoException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Cliente {
    private int id;
    private String nome;
    private String email;
    private String telefone;
    private List<Endereco> enderecos = new ArrayList<>();
    private Set<String> cuponsUsados = new HashSet<>();

    public Cliente(int id, String nome, String email, String telefone) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
    }

    public int getId() {
        return id;
    }

    public List<Endereco> getEnderecos() {
        return enderecos;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public String getNome() {
        return nome;
    }

    public void adicionarEndereco(Endereco endereco){
        enderecos.add(endereco);
    }

    public Endereco buscarEndereco(int id) {
        for (Endereco endereco : enderecos) {
            if (endereco.getId() == id) {
                return endereco;
            }
        }
        throw new EntidadeNaoEncontradaException("Esse id não partence a nenhum endereço");
    }

    public boolean jaUsouCupom(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacaoException("Código do cupom não pode ser vazio.");
        }

        if (this.cuponsUsados == null) {
            return false;
        }

        String codigoNormalizado = codigo.trim().toUpperCase();
        return this.cuponsUsados.contains(codigoNormalizado);
    }

    public void registrarUsoCupom(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacaoException("Código do cupom não pode ser vazio.");
        }

        if (this.cuponsUsados == null) {
            this.cuponsUsados = new HashSet<>();
        }

        String codigoNormalizado = codigo.trim().toUpperCase();
        if (this.cuponsUsados.contains(codigoNormalizado)) {
            throw new OperacaoInvalidaException("Cliente já utilizou este cupom.");
        }

        this.cuponsUsados.add(codigoNormalizado);
    }


}