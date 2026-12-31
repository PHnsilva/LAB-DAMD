# Central de Avisos da Turma — Laboratório de Redes

Laboratório da disciplina de Desenvolvimento de Aplicações Móveis e Distribuídas.

O projeto apresenta implementações de comunicação TCP, UDP, Multicast e WebSocket desenvolvidas em Java e Python.

## Autor

Pedro Henrique Silva Vargas

Trabalho realizado individualmente.

## Estrutura

- `java/tcp`: comunicação TCP em Java
- `java/udp`: comunicação UDP em Java
- `java/multicast`: comunicação Multicast em Java
- `java/websocket`: comunicação WebSocket em Java
- `python/tcp`: comunicação TCP em Python
- `python/udp`: comunicação UDP em Python
- `python/multicast`: comunicação Multicast em Python
- `python/websocket`: comunicação WebSocket em Python
- `evidencias`: prints dos testes
- `RESPOSTAS.md`: respostas das questões

## Portas utilizadas

| Comunicação | Porta |
|---|---:|
| TCP | 5078 |
| UDP | 5079 |
| Multicast | 4524 |
| WebSocket Java | 8965 |
| WebSocket Python | 8966 |

As portas padrão foram calculadas utilizando o offset 78, correspondente aos dois últimos dígitos da matrícula. Para alterar portas, endereços ou a interface multicast, consulte o [guia de execução](../docs/execucao.md).

## Requisitos

- Java JDK 17 ou superior
- Maven 3.8 ou superior
- Python 3.10 ou superior
- Git

## Declaração de uso de IA

O ChatGPT foi utilizado como ferramenta de apoio para revisar a estrutura do projeto, corrigir problemas de formatação, organizar os testes e auxiliar na documentação. Todo o código foi executado, testado, revisado e compreendido pelo autor antes da entrega.
