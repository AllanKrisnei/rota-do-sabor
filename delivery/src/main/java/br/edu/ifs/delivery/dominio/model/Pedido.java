package main.java.br.edu.ifs.delivery.dominio.model;

import main.java.br.edu.ifs.delivery.dominio.enums.FormaPagamento;
import main.java.br.edu.ifs.delivery.dominio.enums.StatusPedido;
import main.java.br.edu.ifs.delivery.excecoes.EntidadeNaoEncontradaException;
import main.java.br.edu.ifs.delivery.excecoes.EstadoInvalidoException;
import main.java.br.edu.ifs.delivery.excecoes.OperacaoInvalidaException;
import main.java.br.edu.ifs.delivery.excecoes.RecursoIndisponivelException;
import main.java.br.edu.ifs.delivery.excecoes.ValidacaoException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.ArrayList;

public class Pedido {
    private int id;
    private Cliente cliente;
    private Restaurante restaurante;
    private List<ItemPedido> itens = new ArrayList<>();
    private Endereco enderecoEntrega;
    private FormaPagamento formaPagamento;
    private Cupom cupom;
    private StatusPedido status;
    private double taxaEntrega;
    private double desconto;
    private double total;
    private Entregador entregador;
    private boolean pago;
    private boolean recebido;

    public Pedido(int id, Cliente cliente, Restaurante restaurante) {
        if(id <= 0) throw new ValidacaoException("ID do pedido deve ser maior que zero.");
        if(cliente == null) throw new ValidacaoException("Cliente não pode ser nulo.");
        if(restaurante == null) throw new ValidacaoException("Restaurante não pode ser nulo.");

        Double taxaRestaurante = restaurante.getTaxaEntrega();
        if (taxaRestaurante != null && (Double.isNaN(taxaRestaurante) || taxaRestaurante < 0)) {
            throw new ValidacaoException("Taxa de entrega do restaurante inválida.");
        }

        this.id = id;
        this.cliente = cliente;
        this.restaurante = restaurante;
        this.status = StatusPedido.CRIADO;
        this.taxaEntrega = taxaRestaurante == null ? 0.0 : taxaRestaurante;
        this.desconto = 0.0;
        this.total = 0.0;
        this.pago = false;
        this.recebido = false;
    }

    public void adicionarItem(Produto produto, int quantidade) {
        garantirEstado(StatusPedido.CRIADO);

        if(produto == null) throw new ValidacaoException("Produto não pode ser nulo.");
        if(quantidade <= 0) throw new ValidacaoException("Quantidade deve ser maior que zero.");

        Produto produtoCardapio = restaurante.buscarProduto(produto.getId());

        if(!produtoCardapio.isDisponivel()) throw new RecursoIndisponivelException("Produto indisponível no momento.");
        if(Double.isNaN(produtoCardapio.getPreco()) || produtoCardapio.getPreco() < 0) throw new ValidacaoException("Preço do produto inválido.");

        for(ItemPedido item : itens) {
            if(item.getProdutoId() == produtoCardapio.getId()) {
                item.setQuantidade(item.getQuantidade() + quantidade);
                revalidarCupom();
                calcularTotal();
                return;
            }
        }

        ItemPedido novoItem = new ItemPedido(
            produtoCardapio.getId(),
            produtoCardapio.getNome(),
            produtoCardapio.getPreco(),
            quantidade
        );
        itens.add(novoItem);

        revalidarCupom();
        calcularTotal();
    }

    public void alterarQuantidade(int produtoId, int quantidade) {
        garantirEstado(StatusPedido.CRIADO);

        if (quantidade <= 0) throw new ValidacaoException("Quantidade deve ser maior que zero.");

        for (ItemPedido item : itens) {
            if (item.getProdutoId() == produtoId) {
                item.setQuantidade(quantidade);
                revalidarCupom();
                calcularTotal();
                return;
            }
        }

        throw new EntidadeNaoEncontradaException("Item não encontrado no pedido.");
    }

    public void removerItem(int produtoId) {
        garantirEstado(StatusPedido.CRIADO);

        boolean removido = itens.removeIf(item -> item.getProdutoId() == produtoId);
        if (!removido) throw new EntidadeNaoEncontradaException("Item não encontrado no pedido.");

        revalidarCupom();
        calcularTotal();
    }

    public void definirEndereco(Endereco endereco) {
        garantirEstado(StatusPedido.CRIADO);

        if (endereco == null) {
            throw new ValidacaoException("Endereço de entrega não pode ser nulo.");
        }

        Endereco enderecoCliente = cliente.buscarEndereco(endereco.getId());
        this.enderecoEntrega = new Endereco(
                enderecoCliente.getId(),
                enderecoCliente.getRua(),
                enderecoCliente.getNumero(),
                enderecoCliente.getBairro(),
                enderecoCliente.getCidade(),
                enderecoCliente.getComplemento()
        );
    }

    public void definirFormaPagamento(FormaPagamento formaPagamento) {
        garantirEstado(StatusPedido.CRIADO);

        if (formaPagamento == null) throw new ValidacaoException("Forma de pagamento não pode ser nula.");

        this.formaPagamento = formaPagamento;
    }

    public void aplicarCupom(Cupom cupom) {
        garantirEstado(StatusPedido.CRIADO);

        if (cupom == null) throw new ValidacaoException("Cupom não pode ser nulo.");
        if (itens.isEmpty()) throw new OperacaoInvalidaException("Adicione itens ao pedido antes de aplicar um cupom.");
        if (this.cupom != null) throw new OperacaoInvalidaException("Já existe um cupom aplicado. Remova-o antes de aplicar outro.");
        if (!Cupom.validarFormato(cupom.getCodigo())) throw new ValidacaoException("Código do cupom em formato inválido.");
        if (cupom.getDesconto() <= 0) throw new ValidacaoException("Desconto do cupom deve ser maior que zero.");
        if (cliente.jaUsouCupom(cupom.getCodigo())) throw new OperacaoInvalidaException("Cliente já utilizou este cupom.");

        double subtotal = calcularSubtotal();
        if (!cupom.podeSerUsado(subtotal)) throw new OperacaoInvalidaException("Cupom não pode ser usado neste pedido (limite atingido ou valor mínimo não alcançado).");

        this.cupom = cupom;
        this.desconto = Math.min(cupom.getDesconto(), subtotal);
        calcularTotal();
    }

    public void removerCupom() {
        garantirEstado(StatusPedido.CRIADO);

        if (this.cupom == null) throw new OperacaoInvalidaException("Não há cupom aplicado neste pedido.");

        this.cupom = null;
        this.desconto = 0.0;
        calcularTotal();
    }

    public double calcularSubtotal() {
        double subtotal = 0.0;
        for (ItemPedido item : itens) {
            subtotal += item.subtotal();
        }
        return subtotal;
    }

    public double calcularTotal() {
        if (itens.isEmpty()) {
            this.total = 0.0;
            return this.total;
        }

        double subtotal = arredondar(calcularSubtotal());
        double taxaArredondada = arredondar(this.taxaEntrega);
        double descontoArredondado = arredondar(Math.min(this.desconto, subtotal));
        this.taxaEntrega = taxaArredondada;
        this.desconto = descontoArredondado;
        this.total = arredondar(Math.max(0.0, subtotal - descontoArredondado) + taxaArredondada);
        return this.total;
    }

    public void confirmar(Entregador entregador) {
        garantirEstado(StatusPedido.CRIADO);

        if (itens.isEmpty()) throw new OperacaoInvalidaException("Não é possível confirmar um pedido sem itens.");
        if (enderecoEntrega == null) throw new OperacaoInvalidaException("Defina o endereço de entrega antes de confirmar o pedido.");
        if (formaPagamento == null) throw new OperacaoInvalidaException("Defina a forma de pagamento antes de confirmar o pedido.");
        if (entregador == null) throw new ValidacaoException("Entregador não pode ser nulo.");

        if (this.cupom != null) {
            double subtotal = calcularSubtotal();
            if (cliente.jaUsouCupom(this.cupom.getCodigo())) {
                throw new OperacaoInvalidaException("Cliente já utilizou este cupom.");
            }
            if (!this.cupom.podeSerUsado(subtotal)) {
                throw new OperacaoInvalidaException("Cupom não é mais válido para este pedido.");
            }
        }

        entregador.ocupar();
        this.entregador = entregador;

        if (this.cupom != null) {
            this.cupom.registrarUso();
            cliente.registrarUsoCupom(this.cupom.getCodigo());
        }

        calcularTotal();
        this.status = StatusPedido.CONFIRMADO;
    }

    public void avancarStatus() {
        if (this.status == StatusPedido.CONFIRMADO) {
            this.status = StatusPedido.EM_PREPARO;
        } else if (this.status == StatusPedido.EM_PREPARO) {
            this.status = StatusPedido.PRONTO;
        } else if (this.status == StatusPedido.PRONTO) {
            this.status = StatusPedido.EM_ENTREGA;
        } else if (this.status == StatusPedido.CRIADO) {
            throw new EstadoInvalidoException("Pedido não foi confirmado.");
        } else if (this.status == StatusPedido.EM_ENTREGA) {
            throw new EstadoInvalidoException("Entrega não foi concluída.");
        } else {
            throw new EstadoInvalidoException("Pedido já foi entregue.");
        }
    }

    public void registrarPagamento() {
        if (this.status == StatusPedido.CRIADO) {
            throw new EstadoInvalidoException("Confirme o pedido antes de registrar o pagamento.");
        }
        if (this.status == StatusPedido.ENTREGUE) {
            throw new EstadoInvalidoException("Pedido já foi entregue.");
        }
        if (this.pago) {
            throw new OperacaoInvalidaException("Pagamento já foi registrado.");
        }

        this.pago = true;
    }

    public void registrarRecebimento() {
        garantirEstado(StatusPedido.EM_ENTREGA);

        if (this.recebido) {
            throw new OperacaoInvalidaException("Recebimento já foi registrado.");
        }

        this.recebido = true;
    }

    public void concluirEntrega() {
        garantirEstado(StatusPedido.EM_ENTREGA);

        if (!this.pago) {
            throw new OperacaoInvalidaException("Não é possível concluir a entrega sem o pagamento registrado.");
        }
        if (!this.recebido) {
            throw new OperacaoInvalidaException("Não é possível concluir a entrega sem a confirmação de recebimento.");
        }

        if (this.entregador != null) {
            this.entregador.liberar();
        }
        this.status = StatusPedido.ENTREGUE;
    }

    private void revalidarCupom() {
        if (this.cupom == null || itens.isEmpty()) {
            this.cupom = null;
            this.desconto = 0.0;
            return;
        }

        double subtotal = calcularSubtotal();
        if (!this.cupom.podeSerUsado(subtotal)) {
            this.cupom = null;
            this.desconto = 0.0;
        } else {
            this.desconto = Math.min(this.cupom.getDesconto(), subtotal);
        }
    }

    private void garantirEstado(StatusPedido esperado) {
        if (this.status != esperado) {
            throw new EstadoInvalidoException("Operação permitida apenas no status " + esperado + ". Status atual: " + this.status);
        }
    }

    private double arredondar(double valor) {
        if(Double.isNaN(valor) || Double.isInfinite(valor)) {
            return 0.0;
        }
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public int getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Restaurante getRestaurante() {
        return restaurante;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public Endereco getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public Cupom getCupom() {
        return cupom;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public double getTaxaEntrega() {
        return taxaEntrega;
    }

    public double getDesconto() {
        return desconto;
    }

    public double getTotal() {
        return total;
    }

    public Entregador getEntregador() {
        return entregador;
    }

    public boolean isPago() {
        return pago;
    }

    public boolean isRecebido() {
        return recebido;
    }
}
