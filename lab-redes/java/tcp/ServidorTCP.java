import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ServidorTCP {
    public static void main(String[] args) throws IOException {
        int porta = Integer.parseInt(System.getenv().getOrDefault("LAB_TCP_PORT", "5078"));

        try (ServerSocket servidor = new ServerSocket()) {
            servidor.bind(new InetSocketAddress(System.getenv().getOrDefault("LAB_BIND_HOST", "0.0.0.0"), porta));
            System.out.println("[TCP] Servidor aguardando conexões na porta " + porta + "...");

            try (
                Socket cliente = servidor.accept();
                BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(cliente.getInputStream(), StandardCharsets.UTF_8)
                );
                PrintWriter saida = new PrintWriter(
                    new OutputStreamWriter(cliente.getOutputStream(), StandardCharsets.UTF_8), true
                )
            ) {
                System.out.println("[TCP] Cliente conectado: " + cliente.getRemoteSocketAddress());

                String mensagem;

                while ((mensagem = entrada.readLine()) != null) {
                    System.out.println("[TCP] Recebido: " + mensagem);

                    if (mensagem.equalsIgnoreCase("sair")) {
                        saida.println("Encerrando conexão. Até mais!");
                        break;
                    }

                    if (mensagem.equalsIgnoreCase("hora")) {
                        String horario = LocalTime.now().format(
                            DateTimeFormatter.ofPattern("HH:mm:ss")
                        );
                        saida.println("Horário atual do servidor: " + horario);
                        continue;
                    }

                    saida.println(
                        "Monitor responde: recebi sua mensagem -> \"" + mensagem + "\""
                    );
                }
            }
        }

        System.out.println("[TCP] Servidor encerrado.");
    }
}
