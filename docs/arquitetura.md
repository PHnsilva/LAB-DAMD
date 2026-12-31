# Arquitetura dos laboratórios

Os exemplos executam processos de cliente e servidor separadamente. O [diagrama de implantação](diagrams/implantacao.png) resume o ambiente local; a [fonte](diagrams/implantacao.json) registra os componentes representativos.

## Comunicação

| Protocolo | Comportamento | Limite do exercício |
| --- | --- | --- |
| TCP | Cliente envia linhas; servidor responde com texto ou horário. | Um cliente por execução do servidor. |
| UDP | Cliente envia datagramas e recebe uma resposta. | Não há garantia de entrega ou sessão. |
| Multicast | Servidor publica avisos para o grupo; clientes inscritos recebem. | Interface de loopback e TTL configurados no código. |
| WebSocket | Servidor distribui avisos do mural aos clientes conectados. | Java e Python usam portas diferentes. |
| gRPC | Consulta horário por RPC unária e recebe avisos por streaming. | Contrato Protobuf comum; portas distintas por linguagem. |

## Fluxo gRPC

O cliente chama `ConsultarHorario` com o nome e recebe horário e mensagem. Em seguida, chama `AcompanharAvisos`; o servidor envia cinco avisos no fluxo e o cliente os lê até o encerramento. A [atividade](diagrams/fluxo-grpc.png) mostra essa ordem; a [fonte](diagrams/fluxo-grpc.json) permite edição.

O contrato define mensagens e operações. A geração de código fornece os tipos e os clientes gRPC; a aplicação implementa a lógica de horário e avisos. As portas e os endereços são locais e não há autenticação ou TLS nos exemplos.
