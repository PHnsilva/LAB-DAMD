import java.net.*;
import java.nio.charset.StandardCharsets;

public class ServidorMulticast {
    public static void main(String[] args) throws Exception {
        String grupoMulticast = "230.0.0.1";
        int porta = 4524;

        InetAddress grupo = InetAddress.getByName(grupoMulticast);
        InetAddress loopback = InetAddress.getByName("127.0.0.1");

        NetworkInterface interfaceRede =
            NetworkInterface.getByInetAddress(loopback);

        try (MulticastSocket socket = new MulticastSocket()) {
            socket.setNetworkInterface(interfaceRede);
            socket.setTimeToLive(2);

            System.out.println(
                "[Multicast] Enviando avisos para " +
                grupoMulticast +
                ":" +
                porta
            );

            for (int contador = 1; contador <= 5; contador++) {
                String mensagem =
                    "Aviso #" +
                    contador +
                    ": a aula comeca em " +
                    (5 - contador) +
                    " minuto(s)!";

                byte[] dados =
                    mensagem.getBytes(StandardCharsets.UTF_8);

                DatagramPacket pacote = new DatagramPacket(
                    dados,
                    dados.length,
                    grupo,
                    porta
                );

                socket.send(pacote);

                System.out.println(
                    "[Multicast] Enviado: " + mensagem
                );

                Thread.sleep(2000);
            }
        }

        System.out.println("[Multicast] Servidor encerrado.");
    }
}
