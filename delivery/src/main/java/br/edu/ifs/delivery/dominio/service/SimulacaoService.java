package main.java.br.edu.ifs.delivery.dominio.service;

import main.java.br.edu.ifs.delivery.dominio.enums.FormaPagamento;
import main.java.br.edu.ifs.delivery.dominio.model.Cliente;
import main.java.br.edu.ifs.delivery.dominio.model.Endereco;
import main.java.br.edu.ifs.delivery.dominio.model.Pedido;
import main.java.br.edu.ifs.delivery.dominio.model.Produto;
import main.java.br.edu.ifs.delivery.dominio.model.Restaurante;

public class SimulacaoService {
    private final CadastroService cadastroService;
    private final PedidoService pedidoService;

    private Cliente clienteSimulado;
    private Endereco enderecoSimulado;
    private Restaurante restauranteSimulado;
    private Produto produtoPrincipal;
    private Produto produtoSecundario;

    public SimulacaoService(CadastroService cadastroService, PedidoService pedidoService) {
        this.cadastroService = cadastroService;
        this.pedidoService = pedidoService;
    }

    public void executar() {
        popularDados();
        simularFluxoCompleto();
    }

    public void popularDados() {
        clienteSimulado = cadastroService.cadastrarCliente("Ana Souza", "ana@email.com", "79999990001");
        enderecoSimulado = new Endereco(1, "Rua das Flores", 120, "Centro", "Tobias Barreto", "Apto 101");
        clienteSimulado.adicionarEndereco(enderecoSimulado);

        Cliente bruno = cadastroService.cadastrarCliente("Bruno Lima", "bruno@email.com", "79999990002");
        bruno.adicionarEndereco(new Endereco(2, "Av. Principal", 450, "Industrial", "Lagarto", "Casa"));

        restauranteSimulado = cadastroService.cadastrarRestaurante("Sabor da Casa", 8.0);
        produtoPrincipal = new Produto(1, "Parmegiana", 42.0, true);
        produtoSecundario = new Produto(2, "Suco Natural", 9.0, true);
        restauranteSimulado.adicionarProduto(produtoPrincipal);
        restauranteSimulado.adicionarProduto(produtoSecundario);
        restauranteSimulado.adicionarProduto(new Produto(3, "Sobremesa do Dia", 15.0, false));

        cadastroService.cadastrarEntregador("Carlos Motoboy", "79988880001");
        cadastroService.cadastrarEntregador("Diego Entrega", "79988880002");

        cadastroService.cadastrarCupom("ROTA2026", 10.0, 30.0, 5);
    }

    public void simularFluxoCompleto() {
        try {
            Pedido pedido = pedidoService.criarPedido(clienteSimulado.getId(), restauranteSimulado.getId());
            pedidoService.adicionarItem(pedido.getId(), 1, 1);
            pedidoService.adicionarItem(pedido.getId(), 2, 2);
            pedidoService.definirEndereco(pedido.getId(), 1);
            pedidoService.definirPagamento(pedido.getId(), FormaPagamento.PIX);
            pedidoService.aplicarCupom(pedido.getId(), "ROTA2026");

            pedidoService.confirmarPedido(pedido.getId());
            pedidoService.avancarPreparo(pedido.getId());
            pedidoService.marcarPronto(pedido.getId());
            pedidoService.iniciarEntrega(pedido.getId());
            pedidoService.concluirEntrega(pedido.getId());

            System.out.println("=== SIMULAÇÃO CONCLUÍDA ===");
            System.out.println("Pedido #" + pedido.getId()
                    + " | Status: " + pedido.getStatus()
                    + " | Subtotal: R$ " + pedido.calcularSubtotal()
                    + " | Desconto: R$ " + pedido.getDesconto()
                    + " | Taxa: R$ " + pedido.getTaxaEntrega()
                    + " | Total: R$ " + pedido.getTotal()
                    + " | Entregador: " + pedido.getEntregador().getNome());

            aguardar(300L);
        } catch (RuntimeException e) {
            System.out.println("Falha na simulação: " + e.getMessage());
        }
    }

    private void aguardar(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
