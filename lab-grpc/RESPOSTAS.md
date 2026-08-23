# Respostas — Laboratório de gRPC

## Seção 4.1 — Transparência no laboratório anterior

### TCP

1. Os clientes Java e Python trazem `localhost` e a porta `5078` diretamente no código. Como o cliente precisa conhecer onde o servidor está, não há transparência de localização.
2. O cliente lê uma linha, transforma a entrada em texto UTF-8 e a envia pelo socket; o servidor lê esse texto, compara comandos como `hora` e `sair` e monta outra linha como resposta. A biblioteca abstrai parte do transporte, mas a aplicação ainda cuida do formato e da delimitação das mensagens. Por isso, a transparência de acesso é apenas parcial.
3. Se o servidor for levado para outro computador, `localhost` passa a apontar para a própria máquina do cliente. A solução não continua funcionando sem alterar o endereço no código-fonte e executar novamente o programa.

### UDP

1. Os clientes Java e Python fixam `localhost` e a porta `5079`. O destino da comunicação fica exposto à aplicação, portanto não existe transparência de localização.
2. O cliente converte manualmente o texto em bytes UTF-8 e cria um datagrama. O servidor decodifica os bytes, monta uma resposta textual e cria outro datagrama para o endereço e a porta de origem. Como serialização, tamanho do buffer e envio/recebimento aparecem no código, a transparência de acesso é parcial e bastante limitada.
3. Ao mover o servidor, o cliente continua enviando para a interface local. Sem mudar `HOST` para o novo endereço e redistribuir o programa, a comunicação não sobrevive à mudança.

### Multicast

1. O cliente não registra o endereço de uma instância de servidor; ele conhece o grupo `230.0.0.1`, a porta `4524` e a interface `127.0.0.1`. Isso oculta qual emissor enviou o aviso, mas ainda expõe a localização lógica do grupo e a interface de rede, de modo que a transparência de localização é apenas parcial.
2. Não há requisição textual do cliente para o servidor. O servidor monta cada aviso em texto e o converte em bytes; o cliente recebe o datagrama e faz a decodificação UTF-8. A API cuida da entrega ao grupo, mas a aplicação ainda manipula sockets, pacotes e serialização, portanto a transparência de acesso é parcial.
3. Em tese, outro emissor poderia publicar no mesmo grupo sem mudança no cliente. Nesta implementação, porém, ambos os lados estão presos à interface de loopback. Um servidor em outro computador não alcança o cliente sem trocar a configuração da interface e garantir que a rede encaminhe o tráfego multicast.

### WebSocket

1. Os clientes usam URIs fixas: `ws://localhost:8965` em Java e `ws://localhost:8966` em Python. O endereço e a porta do servidor aparecem diretamente no cliente, logo não há transparência de localização.
2. O cliente ainda envia a mensagem digitada como texto, mas as bibliotecas WebSocket entregam uma `String` ao servidor e escondem o handshake, os quadros e a delimitação no fluxo TCP. O servidor acrescenta o prefixo do mural e usa `broadcast`. Assim, a transparência de acesso é parcial e maior que nas soluções com sockets brutos.
3. Se o servidor mudar de computador, a URI com `localhost` deixa de encontrá-lo. Sem um nome estável resolvido externamente, seria necessário alterar a URI no código do cliente e redistribuí-lo.

## Parte A — Transparência em sistemas distribuídos

### 1. Quais detalhes da distribuição ficaram visíveis no laboratório anterior?

Ficaram visíveis o endereço ou grupo de destino, a porta, o protocolo escolhido, a abertura e o encerramento da comunicação, a conversão entre texto e bytes e o comportamento diante de falhas. O cliente também precisava usar APIs diferentes para conexão TCP, datagramas UDP, inscrição multicast e eventos WebSocket. Portanto, uma operação remota era claramente diferente de uma chamada feita dentro do processo.

### 2. Que tipos de transparência estavam presentes ou ausentes?

A transparência de acesso era parcial: as bibliotecas escondiam detalhes de baixo nível, mas a aplicação continuava manipulando conexões, mensagens e APIs específicas. A transparência de localização estava ausente nos clientes TCP, UDP e WebSocket e era apenas parcial no Multicast. A transparência de concorrência aparecia parcialmente no mural WebSocket, embora o servidor mantivesse explicitamente o conjunto de clientes. Não havia transparência de falhas, replicação ou persistência: indisponibilidade e perda de mensagens chegavam à aplicação, cada serviço tinha uma única instância e os avisos não eram armazenados.

### 3. Após a implementação, o gRPC torna uma chamada remota igual a uma chamada local?

Não. Em comparação com o cliente TCP do laboratório anterior, os clientes gRPC ganharam bastante transparência de acesso: chamam métodos tipados em um stub, trocam objetos definidos no contrato e não manipulam `Socket`, fluxos de bytes ou delimitação textual. O mesmo `.proto` ainda mantém Java e Python compatíveis.

Mesmo assim, a operação não se tornou local. Os clientes ainda criam um canal para `localhost` e uma porta específica, aguardam a rede e recebem `UNAVAILABLE` quando o servidor está desligado. No streaming, o resultado chega ao longo de aproximadamente oito segundos e pode ser cancelado depois de apenas parte dos avisos. O gRPC esconde mecanismos do transporte, mas latência, localização configurada, falhas e cancelamento continuam sendo propriedades visíveis do sistema distribuído.

## Parte B — Contrato Protocol Buffers e stubs

### 1. Qual é o papel do arquivo `central.proto`?

O arquivo define um contrato independente de linguagem. Nele ficam registrados o serviço `CentralAtendimento`, as assinaturas das duas RPCs, o fato de `AcompanharAvisos` devolver um fluxo e os campos tipados de todas as mensagens. Java e Python podem, assim, concordar sobre a interface e a representação binária sem compartilhar o código da aplicação.

### 2. O que foi gerado para cada linguagem?

No Java, a geração feita dentro de `target/generated-sources` criou as mensagens `PerguntaHorario`, `RespostaHorario`, `InscricaoAvisos` e `Aviso`, além de `CentralAtendimentoGrpc`. Nesta última aparecem `CentralAtendimentoImplBase`, que o servidor deve estender, e `CentralAtendimentoBlockingStub`, cujos métodos `consultarHorario` e `acompanharAvisos` são usados pelo cliente.

No Python, `central_pb2.py` contém os descritores e as classes das quatro mensagens. `central_pb2_grpc.py` fornece `CentralAtendimentoStub`, `CentralAtendimentoServicer` e `add_CentralAtendimentoServicer_to_server`; no stub, `ConsultarHorario` é configurado como `unary_unary` e `AcompanharAvisos` como `unary_stream`. Nenhum arquivo de tipagem adicional foi gerado ou incluído.

### 3. Por que os campos possuem números e por que eles não devem ser reutilizados?

Os números identificam os campos na codificação binária do Protocol Buffers. Eles permitem que o receptor reconheça cada valor sem transmitir o nome textual do campo. Depois que o contrato é publicado, reaproveitar um número para outro significado pode fazer uma versão antiga interpretar dados incorretamente. Uma evolução compatível preserva os números existentes, usa novos números para novos campos e reserva os que forem removidos.

## Parte C — RPC unária

### 1. O que caracteriza `ConsultarHorario` como uma RPC unária?

Cada chamada envia uma única `PerguntaHorario` e termina com uma única `RespostaHorario`. No servidor Java, isso aparece em uma chamada a `onNext` seguida de `onCompleted`; no Python, o método devolve diretamente um objeto de resposta. O horário e a mensagem pertencem à mesma resposta, sem fluxo de resultados parciais.

### 2. Que detalhes da comunicação os stubs escondem do cliente?

O cliente Java constrói `PerguntaHorario` e chama `consultarHorario` no `CentralAtendimentoBlockingStub`; o cliente Python cria a mesma mensagem e chama `ConsultarHorario` em `CentralAtendimentoStub`. Nos dois casos, o código não abre sockets manualmente, não delimita texto e não converte campos em bytes. Canal, serialização Protocol Buffers, HTTP/2 e reconstrução da resposta ficam sob responsabilidade do gRPC, aumentando a transparência de acesso.

### 3. O que aconteceu ao executar o cliente com o servidor desligado?

Com a porta Python `50139` confirmada sem processo em escuta, executei o cliente e informei `Pedro Henrique`. A chamada não devolveu uma resposta: terminou com `grpc._channel._InactiveRpcError`, status `StatusCode.UNAVAILABLE`. O detalhe informou recusa de conexão em `127.0.0.1:50139` e erro Windows `10061`. Portanto, o stub abstrai o transporte, mas não transforma indisponibilidade remota em sucesso nem oferece transparência total de falhas.

## Parte D — Server streaming

### 1. Qual é a diferença observada entre a RPC unária e o *server streaming*?

`ConsultarHorario` recebe uma requisição e produz uma resposta única antes de terminar. `AcompanharAvisos` também recebe uma única inscrição, mas mantém a chamada aberta e envia cinco objetos `Aviso`, numerados de 1 a 5, em intervalos de aproximadamente dois segundos. Java percorre um `Iterator<Aviso>` e Python percorre o gerador remoto; em ambos, cada item pode ser processado assim que chega.

### 2. Por que usar *server streaming* para os avisos em vez de repetir chamadas unárias?

Uma única inscrição permite ao servidor entregar cada atualização no momento em que ela é produzida. Repetir chamadas unárias exigiria que o cliente consultasse o serviço periodicamente, criasse requisições extras e decidisse a frequência de consulta. O fluxo representa melhor uma sequência temporal de notificações e evita esse *polling*.

### 3. O que acontece se o fluxo for interrompido antes do final?

No teste, encerrei cada cliente logo depois de ele receber o aviso 3. No Java, o cancelamento do canal não interrompeu a thread que executava o laço: o servidor ainda registrou os avisos 4 e 5 e chamou `onCompleted`, embora o cliente já não pudesse recebê-los. No Python, o servidor chegou a construir e registrar o aviso 4; ao tentar continuar a entrega, o gRPC fechou o gerador, o `finally` encontrou o contexto inativo e registrou o fluxo como cancelado, sem produzir o aviso 5.

Assim, os itens 1–3 recebidos antes do encerramento existiram de fato, mas o cliente não pode considerar a sequência completa. Uma aplicação real deveria observar cancelamento no servidor, interromper trabalho desnecessário e definir uma estratégia de retomada ou confirmação no cliente.
