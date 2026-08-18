import java.net.*;
import java.nio.charset.StandardCharsets;

public class ClienteMulticast {
    public static void main(String[] args) throws Exception {
        String grupoMulticast = "230.0.0.1";
        int porta = 4524;

        InetAddress grupo = InetAddress.getByName(grupoMulticast);
        InetAddress loopback = InetAddress.getByName("127.0.0.1");

        NetworkInterface interfaceRede =
            NetworkInterface.getByInetAddress(loopback);

        InetSocketAddress enderecoGrupo =
            new InetSocketAddress(grupo, porta);

        try (MulticastSocket socket = new MulticastSocket(null)) {
            socket.setReuseAddress(true);
            socket.bind(new InetSocketAddress(porta));
            socket.joinGroup(enderecoGrupo, interfaceRede);

            System.out.println(
                "[Multicast] Inscrito no grupo " +
                grupoMulticast +
                ":" +
                porta +
                ". Aguardando avisos..."
            );

            byte[] buffer = new byte[1024];

            while (true) {
                DatagramPacket pacote =
                    new DatagramPacket(buffer, buffer.length);

                socket.receive(pacote);

                String mensagem = new String(
                    pacote.getData(),
                    0,
                    pacote.getLength(),
                    StandardCharsets.UTF_8
                );

                System.out.println(
                    "[Multicast] Recebido: " + mensagem
                );
            }
        }
    }
}
