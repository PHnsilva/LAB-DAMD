import os
import socket

HOST = os.getenv("LAB_HOST", "localhost")
PORTA = int(os.getenv("LAB_UDP_PORT", "5079"))

with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as cliente:
    print("[UDP] Pronto para enviar. Digite 'sair' para encerrar.")

    while True:
        mensagem = input("> ")

        cliente.sendto(
            mensagem.encode("utf-8"),
            (HOST, PORTA)
        )

        print("[UDP] Datagrama enviado. Aguardando resposta...")

        if mensagem.lower() == "sair":
            break

        dados, _ = cliente.recvfrom(1024)
        print(dados.decode("utf-8"))
