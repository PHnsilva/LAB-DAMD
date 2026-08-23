package br.pucminas.labdamd.central;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ServidorCentral {
    static final int OFFSET = 78;
    private static final int PORTA = 50051 + OFFSET;
    private static final DateTimeFormatter FORMATO_HORARIO =
        DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args)
        throws IOException, InterruptedException {

        Server servidor = ServerBuilder
            .forPort(PORTA)
            .addService(new ServicoCentral())
            .build()
            .start();

        System.out.println(
            "[Java] ServidorCentral iniciado na porta " + PORTA + "."
        );

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("[Java] Encerrando ServidorCentral.");
            servidor.shutdown();
        }));

        servidor.awaitTermination();
    }

    private static class ServicoCentral extends
        CentralAtendimentoGrpc.CentralAtendimentoImplBase {

        @Override
        public void consultarHorario(
            PerguntaHorario pedido,
            StreamObserver<RespostaHorario> observador
        ) {
            String nome = pedido.getNomeAluno();
            String horario = LocalTime.now().format(FORMATO_HORARIO);

            System.out.println(
                "[Java] ConsultarHorario chamado por: " + nome
            );

            RespostaHorario resposta = RespostaHorario
                .newBuilder()
                .setHorarioAtual(horario)
                .setMensagem(
                    "Olá, " + nome + "! Agora são " + horario + "."
                )
                .build();

            observador.onNext(resposta);
            observador.onCompleted();
        }
    }
}
