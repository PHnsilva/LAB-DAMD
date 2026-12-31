import os
import asyncio
from contextlib import suppress

from websockets.asyncio.client import connect


async def escutar(websocket):
    async for mensagem in websocket:
        print(f"\n{mensagem}")
        print("> ", end="", flush=True)


async def main():
    host = os.getenv("LAB_HOST", "localhost")
    porta = int(os.getenv("LAB_WEBSOCKET_PORT", "8966"))
    autoridade = f"[{host}]" if ":" in host and not host.startswith("[") else host
    uri = f"ws://{autoridade}:{porta}"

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
