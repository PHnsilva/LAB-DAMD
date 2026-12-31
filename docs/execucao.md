# Execução local

Execute os comandos a partir da raiz do repositório. Use um terminal para o servidor e outro para o cliente. Os valores padrão reproduzem a entrega acadêmica. Para mudar a configuração, use as variáveis de ambiente abaixo em cada terminal.

## Configuração

As variáveis são opcionais e valem para Java e Python. Defina os valores no terminal que executa cada processo. O cliente e o servidor precisam usar a mesma porta.

| Variável | Padrão | Uso |
| --- | --- | --- |
| `LAB_HOST` | `localhost` | Endereço do servidor para clientes TCP, UDP, WebSocket e gRPC. |
| `LAB_BIND_HOST` | `0.0.0.0`, exceto gRPC Python com `::` | Endereço de escuta do servidor ou do receptor multicast. |
| `LAB_TCP_PORT` | 5078 | Porta TCP. |
| `LAB_UDP_PORT` | 5079 | Porta UDP. |
| `LAB_MULTICAST_PORT` | 4524 | Porta multicast. |
| `LAB_MULTICAST_GROUP` | `230.0.0.1` | Grupo IPv4 multicast. |
| `LAB_MULTICAST_INTERFACE` | `127.0.0.1` | Endereço IPv4 da interface multicast. Deve existir na máquina. |
| `LAB_MULTICAST_TTL` | 2 | Limite de saltos dos avisos multicast. |
| `LAB_WEBSOCKET_PORT` | Java 8965, Python 8966 | Porta WebSocket. |
| `LAB_GRPC_PORT` | Java 50129, Python 50139 | Porta gRPC. |

Use portas entre 1 e 65535. TCP e UDP em Python usam IPv4. Para executar apenas na máquina local, configure `LAB_BIND_HOST` como `127.0.0.1`. Os exemplos usam comunicação sem TLS e são destinados ao laboratório.

Exemplo em PowerShell para um servidor Java e um cliente Python gRPC. Execute a primeira parte no terminal do servidor e a segunda no do cliente.

```powershell
$env:LAB_BIND_HOST = "127.0.0.1"
$env:LAB_GRPC_PORT = "50200"
```

```powershell
$env:LAB_HOST = "127.0.0.1"
$env:LAB_GRPC_PORT = "50200"
```

Depois execute os comandos de cada seção. As variáveis permanecem no terminal até serem removidas, por exemplo com `Remove-Item Env:LAB_GRPC_PORT`.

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

## Testes locais

Os testes TCP e UDP em Python usam portas temporárias e a configuração por ambiente. Execute a partir da raiz.

```powershell
python -m unittest discover -s tests -v
```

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

As versões Java e Python usam portas distintas por padrão. Para uma chamada entre linguagens, defina `LAB_GRPC_PORT` com o mesmo valor nos dois terminais.
