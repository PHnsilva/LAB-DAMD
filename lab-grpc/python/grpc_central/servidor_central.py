from concurrent import futures
from datetime import datetime

import grpc

import central_pb2
import central_pb2_grpc

OFFSET = 78
PORTA = 50061 + OFFSET


class ServicoCentral(central_pb2_grpc.CentralAtendimentoServicer):
    def ConsultarHorario(self, request, context):
        nome = request.nome_aluno
        horario = datetime.now().strftime("%H:%M:%S")

        print(
            f"[Python] ConsultarHorario chamado por: {nome}",
            flush=True,
        )

        return central_pb2.RespostaHorario(
            horario_atual=horario,
            mensagem=f"Olá, {nome}! Agora são {horario}.",
        )


def servir():
    servidor = grpc.server(
        futures.ThreadPoolExecutor(max_workers=10)
    )
    central_pb2_grpc.add_CentralAtendimentoServicer_to_server(
        ServicoCentral(), servidor
    )
    servidor.add_insecure_port(f"[::]:{PORTA}")
    servidor.start()

    print(
        f"[Python] ServidorCentral iniciado na porta {PORTA}.",
        flush=True,
    )

    try:
        servidor.wait_for_termination()
    except KeyboardInterrupt:
        print("\n[Python] Encerrando ServidorCentral.")
        servidor.stop(0)


if __name__ == "__main__":
    servir()
