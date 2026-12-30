package main.java.br.edu.ifs.delivery.dominio.service;

import main.java.br.edu.ifs.delivery.dominio.enums.FormaPagamento;
import main.java.br.edu.ifs.delivery.dominio.enums.StatusPedido;
import main.java.br.edu.ifs.delivery.dominio.model.Cliente;
import main.java.br.edu.ifs.delivery.dominio.model.Cupom;
import main.java.br.edu.ifs.delivery.dominio.model.Endereco;
import main.java.br.edu.ifs.delivery.dominio.model.Entregador;
import main.java.br.edu.ifs.delivery.dominio.model.Pedido;
import main.java.br.edu.ifs.delivery.dominio.model.Produto;
import main.java.br.edu.ifs.delivery.dominio.model.Restaurante;
import main.java.br.edu.ifs.delivery.excecoes.EntidadeNaoEncontradaException;
import main.java.br.edu.ifs.delivery.excecoes.OperacaoInvalidaException;
import main.java.br.edu.ifs.delivery.excecoes.RecursoIndisponivelException;
import main.java.br.edu.ifs.delivery.excecoes.ValidacaoException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PedidoService {
    private final Map<Integer, Pedido> pedidos = new HashMap<>();
    private final CadastroService cadastroService;
    private int proximoId = 1;

    public PedidoService(CadastroService cadastroService) {
        if (cadastroService == null) {
            throw new ValidacaoException("CadastroService não pode ser nulo.");
        }
        this.cadastroService = cadastroService;
    }

    public Pedido criarPedido(int clienteId, int restauranteId) {
        Cliente cliente = cadastroService.buscarCliente(clienteId);
        Restaurante restaurante = cadastroService.buscarRestaurante(restauranteId);

        Pedido pedido = new Pedido(gerarId(), cliente, restaurante);
        pedidos.put(pedido.getId(), pedido);
        return pedido;
    }

    public void adicionarItem(int pedidoId, int produtoId, int qtd) {
        Pedido pedido = buscarPedido(pedidoId);
        Produto produto = pedido.getRestaurante().buscarProduto(produtoId);
        pedido.adicionarItem(produto, qtd);
    }

    public void alterarQuantidade(int pedidoId, int produtoId, int qtd) {
        Pedido pedido = buscarPedido(pedidoId);
        pedido.alterarQuantidade(produtoId, qtd);
    }

    public void removerItem(int pedidoId, int produtoId) {
        Pedido pedido = buscarPedido(pedidoId);
        pedido.removerItem(produtoId);
    }

    public void definirEndereco(int pedidoId, int enderecoId) {
        Pedido pedido = buscarPedido(pedidoId);
        Endereco endereco = pedido.getCliente().buscarEndereco(enderecoId);
        pedido.definirEndereco(endereco);
    }

    public void definirPagamento(int pedidoId, FormaPagamento formaPagamento) {
        Pedido pedido = buscarPedido(pedidoId);
        pedido.definirFormaPagamento(formaPagamento);
    }

    public void aplicarCupom(int pedidoId, String codigoCupom) {
        Pedido pedido = buscarPedido(pedidoId);
        Cupom cupom = cadastroService.buscarCupom(codigoCupom);
        pedido.aplicarCupom(cupom);
    }

    public void confirmarPedido(int pedidoId) {
        Pedido pedido = buscarPedido(pedidoId);
        Entregador entregador = cadastroService.buscarEntregadorDisponivel()
                .orElseThrow(() -> new RecursoIndisponivelException("Nenhum entregador disponível no momento."));

        pedido.confirmar(entregador);

        if (pedido.getFormaPagamento() == FormaPagamento.PIX && !pedido.isPago()) {
            pedido.registrarPagamento();
        }
    }

    public void avancarPreparo(int pedidoId) {
        Pedido pedido = buscarPedido(pedidoId);
        if (pedido.getStatus() != StatusPedido.CONFIRMADO) {
            throw new OperacaoInvalidaException("Pedido precisa estar CONFIRMADO para iniciar o preparo.");
        }
        pedido.avancarStatus();
    }

    public void marcarPronto(int pedidoId) {
        Pedido pedido = buscarPedido(pedidoId);
        if (pedido.getStatus() != StatusPedido.EM_PREPARO) {
            throw new OperacaoInvalidaException("Pedido precisa estar EM_PREPARO para ficar PRONTO.");
        }
        pedido.avancarStatus();
    }

    public void iniciarEntrega(int pedidoId) {
        Pedido pedido = buscarPedido(pedidoId);
        if (pedido.getStatus() != StatusPedido.PRONTO) {
            throw new OperacaoInvalidaException("Pedido precisa estar PRONTO para iniciar a entrega.");
        }
        pedido.avancarStatus();
    }

    public void concluirEntrega(int pedidoId) {
        Pedido pedido = buscarPedido(pedidoId);
        if (pedido.getFormaPagamento() == FormaPagamento.DINHEIRO && !pedido.isPago()) {
            pedido.registrarPagamento();
        }
        if (!pedido.isRecebido()) {
            pedido.registrarRecebimento();
        }
        pedido.concluirEntrega();
    }

    public Pedido buscarPedido(int id) {
        Pedido pedido = pedidos.get(id);
        if (pedido == null) {
            throw new EntidadeNaoEncontradaException("Pedido não encontrado: " + id);
        }
        return pedido;
    }

    public List<Pedido> consultarPedidos(Integer clienteId, Integer restauranteId, StatusPedido statusPedido) {
        return pedidos.values().stream()
                .filter(p -> clienteId == null || p.getCliente().getId() == clienteId)
                .filter(p -> restauranteId == null || p.getRestaurante().getId() == restauranteId)
                .filter(p -> statusPedido == null || p.getStatus() == statusPedido)
                .toList();
    }

    private int gerarId() {
        return proximoId++;
    }
}