# Laboratório de gRPC — Central de Atendimento

- **Autor:** Pedro Henrique Silva Vargas
- **Modalidade:** trabalho individual
- **Offset:** `78`

## Objetivos

Este projeto implementa, em Java e Python, o serviço gRPC `CentralAtendimento` definido por um contrato Protocol Buffers comum. O laboratório exercita uma RPC unária para consulta do horário, uma RPC de *server streaming* para avisos e a análise de transparência em sistemas distribuídos.

## Estrutura

```text
lab-grpc/
├── .gitignore
├── proto/
│   └── central.proto
├── java/
│   └── grpc-central/
│       ├── pom.xml
│       └── src/main/
│           └── java/br/pucminas/labdamd/central/
│               ├── ServidorCentral.java
│               └── ClienteCentral.java
├── python/
│   └── grpc_central/
│       ├── servidor_central.py
│       ├── cliente_central.py
│       ├── central_pb2.py
│       └── central_pb2_grpc.py
├── evidencias/
│   ├── unario/
│   │   ├── unario-java.png
│   │   └── unario-python.png
│   └── streaming/
│       ├── streaming-java.png
│       └── streaming-python.png
├── RESPOSTAS.md
└── README.md
```

Saídas locais como `target`, ambientes virtuais, caches Python e classes compiladas são ignoradas e não fazem parte da entrega.

## Requisitos

- JDK 17 ou posterior;
- Apache Maven;
- Python 3 com `pip`;
- portas locais `50129` e `50139` livres.

O projeto Maven usa gRPC `1.62.2`, Protocol Buffers `3.25.3` e compila o código-fonte com Java 17.

## Portas

| Implementação | Cálculo | Porta |
| --- | --- | ---: |
| Java | `50051 + 78` | `50129` |
| Python | `50061 + 78` | `50139` |

Os clientes usam `localhost` e as portas acima por padrão. Para alterar endereço e porta, consulte a configuração por variáveis de ambiente no [guia de execução](../docs/execucao.md).

## Geração do Protocol Buffers

O contrato único é `lab-grpc/proto/central.proto`. O Maven aponta para esse arquivo e gera as classes Java em `target/generated-sources`; esses arquivos não são versionados.

Para gerar novamente os stubs Python, execute a partir da raiz do repositório:

```powershell
Set-Location lab-grpc/python/grpc_central
python -m pip install -r ../requirements.txt
python -m grpc_tools.protoc -I ../../proto --python_out=. --grpc_python_out=. ../../proto/central.proto
```

Somente `central_pb2.py` e `central_pb2_grpc.py` compõem a entrega Python gerada.

## Execução Java

Compile primeiro:

```powershell
Set-Location lab-grpc/java/grpc-central
mvn clean compile
```

Inicie o servidor em um terminal:

```powershell
mvn exec:java "-Dexec.mainClass=br.pucminas.labdamd.central.ServidorCentral"
```

Em outro terminal, no mesmo diretório, inicie o cliente:

```powershell
mvn exec:java "-Dexec.mainClass=br.pucminas.labdamd.central.ClienteCentral"
```

Em algumas instalações Windows, o executável `protoc` não interpreta corretamente caracteres acentuados no caminho. Se isso ocorrer, execute o mesmo repositório por uma unidade temporária com caminho curto, por exemplo `subst L: "<caminho absoluto do repositório>"`, e use `L:\lab-grpc\java\grpc-central` durante a compilação.

## Execução Python

Instale as dependências e entre no diretório da implementação:

```powershell
Set-Location lab-grpc/python/grpc_central
python -m pip install -r ../requirements.txt
```

Inicie o servidor:

```powershell
python servidor_central.py
```

Em outro terminal, no mesmo diretório, inicie o cliente:

```powershell
python cliente_central.py
```

## Comportamento das RPCs

- `ConsultarHorario` recebe `PerguntaHorario`, formata a hora local como `HH:mm:ss` e responde: `Olá, <nome>! Agora são <horário>.`.
- `AcompanharAvisos` recebe `InscricaoAvisos` e envia cinco mensagens, em intervalos de aproximadamente dois segundos, no formato `Aviso #<n>: a aula começa em <5 - n> minuto(s)!`.

O cliente executa primeiro a consulta unária e depois percorre o fluxo completo de avisos.

## Evidências

- RPC unária Java: `evidencias/unario/unario-java.png`;
- RPC unária Python: `evidencias/unario/unario-python.png`;
- *server streaming* Java: `evidencias/streaming/streaming-java.png`;
- *server streaming* Python: `evidencias/streaming/streaming-python.png`.

Cada imagem mostra servidor e cliente em terminais visíveis, comandos de execução, data real e a comunicação correspondente.

## Declaração de uso de inteligência artificial

O Codex auxiliou na implementação, revisão, execução de testes, organização das evidências e documentação deste laboratório. O autor é responsável por revisar, compreender e saber explicar integralmente o contrato, o código, os testes e as respostas entregues.
