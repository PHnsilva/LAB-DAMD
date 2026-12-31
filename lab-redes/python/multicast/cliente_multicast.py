import os
import socket
import struct

GRUPO_MULTICAST = os.getenv("LAB_MULTICAST_GROUP", "230.0.0.1")
PORTA = int(os.getenv("LAB_MULTICAST_PORT", "4524"))
INTERFACE_LOCAL = os.getenv("LAB_MULTICAST_INTERFACE", "127.0.0.1")

sock = socket.socket(
    socket.AF_INET,
    socket.SOCK_DGRAM,
    socket.IPPROTO_UDP
)

sock.setsockopt(
    socket.SOL_SOCKET,
    socket.SO_REUSEADDR,
    1
)

sock.bind((os.getenv("LAB_BIND_HOST", "0.0.0.0"), PORTA))

solicitacao_membro = struct.pack(
    "=4s4s",
    socket.inet_aton(GRUPO_MULTICAST),
    socket.inet_aton(INTERFACE_LOCAL)
)

sock.setsockopt(
    socket.IPPROTO_IP,
    socket.IP_ADD_MEMBERSHIP,
    solicitacao_membro
)

print(
    f"[Multicast] Inscrito no grupo "
    f"{GRUPO_MULTICAST}:{PORTA}. Aguardando avisos..."
)

while True:
    dados, endereco = sock.recvfrom(1024)

    print(
        f"[Multicast] Recebido de {endereco}: "
        f"{dados.decode('utf-8')}"
    )
