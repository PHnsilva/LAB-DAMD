import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

public class MuralCliente {
    public static void main(String[] args) {
        HttpClient clienteHttp = HttpClient.newHttpClient();

        WebSocket.Listener listener =
            new WebSocket.Listener() {
                @Override
                public void onOpen(WebSocket webSocket) {
                    System.out.println(
                        "[WebSocket] Conexao estabelecida."
                    );

                    webSocket.request(1);
                }

                @Override
                public CompletionStage<?> onText(
                    WebSocket webSocket,
                    CharSequence dados,
                    boolean ultimaParte
                ) {
                    System.out.println(
                        "\n" + dados
                    );

                    System.out.print("> ");
                    webSocket.request(1);

                    return CompletableFuture.completedFuture(null);
                }

                @Override
                public CompletionStage<?> onClose(
                    WebSocket webSocket,
                    int codigo,
                    String motivo
                ) {
                    System.out.println(
                        "\n[WebSocket] Conexao encerrada."
                    );

                    return CompletableFuture.completedFuture(null);
                }
            };

        String host = System.getenv().getOrDefault("LAB_HOST", "localhost");
        int porta = Integer.parseInt(System.getenv().getOrDefault("LAB_WEBSOCKET_PORT", "8965"));
        String autoridade = host.contains(":") && !host.startsWith("[") ? "[" + host + "]" : host;

        WebSocket socket = clienteHttp
            .newWebSocketBuilder()
            .buildAsync(
                URI.create("ws://" + autoridade + ":" + porta),
                listener
            )
            .join();

        try (Scanner teclado = new Scanner(System.in)) {
            System.out.println(
                "[WebSocket] Conectado ao mural. " +
                "Digite 'sair' para encerrar."
            );

            while (true) {
                System.out.print("> ");
                String mensagem = teclado.nextLine();

                if (mensagem.equalsIgnoreCase("sair")) {
                    socket.sendClose(
                        WebSocket.NORMAL_CLOSURE,
                        "Ate mais!"
                    ).join();

                    break;
                }

                socket.sendText(mensagem, true).join();
            }
        }
    }
}
