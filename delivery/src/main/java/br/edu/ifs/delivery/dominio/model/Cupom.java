package main.java.br.edu.ifs.delivery.dominio.model;

import main.java.br.edu.ifs.delivery.excecoes.RecursoIndisponivelException;

public class Cupom {
    private String codigo;
    private double desconto;
    private double valorMinimo;
    private int limiteUtilizacoes;
    private int utilizacoes;

    public Cupom(String codigo, double desconto, double valorMinimo, int limiteUtilizacoes) {
        this.codigo = codigo;
        this.desconto = desconto;
        this.valorMinimo = valorMinimo;
        this.limiteUtilizacoes = limiteUtilizacoes;
    }

    public String getCodigo() {
        return codigo;
    }
    
    public double getDesconto() {
        return desconto;
    }

    public double getValorMinimo() {
        return valorMinimo;
    }

    public int getLimiteUtilizacoes() {
        return limiteUtilizacoes;
    }

    public int getUtilizacoes() {
        return utilizacoes;
    }

    public boolean podeSerUsado(double subtotal) {
        if (Double.isNaN(subtotal) || subtotal < 0) {
            return false;
        }

        if (this.utilizacoes >= this.limiteUtilizacoes) {
            return false;
        }

        if (subtotal < this.valorMinimo) {
            return false;
        }

        return true;
    }

    public void registrarUso() {
        if (this.utilizacoes >= this.limiteUtilizacoes) {
            throw new RecursoIndisponivelException("Limite de utilizações do cupom atingido.");
        }

        this.utilizacoes = this.utilizacoes + 1;
    }

    public static boolean validarFormato(String codigo) {
        if (codigo == null) {
            return false;
        }

        String codigoLimpo = codigo.trim();
        if (codigoLimpo.isEmpty()) {
            return false;
        }

        return codigoLimpo.matches("[A-Z]{4}[0-9]{4}");
    }

}