import os
import grpc

import central_pb2
import central_pb2_grpc

OFFSET = 78
PORTA = int(os.getenv("LAB_GRPC_PORT", str(50061 + OFFSET)))


def executar_cliente():
    host = os.getenv("LAB_HOST", "localhost")
    autoridade = f"[{host}]" if ":" in host and not host.startswith("[") else host
    with grpc.insecure_channel(f"{autoridade}:{PORTA}") as canal:
        stub = central_pb2_grpc.CentralAtendimentoStub(canal)

        nome = input("Digite seu nome: ")
        pedido = central_pb2.PerguntaHorario(nome_aluno=nome)
        resposta = stub.ConsultarHorario(pedido)

        print(resposta.mensagem)

        inscricao = central_pb2.InscricaoAvisos(
            nome_aluno=nome
        )
        print("[Python] Assinando AcompanharAvisos...")

        for aviso in stub.AcompanharAvisos(inscricao):
            print(aviso.texto)


if __name__ == "__main__":
    executar_cliente()
