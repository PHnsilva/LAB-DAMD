package br.pucminas.labdamd.central;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ClienteCentral {
    static final int OFFSET = 78;
    private static final int PORTA = 50051 + OFFSET;

    public static void main(String[] args) throws InterruptedException {
        ManagedChannel canal = ManagedChannelBuilder
            .forAddress("localhost", PORTA)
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
        } finally {
            canal.shutdown();
            canal.awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
