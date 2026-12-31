import os
import socket
from datetime import datetime

HOST = os.getenv("LAB_BIND_HOST", "0.0.0.0")
PORTA = int(os.getenv("LAB_TCP_PORT", "5078"))

with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as servidor:
    servidor.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    servidor.bind((HOST, PORTA))
    servidor.listen(1)

    print(f"[TCP] Servidor aguardando conexoes na porta {PORTA}...")

    conexao, endereco = servidor.accept()

    with conexao, conexao.makefile("r", encoding="utf-8") as entrada:
        print(f"[TCP] Cliente conectado: {endereco}")

        while True:
            linha = entrada.readline()
            if not linha:
                break
            dados = linha.rstrip("\r\n")

            print(f"[TCP] Recebido: {dados}")

            if dados.lower() == "sair":
                conexao.sendall(
                    "Encerrando conexao. Ate mais!\n".encode("utf-8")
                )
                break

            if dados.lower() == "hora":
                horario = datetime.now().strftime("%H:%M:%S")
                resposta = f"Horario atual do servidor: {horario}\n"
                conexao.sendall(resposta.encode("utf-8"))
                continue

            resposta = (
                f'Monitor responde: recebi sua mensagem -> "{dados}"\n'
            )
            conexao.sendall(resposta.encode("utf-8"))

print("[TCP] Servidor encerrado.")
