package main.java.br.edu.ifs.delivery.dominio.model;

import java.util.ArrayList;
import java.util.List;

public class Restaurante {

    private int id;
    private String nome;
    private Double taxaEntrega;
    private List<Produto> cardapio = new ArrayList<>();

    public Restaurante(int id, String nome, double preco, boolean disponivel, int id1, String nome1, Double taxaEntrega, List<Produto> cardapio) {
        this.id = id1;
        this.nome = nome1;
        this.taxaEntrega = taxaEntrega;
        this.cardapio = cardapio;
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

    public void adicionarProduto(Produto produto){
        cardapio.add(produto);
    }

    public Produto buscarProduto(int id){
        return cardapio.get(id);
    }

    public void setTaxaEntrega(Double taxaEntrega) {
        this.taxaEntrega = taxaEntrega;
    }
}