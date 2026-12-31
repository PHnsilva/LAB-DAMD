import os
import asyncio

from websockets.asyncio.server import serve

HOST = os.getenv("LAB_BIND_HOST", "0.0.0.0")
PORTA = int(os.getenv("LAB_WEBSOCKET_PORT", "8966"))

clientes_conectados = set()


async def tratar_conexao(websocket):
    clientes_conectados.add(websocket)

    print(
        f"[WebSocket] Novo aluno conectado. "
        f"Total: {len(clientes_conectados)}"
    )

    await websocket.send(
        "Bem-vindo ao mural de avisos da turma!"
    )

    try:
        async for mensagem in websocket:
            print(f"[WebSocket] Recebido: {mensagem}")

            aviso = f"Aviso da turma: {mensagem}"
            clientes_atuais = list(clientes_conectados)

            if clientes_atuais:
                await asyncio.gather(
                    *(
                        cliente.send(aviso)
                        for cliente in clientes_atuais
                    ),
                    return_exceptions=True
                )
    finally:
        clientes_conectados.discard(websocket)

        print(
            f"[WebSocket] Aluno desconectado. "
            f"Total: {len(clientes_conectados)}"
        )


async def main():
    print(
        f"[WebSocket] Servidor iniciado na porta {PORTA}."
    )

    async with serve(
        tratar_conexao,
        HOST,
        PORTA
    ) as servidor:
        await servidor.serve_forever()


asyncio.run(main())
