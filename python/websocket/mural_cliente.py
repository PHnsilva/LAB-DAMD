import asyncio
from contextlib import suppress

from websockets.asyncio.client import connect


async def escutar(websocket):
    async for mensagem in websocket:
        print(f"\n{mensagem}")
        print("> ", end="", flush=True)


async def main():
    uri = "ws://localhost:8966"

    async with connect(uri) as websocket:
        print(
            "[WebSocket] Conectado ao mural. "
            "Digite 'sair' para encerrar."
        )

        tarefa_escuta = asyncio.create_task(
            escutar(websocket)
        )

        try:
            while True:
                mensagem = await asyncio.to_thread(
                    input,
                    "> "
                )

                if mensagem.lower() == "sair":
                    break

                await websocket.send(mensagem)
        finally:
            tarefa_escuta.cancel()

            with suppress(asyncio.CancelledError):
                await tarefa_escuta


asyncio.run(main())
