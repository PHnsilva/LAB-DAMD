# DistributedSystemsLab — Laboratórios de sistemas distribuídos

Anteriormente chamado LAB-DAMD, este repositório reúne exercícios acadêmicos em Java e Python sobre redes e gRPC, com respostas e evidências da disciplina de Desenvolvimento de Aplicações Móveis e Distribuídas.

## Laboratórios

| Laboratório | Conteúdo | Guia e evidências |
| --- | --- | --- |
| Redes | TCP, UDP, Multicast e WebSocket | [README](lab-redes/README.md) · [respostas](lab-redes/RESPOSTAS.md) · [evidências](lab-redes/evidencias/) |
| gRPC | RPC unária e fluxo de avisos com Protocol Buffers | [README](lab-grpc/README.md) · [respostas](lab-grpc/RESPOSTAS.md) · [evidências](lab-grpc/evidencias/) |

As evidências registram a execução da entrega anterior. Para reproduzir os exemplos na máquina atual, siga os guias de cada laboratório e mantenha servidor e cliente em terminais separados.

## Executar

Pré-requisitos: JDK 17, Maven e Python 3. As dependências Python de WebSocket e gRPC estão nos respectivos arquivos `requirements.txt`.

- [Guia de execução](docs/execucao.md): comandos, portas e dependências.
- [Arquitetura dos laboratórios](docs/arquitetura.md): implantação local e fluxo de comunicação.
- [Decisões e manutenção](docs/manutencao.md): organização e limites.

## Estrutura

```text
lab-redes/   exemplos TCP, UDP, Multicast e WebSocket
lab-grpc/    contrato Protobuf, servidores e clientes gRPC
docs/        navegação, diagramas e decisões
```

## Autoria

Trabalho individual de Pedro Henrique Silva Vargas. As declarações de uso de IA e as respostas acadêmicas estão nos guias de cada laboratório.
