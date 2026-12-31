import socket

HOST = "localhost"
PORTA = 5078

with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as cliente:
    cliente.connect((HOST, PORTA))

    print("[TCP] Conectado ao servidor. Digite 'sair' para encerrar.")

    with cliente.makefile("r", encoding="utf-8") as arquivo:
        while True:
            mensagem = input("> ")
            cliente.sendall((mensagem + "\n").encode("utf-8"))

            resposta = arquivo.readline()
            if not resposta:
                break
            print(resposta.rstrip("\r\n"))

            if mensagem.lower() == "sair":
                break
