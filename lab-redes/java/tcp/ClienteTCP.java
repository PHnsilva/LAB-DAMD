import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ClienteTCP {
    public static void main(String[] args) throws IOException {
        String host = System.getenv().getOrDefault("LAB_HOST", "localhost");
        int porta = Integer.parseInt(System.getenv().getOrDefault("LAB_TCP_PORT", "5078"));

        try (
            Socket socket = new Socket(host, porta);
            PrintWriter saida = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true
            );
            BufferedReader entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
            );
            BufferedReader teclado = new BufferedReader(
                new InputStreamReader(System.in)
            )
        ) {
            System.out.println("[TCP] Conectado ao servidor. Digite 'sair' para encerrar.");

            String linha;

            while (true) {
                System.out.print("> ");
                linha = teclado.readLine();
                if (linha == null) break;
                saida.println(linha);
                String resposta = entrada.readLine();
                if (resposta == null) break;
                System.out.println(resposta);

                if (linha.equalsIgnoreCase("sair")) {
                    break;
                }
            }
        }
    }
}
