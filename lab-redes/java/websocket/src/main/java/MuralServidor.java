import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;

public class MuralServidor extends WebSocketServer {
    public MuralServidor(int porta) {
        super(new InetSocketAddress(System.getenv().getOrDefault("LAB_BIND_HOST", "0.0.0.0"), porta));
    }

    @Override
    public void onOpen(
        WebSocket conexao,
        ClientHandshake handshake
    ) {
        System.out.println(
            "[WebSocket] Novo aluno conectado: " +
            conexao.getRemoteSocketAddress()
        );

        conexao.send(
            "Bem-vindo ao mural de avisos da turma!"
        );
    }

    @Override
    public void onMessage(
        WebSocket conexao,
        String mensagem
    ) {
        System.out.println(
            "[WebSocket] Recebido: " + mensagem
        );

        String avisoFormatado =
            "Aviso da turma: " + mensagem;

        broadcast(avisoFormatado);
    }

    @Override
    public void onClose(
        WebSocket conexao,
        int codigo,
        String motivo,
        boolean remoto
    ) {
        System.out.println(
            "[WebSocket] Aluno desconectado: " +
            conexao.getRemoteSocketAddress()
        );
    }

    @Override
    public void onError(
        WebSocket conexao,
        Exception excecao
    ) {
        System.out.println(
            "[WebSocket] Erro: " + excecao.getMessage()
        );
    }

    @Override
    public void onStart() {
        System.out.println(
            "[WebSocket] Servidor iniciado na porta " + getPort() + "."
        );
    }

    public static void main(String[] args) {
        MuralServidor servidor = new MuralServidor(Integer.parseInt(System.getenv().getOrDefault("LAB_WEBSOCKET_PORT", "8965")));
        servidor.start();
    }
}
