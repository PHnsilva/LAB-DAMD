# Execução local

Execute os comandos a partir da raiz do repositório. Use um terminal para o servidor e outro para o cliente. As portas reproduzem a configuração da entrega acadêmica; se estiverem ocupadas, ajuste os valores correspondentes no cliente e no servidor.

## Redes em Python

| Protocolo | Porta | Servidor | Cliente |
| --- | ---: | --- | --- |
| TCP | 5078 | `python lab-redes/python/tcp/servidor_tcp.py` | `python lab-redes/python/tcp/cliente_tcp.py` |
| UDP | 5079 | `python lab-redes/python/udp/servidor_udp.py` | `python lab-redes/python/udp/cliente_udp.py` |
| Multicast | 4524 | `python lab-redes/python/multicast/servidor_multicast.py` | `python lab-redes/python/multicast/cliente_multicast.py` |
| WebSocket | 8966 | `python lab-redes/python/websocket/mural_servidor.py` | `python lab-redes/python/websocket/mural_cliente.py` |

Para WebSocket, instale a dependência com `python -m pip install -r lab-redes/python/websocket/requirements.txt`. No multicast, inicie o cliente antes do servidor para receber os avisos; os exemplos usam a interface de loopback.

## Redes em Java

Compile um par por vez, por exemplo TCP:

```powershell
New-Item -ItemType Directory -Force lab-redes/out | Out-Null
javac -encoding UTF-8 -d lab-redes/out lab-redes/java/tcp/ServidorTCP.java lab-redes/java/tcp/ClienteTCP.java
java -cp lab-redes/out ServidorTCP
```

No segundo terminal, execute `java -cp lab-redes/out ClienteTCP`. Para UDP e Multicast, use respectivamente os arquivos e classes `ServidorUDP` / `ClienteUDP` em `lab-redes/java/udp` e `ServidorMulticast` / `ClienteMulticast` em `lab-redes/java/multicast`.

O WebSocket Java usa Maven e a porta 8965:

```powershell
Set-Location lab-redes/java/websocket
mvn compile
mvn exec:java "-Dexec.mainClass=MuralServidor"
```

No segundo terminal, entre no mesmo diretório e execute `mvn exec:java "-Dexec.mainClass=MuralCliente"`.

## gRPC

O contrato editável é [central.proto](../lab-grpc/proto/central.proto). O Maven gera as classes Java a partir dele. Os stubs Python estão versionados e podem ser regenerados com os comandos abaixo.

### Java — porta 50129

```powershell
Set-Location lab-grpc/java/grpc-central
mvn compile
mvn exec:java "-Dexec.mainClass=br.pucminas.labdamd.central.ServidorCentral"
```

No segundo terminal, entre no mesmo diretório e execute `mvn exec:java "-Dexec.mainClass=br.pucminas.labdamd.central.ClienteCentral"`.

### Python — porta 50139

```powershell
python -m pip install -r lab-grpc/python/requirements.txt
python lab-grpc/python/grpc_central/servidor_central.py
```

No segundo terminal, execute `python lab-grpc/python/grpc_central/cliente_central.py`. Para regenerar os stubs, a partir da raiz:

```powershell
python -m grpc_tools.protoc -I lab-grpc/proto --python_out=lab-grpc/python/grpc_central --grpc_python_out=lab-grpc/python/grpc_central lab-grpc/proto/central.proto
```

As versões Java e Python usam portas distintas na entrega. Para uma chamada entre linguagens, ajuste a porta do cliente para a do servidor escolhido.
