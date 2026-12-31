package br.pucminas.labdamd.central;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.Iterator;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ClienteCentral {
    static final int OFFSET = 78;
    private static final int PORTA = Integer.parseInt(System.getenv().getOrDefault("LAB_GRPC_PORT", Integer.toString(50051 + OFFSET)));

    public static void main(String[] args) throws InterruptedException {
        ManagedChannel canal = ManagedChannelBuilder
            .forAddress(System.getenv().getOrDefault("LAB_HOST", "localhost"), PORTA)
            .usePlaintext()
            .build();

        try (Scanner teclado = new Scanner(System.in)) {
            CentralAtendimentoGrpc.CentralAtendimentoBlockingStub stub =
                CentralAtendimentoGrpc.newBlockingStub(canal);

            System.out.print("Digite seu nome: ");
            String nome = teclado.nextLine();

            PerguntaHorario pedido = PerguntaHorario
                .newBuilder()
                .setNomeAluno(nome)
                .build();

            RespostaHorario resposta = stub.consultarHorario(pedido);
            System.out.println(resposta.getMensagem());

            InscricaoAvisos inscricao = InscricaoAvisos
                .newBuilder()
                .setNomeAluno(nome)
                .build();

            System.out.println("[Java] Assinando AcompanharAvisos...");
            Iterator<Aviso> avisos = stub.acompanharAvisos(inscricao);

            while (avisos.hasNext()) {
                Aviso aviso = avisos.next();
                System.out.println(aviso.getTexto());
            }
        } finally {
            canal.shutdown();
            canal.awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
