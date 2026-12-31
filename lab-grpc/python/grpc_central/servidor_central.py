import os
import time
from concurrent import futures
from datetime import datetime

import grpc

import central_pb2
import central_pb2_grpc

OFFSET = 78
PORTA = int(os.getenv("LAB_GRPC_PORT", str(50061 + OFFSET)))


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

    def AcompanharAvisos(self, request, context):
        nome = request.nome_aluno

        print(
            f"[Python] AcompanharAvisos assinado por: {nome}",
            flush=True,
        )

        try:
            for numero in range(1, 6):
                texto = (
                    f"Aviso #{numero}: a aula começa em "
                    f"{5 - numero} minuto(s)!"
                )

                print(
                    f"[Python] Enviando para {nome}: {texto}",
                    flush=True,
                )

                yield central_pb2.Aviso(
                    numero=numero,
                    texto=texto,
                )

                if numero < 5:
                    time.sleep(2)
        finally:
            situacao = (
                "concluído" if context.is_active() else "cancelado"
            )
            print(
                f"[Python] AcompanharAvisos {situacao} para: {nome}",
                flush=True,
            )


def servir():
    servidor = grpc.server(
        futures.ThreadPoolExecutor(max_workers=10)
    )
    central_pb2_grpc.add_CentralAtendimentoServicer_to_server(
        ServicoCentral(), servidor
    )
    host = os.getenv("LAB_BIND_HOST", "::")
    endereco = f"[{host}]" if ":" in host and not host.startswith("[") else host
    servidor.add_insecure_port(f"{endereco}:{PORTA}")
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
