import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteUDP {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("LAB_HOST", "localhost");
        int porta = Integer.parseInt(System.getenv().getOrDefault("LAB_UDP_PORT", "5079"));

        try (
            DatagramSocket socket = new DatagramSocket();
            Scanner teclado = new Scanner(System.in)
        ) {
            InetAddress endereco = InetAddress.getByName(host);
            byte[] buffer = new byte[1024];

            System.out.println(
                "[UDP] Pronto para enviar. Digite 'sair' para encerrar."
            );

            while (true) {
                System.out.print("> ");
                String mensagem = teclado.nextLine();

                byte[] dados = mensagem.getBytes(StandardCharsets.UTF_8);

                DatagramPacket pacote = new DatagramPacket(
                    dados,
                    dados.length,
                    endereco,
                    porta
                );

                socket.send(pacote);
                System.out.println(
                    "[UDP] Datagram enviado. Aguardando resposta..."
                );

                if (mensagem.equalsIgnoreCase("sair")) {
                    break;
                }

                DatagramPacket resposta =
                    new DatagramPacket(buffer, buffer.length);

                socket.receive(resposta);

                System.out.println(
                    new String(
                        resposta.getData(),
                        0,
                        resposta.getLength(),
                        StandardCharsets.UTF_8
                    )
                );
            }
        }
    }
}

