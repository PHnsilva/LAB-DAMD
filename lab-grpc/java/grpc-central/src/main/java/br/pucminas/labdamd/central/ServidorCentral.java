package br.pucminas.labdamd.central;

import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import java.net.InetSocketAddress;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ServidorCentral {
    static final int OFFSET = 78;
    private static final int PORTA = Integer.parseInt(System.getenv().getOrDefault("LAB_GRPC_PORT", Integer.toString(50051 + OFFSET)));
    private static final DateTimeFormatter FORMATO_HORARIO =
        DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args)
        throws IOException, InterruptedException {

        Server servidor = NettyServerBuilder
            .forAddress(new InetSocketAddress(System.getenv().getOrDefault("LAB_BIND_HOST", "0.0.0.0"), PORTA))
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

        @Override
        public void acompanharAvisos(
            InscricaoAvisos pedido,
            StreamObserver<Aviso> observador
        ) {
            String nome = pedido.getNomeAluno();

            System.out.println(
                "[Java] AcompanharAvisos assinado por: " + nome
            );

            try {
                for (int numero = 1; numero <= 5; numero++) {
                    String texto =
                        "Aviso #" + numero +
                        ": a aula começa em " + (5 - numero) +
                        " minuto(s)!";

                    Aviso aviso = Aviso
                        .newBuilder()
                        .setNumero(numero)
                        .setTexto(texto)
                        .build();

                    System.out.println(
                        "[Java] Enviando para " + nome + ": " + texto
                    );
                    observador.onNext(aviso);

                    if (numero < 5) {
                        Thread.sleep(2000);
                    }
                }

                observador.onCompleted();
                System.out.println(
                    "[Java] AcompanharAvisos concluído para: " + nome
                );
            } catch (InterruptedException excecao) {
                Thread.currentThread().interrupt();
                System.out.println(
                    "[Java] AcompanharAvisos interrompido para: " + nome
                );
                observador.onError(
                    Status.CANCELLED
                        .withDescription("Envio de avisos interrompido.")
                        .withCause(excecao)
                        .asRuntimeException()
                );
            }
        }
    }
}
