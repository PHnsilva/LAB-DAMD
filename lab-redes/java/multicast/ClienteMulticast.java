import java.net.*;
import java.nio.charset.StandardCharsets;

public class ClienteMulticast {
    public static void main(String[] args) throws Exception {
        String grupoMulticast = System.getenv().getOrDefault("LAB_MULTICAST_GROUP", "230.0.0.1");
        int porta = Integer.parseInt(System.getenv().getOrDefault("LAB_MULTICAST_PORT", "4524"));

        InetAddress grupo = InetAddress.getByName(grupoMulticast);
        InetAddress loopback = InetAddress.getByName(System.getenv().getOrDefault("LAB_MULTICAST_INTERFACE", "127.0.0.1"));

        NetworkInterface interfaceRede =
            NetworkInterface.getByInetAddress(loopback);
        if (interfaceRede == null) {
            throw new IllegalArgumentException("Interface multicast não encontrada: " + loopback);
        }

        InetSocketAddress enderecoGrupo =
            new InetSocketAddress(grupo, porta);

        try (MulticastSocket socket = new MulticastSocket(null)) {
            socket.setReuseAddress(true);
            socket.bind(new InetSocketAddress(System.getenv().getOrDefault("LAB_BIND_HOST", "0.0.0.0"), porta));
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
