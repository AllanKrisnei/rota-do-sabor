package main.java.br.edu.ifs.delivery.aplicacao;

import main.java.br.edu.ifs.delivery.dominio.service.PedidoService;
import main.java.br.edu.ifs.delivery.dominio.service.SimulacaoService;
import main.java.br.edu.ifs.delivery.dominio.service.CadastroService;

public class Main {
    public static void main(String[] args) {
        CadastroService cadastroService = new CadastroService();
        PedidoService pedidoService = new PedidoService(cadastroService);
        SimulacaoService simulacaoService = new SimulacaoService(cadastroService, pedidoService);

        simulacaoService.executar();
    }
}
