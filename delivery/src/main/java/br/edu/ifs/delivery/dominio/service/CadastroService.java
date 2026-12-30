package main.java.br.edu.ifs.delivery.dominio.service;

import main.java.br.edu.ifs.delivery.dominio.enums.StatusEntregador;
import main.java.br.edu.ifs.delivery.dominio.model.Cliente;
import main.java.br.edu.ifs.delivery.dominio.model.Cupom;
import main.java.br.edu.ifs.delivery.dominio.model.Entregador;
import main.java.br.edu.ifs.delivery.dominio.model.Produto;
import main.java.br.edu.ifs.delivery.dominio.model.Restaurante;
import main.java.br.edu.ifs.delivery.excecoes.EntidadeNaoEncontradaException;
import main.java.br.edu.ifs.delivery.excecoes.OperacaoInvalidaException;
import main.java.br.edu.ifs.delivery.excecoes.ValidacaoException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CadastroService {
    private final Map<Integer, Cliente> clientes = new HashMap<>();
    private final Map<Integer, Restaurante> restaurantes = new HashMap<>();
    private final Map<Integer, Entregador> entregadores = new HashMap<>();
    private final Map<String, Cupom> cupons = new HashMap<>();
    private int proximoId = 1;

    public Cliente cadastrarCliente(String nome, String email, String telefone) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("Nome do cliente é obrigatório.");
        }
        Cliente cliente = new Cliente(gerarId(), nome.trim(), email, telefone);
        clientes.put(cliente.getId(), cliente);
        return cliente;
    }

    public Restaurante cadastrarRestaurante(String nome, double taxaEntrega) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("Nome do restaurante é obrigatório.");
        }
        if (Double.isNaN(taxaEntrega) || taxaEntrega < 0) {
            throw new ValidacaoException("Taxa de entrega inválida.");
        }
        int id = gerarId();
        Restaurante restaurante = new Restaurante(id, nome.trim(), taxaEntrega);
        restaurantes.put(restaurante.getId(), restaurante);
        return restaurante;
    }

    public Entregador cadastrarEntregador(String nome, String telefone) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("Nome do entregador é obrigatório.");
        }
        Entregador entregador = new Entregador(gerarId(), nome.trim(), telefone, StatusEntregador.DISPONIVEL);
        entregadores.put(entregador.getId(), entregador);
        return entregador;
    }

    public Cupom cadastrarCupom(String codigo, double desconto, double valorMinimo, int limiteUtilizacoes) {
        if (!Cupom.validarFormato(codigo)) {
            throw new ValidacaoException("Código de cupom inválido.");
        }
        String codigoNormalizado = codigo.trim().toUpperCase();
        if (cupons.containsKey(codigoNormalizado)) {
            throw new OperacaoInvalidaException("Já existe um cupom cadastrado com esse código.");
        }
        if (desconto <= 0 || valorMinimo < 0 || limiteUtilizacoes <= 0) {
            throw new ValidacaoException("Valores do cupom inválidos.");
        }
        Cupom cupom = new Cupom(codigoNormalizado, desconto, valorMinimo, limiteUtilizacoes);
        cupons.put(codigoNormalizado, cupom);
        return cupom;
    }

    public Cliente buscarCliente(int id) {
        Cliente cliente = clientes.get(id);
        if (cliente == null) {
            throw new EntidadeNaoEncontradaException("Cliente não encontrado: " + id);
        }
        return cliente;
    }

    public Restaurante buscarRestaurante(int id) {
        Restaurante restaurante = restaurantes.get(id);
        if (restaurante == null) {
            throw new EntidadeNaoEncontradaException("Restaurante não encontrado: " + id);
        }
        return restaurante;
    }

    public Entregador buscarEntregador(int id) {
        Entregador entregador = entregadores.get(id);
        if (entregador == null) {
            throw new EntidadeNaoEncontradaException("Entregador não encontrado: " + id);
        }
        return entregador;
    }

    public Cupom buscarCupom(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacaoException("Código do cupom não pode ser vazio.");
        }
        Cupom cupom = cupons.get(codigo.trim().toUpperCase());
        if (cupom == null) {
            throw new EntidadeNaoEncontradaException("Cupom não encontrado: " + codigo);
        }
        return cupom;
    }

    public List<Cliente> listarClientes() {
        return new ArrayList<>(clientes.values());
    }

    public List<Restaurante> listarRestaurantes() {
        return new ArrayList<>(restaurantes.values());
    }

    public List<Entregador> listarEntregadores() {
        return new ArrayList<>(entregadores.values());
    }

    public Optional<Entregador> buscarEntregadorDisponivel() {
        return entregadores.values().stream()
                .filter(e -> e.getStatus() == StatusEntregador.DISPONIVEL)
                .findFirst();
    }

    public List<Produto> consultarCardapio(int restauranteId, String nome, Double precoMin, Double precoMax) {
        Restaurante restaurante = buscarRestaurante(restauranteId);
        String filtroNome = nome == null ? "" : nome.trim().toLowerCase();

        return restaurante.getCardapio().stream()
                .filter(p -> filtroNome.isEmpty() || p.getNome().toLowerCase().contains(filtroNome))
                .filter(p -> precoMin == null || p.getPreco() >= precoMin)
                .filter(p -> precoMax == null || p.getPreco() <= precoMax)
                .toList();
    }

    private int gerarId() {
        return proximoId++;
    }
}