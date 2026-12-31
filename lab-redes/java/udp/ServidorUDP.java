import java.net.*;
import java.nio.charset.StandardCharsets;

public class ServidorUDP {
    public static void main(String[] args) throws Exception {
        int porta = Integer.parseInt(System.getenv().getOrDefault("LAB_UDP_PORT", "5079"));
        byte[] buffer = new byte[1024];

        try (DatagramSocket socket = new DatagramSocket(null)) {
            socket.bind(new InetSocketAddress(System.getenv().getOrDefault("LAB_BIND_HOST", "0.0.0.0"), porta));
            System.out.println(
                "[UDP] Servidor aguardando datagramas na porta " + porta + "..."
            );

            while (true) {
                DatagramPacket pacoteRecebido =
                    new DatagramPacket(buffer, buffer.length);

                socket.receive(pacoteRecebido);

                String mensagem = new String(
                    pacoteRecebido.getData(),
                    0,
                    pacoteRecebido.getLength(),
                    StandardCharsets.UTF_8
                );

                System.out.println(
                    "[UDP] Recebido de " +
                    pacoteRecebido.getAddress() +
                    ": " +
                    mensagem
                );

                String resposta =
                    "Monitor responde: recebi sua mensagem -> \"" +
                    mensagem +
                    "\"";

                byte[] dadosResposta =
                    resposta.getBytes(StandardCharsets.UTF_8);

                DatagramPacket pacoteResposta = new DatagramPacket(
                    dadosResposta,
                    dadosResposta.length,
                    pacoteRecebido.getAddress(),
                    pacoteRecebido.getPort()
                );

                socket.send(pacoteResposta);
            }
        }
    }
}

