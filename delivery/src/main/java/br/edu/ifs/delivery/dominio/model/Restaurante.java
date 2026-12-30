package main.java.br.edu.ifs.delivery.dominio.model;

import main.java.br.edu.ifs.delivery.excecoes.EntidadeNaoEncontradaException;

import java.util.ArrayList;
import java.util.List;

public class Restaurante {

    private int id;
    private String nome;
    private Double taxaEntrega;
    private List<Produto> cardapio = new ArrayList<>();

    public Restaurante(int id, String nome, Double taxaEntrega) {
        this.id = id;
        this.nome = nome;
        this.taxaEntrega = taxaEntrega;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Double getTaxaEntrega() {
        return taxaEntrega;
    }

    public List<Produto> getCardapio() {
        return cardapio;
    }

    public void adicionarProduto(Produto produto) {
        cardapio.add(produto);
    }

    public Produto buscarProduto(int id) {
        for (Produto produto : cardapio) {
            if (produto.getId() == id) {
                return produto;
            }
        }
        throw new EntidadeNaoEncontradaException("Esse id não pertence a nenhum produto");
    }

    public void setTaxaEntrega(Double taxaEntrega) {
        this.taxaEntrega = taxaEntrega;
    }
}
