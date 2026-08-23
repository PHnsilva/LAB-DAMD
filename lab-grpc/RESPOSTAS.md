# Respostas — Laboratório de gRPC

## Parte A — Transparências em Sistemas Distribuídos

### Tarefa 4.1 — Comparação com o laboratório anterior

#### TCP

1. Os clientes Java e Python utilizam `localhost` e a porta `5078` diretamente no código. Como o cliente precisa conhecer o endereço em que o servidor está, a implementação prejudica a transparência de localização.

2. O cliente lê uma entrada, converte o texto para UTF-8 e o envia pelo socket. O servidor recebe a linha, interpreta comandos como `hora` e `sair` e monta outra string como resposta. A biblioteca esconde parte do transporte, mas o formato, a delimitação e a interpretação das mensagens ficam sob responsabilidade da aplicação. Por isso, existe apenas uma transparência de acesso parcial e bastante limitada.

3. Se o servidor mudar de máquina, `localhost` continuará apontando para o próprio computador do cliente. A comunicação deixará de funcionar até que o endereço seja alterado no código e o cliente seja executado novamente. Portanto, a solução não sobrevive à mudança sem alteração do código-fonte.

#### UDP

1. Os clientes Java e Python também mantêm `localhost` e a porta `5079` diretamente no código. O destino da comunicação fica visível para a aplicação, prejudicando a transparência de localização.

2. O cliente converte manualmente o texto em bytes UTF-8 e cria um datagrama. O servidor decodifica os bytes, interpreta a mensagem, monta uma resposta textual e cria outro datagrama. Como serialização, tamanho do buffer, envio e recebimento aparecem no código, a transparência de acesso é apenas parcial.

3. Se o servidor mudar de computador, o cliente continuará enviando os datagramas para a máquina local. Seria necessário trocar o valor de `HOST` pelo novo endereço e redistribuir o programa. Assim, a implementação não continuaria funcionando sem alteração do código-fonte.

#### Multicast

1. O cliente conhece diretamente o grupo `230.0.0.1`, a porta `4524` e a interface `127.0.0.1`. Ele não precisa conhecer uma instância específica do servidor, mas ainda conhece a localização lógica do grupo e a interface utilizada. Por isso, a transparência de localização é apenas parcial.

2. Nesse caso, o cliente não monta uma pergunta para o servidor, mas o servidor ainda cria cada aviso como texto e o converte em bytes, enquanto o cliente recebe o datagrama e faz a decodificação UTF-8. A API cuida da entrega ao grupo, porém a aplicação continua manipulando sockets, pacotes e serialização. Portanto, a transparência de acesso também é parcial.

3. Em teoria, outro emissor poderia publicar no mesmo grupo sem exigir mudança no cliente. Porém, nesta implementação, cliente e servidor estão ligados à interface de loopback. Um servidor em outra máquina não alcançaria o cliente sem alterar essa configuração e garantir suporte ao tráfego multicast na rede. Logo, o código atual não sobreviveria à mudança de máquina sem ajustes.

#### WebSocket

1. Os clientes usam endereços fixos: `ws://localhost:8965` em Java e `ws://localhost:8966` em Python. O endereço e a porta continuam explícitos, o que prejudica a transparência de localização.

2. O cliente envia a mensagem digitada como texto e o servidor recebe uma `String`, mas as bibliotecas WebSocket escondem o handshake, a divisão em quadros e a delimitação sobre a conexão TCP. A aplicação ainda define e interpreta o conteúdo textual, então a transparência de acesso é parcial, embora seja maior do que no TCP e no UDP implementados diretamente com sockets.

3. Se o servidor mudar de computador, a URI com `localhost` deixará de encontrá-lo. Sem utilizar uma configuração externa, DNS ou outro mecanismo de descoberta, seria necessário alterar a URI no código do cliente. Portanto, a solução atual não continuaria funcionando sem mudança no código-fonte.

### Perguntas — Parte A

#### 1. Dentre os oito tipos de transparência listados, qual é a mais visível para o programador que está usando um serviço remoto? Justifique.

A transparência de acesso é a mais visível para quem usa o serviço remoto. Ela determina se o programador precisa lidar diretamente com sockets, bytes, envio, recebimento e parsing ou se pode utilizar uma operação semelhante a uma chamada de método comum. No gRPC, o cliente constrói uma mensagem tipada e chama um método do stub. Mesmo sendo uma comunicação remota, os detalhes mecânicos de serialização e transporte ficam escondidos pela infraestrutura.

#### 2. Transparência total é sempre desejável? Dê um exemplo de uma situação em que esconder completamente que uma operação é remota atrapalharia mais do que ajudaria.

Não. Uma operação remota pode ter latência, ficar indisponível ou terminar depois de o cliente perder a conexão. Se uma chamada para confirmar um pagamento parecesse completamente local, por exemplo, o programador poderia repetir automaticamente a operação após uma demora sem considerar que o primeiro pagamento talvez já tenha sido processado. Nesse caso, esconder a natureza remota poderia causar cobrança duplicada. É melhor deixar visíveis mecanismos como prazo, estado da operação, erro de rede e regras de repetição.

#### 3. Comparando o cliente TCP do laboratório anterior com o cliente gRPC, qual exige que você “pense em rede” e qual permite que você “pense no problema”? A que tipo de transparência isso se relaciona?

O cliente TCP exige que o programador pense diretamente na rede: ele cria o socket, abre a conexão, converte mensagens para bytes, envia dados, lê a resposta e depende de uma convenção textual conhecida pelo servidor. Já o cliente gRPC trabalha com `PerguntaHorario`, `RespostaHorario` e métodos do stub. Ele permite concentrar a atenção no problema, como consultar o horário ou acompanhar avisos, enquanto o código gerado cuida da serialização e da comunicação HTTP/2. Essa diferença está relacionada principalmente à transparência de acesso.

## Parte B — Protocol Buffers e o contrato do serviço

### 1. Qual é a vantagem de ter um contrato explícito e gerado automaticamente em vez de combinar o formato das mensagens apenas “de boca”?

O contrato explícito registra em um único lugar quais operações existem, quais mensagens elas recebem e devolvem e quais são os tipos de cada campo. Isso reduz ambiguidades entre cliente e servidor e evita que cada lado interprete o formato de maneira diferente. Como as classes e os stubs são gerados automaticamente, boa parte do código repetitivo de serialização, desserialização e validação estrutural não precisa ser escrita manualmente. Alterações no contrato também ficam documentadas e podem ser detectadas durante a geração ou compilação.

### 2. O mesmo arquivo `central.proto` gerou código para Java e Python. O que isso sugere sobre equipes que usam linguagens diferentes em um sistema distribuído real?

Isso mostra que as equipes não precisam utilizar a mesma linguagem para se comunicar. Uma equipe pode implementar o servidor em Java e outra desenvolver um cliente em Python, desde que ambas utilizem o mesmo contrato `.proto`. O contrato funciona como uma interface comum entre as linguagens e permite que cada equipe escolha a tecnologia mais adequada sem criar formatos incompatíveis de mensagens.

### 3. Nos arquivos gerados, onde ficam definidas as operações `ConsultarHorario` e `AcompanharAvisos`? Cite pelo menos uma classe ou método reconhecido.

No Java, as operações aparecem em `CentralAtendimentoGrpc`. O servidor estende `CentralAtendimentoGrpc.CentralAtendimentoImplBase`, e o cliente usa `CentralAtendimentoBlockingStub`, que fornece os métodos `consultarHorario` e `acompanharAvisos`.

No Python, `central_pb2_grpc.py` contém `CentralAtendimentoStub`, `CentralAtendimentoServicer` e `add_CentralAtendimentoServicer_to_server`. No stub, `ConsultarHorario` é configurado como uma chamada `unary_unary`, enquanto `AcompanharAvisos` é configurado como `unary_stream`.

## Parte C — RPC unária: `ConsultarHorario`

### 1. Cite, em alto nível, pelo menos três coisas que acontecem “por baixo dos panos” entre a chamada do stub e o retorno da função no servidor.

Primeiro, a mensagem `PerguntaHorario` é serializada pelo Protocol Buffers. Depois, o gRPC envia a requisição pelo canal HTTP/2 até a porta do servidor. No servidor, a requisição é desserializada e encaminhada ao método `consultarHorario` ou `ConsultarHorario` correspondente. Após a execução do método, a `RespostaHorario` também é serializada, enviada pela rede e reconstruída pelo cliente. O gRPC ainda transporta o status da chamada e informa erros caso a comunicação não seja concluída.

### 2. Compare esta implementação com o `ClienteTCP` anterior. Onde estava, no TCP, o equivalente a montar a mensagem e interpretar a resposta? Quem faz esse trabalho agora no gRPC?

No TCP, o próprio cliente lia a entrada, acrescentava a delimitação necessária, convertia a string para bytes e enviava pelo socket. O servidor lia a linha, comparava o conteúdo com comandos conhecidos e montava outra resposta textual. Ao receber a resposta, o cliente precisava ler e interpretar o texto.

No gRPC, o cliente preenche campos de uma mensagem gerada, como `nome_aluno`, e chama um método do stub. As classes geradas pelo Protocol Buffers e a biblioteca gRPC fazem a serialização, o envio, a desserialização e a associação da requisição ao método correto. A aplicação continua responsável pelas regras do serviço, mas deixa de implementar manualmente o protocolo de mensagens.

### 3. O que aconteceu ao chamar o stub com o servidor desligado?

No teste com a porta Python `50139` sem nenhum servidor em execução, o cliente solicitou o nome normalmente, mas a chamada não recebeu uma resposta. O programa terminou com `grpc._channel._InactiveRpcError` e status `StatusCode.UNAVAILABLE`. A mensagem indicou conexão recusada em `127.0.0.1:50139`, com o erro `10061` do Windows. Isso demonstra que o stub esconde os detalhes do transporte, mas a aplicação ainda precisa considerar indisponibilidade e falhas de rede.

## Parte D — RPC com streaming de servidor: `AcompanharAvisos`

### 1. Se vários clientes gRPC precisassem receber os mesmos avisos ao mesmo tempo, o que precisaria mudar na implementação do servidor?

Na implementação atual, cada chamada de `AcompanharAvisos` cria um fluxo independente e começa sua própria sequência de cinco avisos. Para que todos recebam o mesmo aviso no mesmo momento, o servidor precisaria manter uma fonte compartilhada de avisos e registrar os clientes inscritos. Quando um novo aviso fosse produzido, ele seria encaminhado para cada `StreamObserver` ativo em Java ou para filas associadas aos geradores ativos em Python. Também seria necessário sincronizar o acesso à lista de inscritos e remover clientes que encerrassem ou cancelassem a conexão. Cada cliente continuaria tendo seu próprio fluxo gRPC, mas todos consumiriam os eventos da mesma fonte.

### 2. Compare o streaming em Java, com `StreamObserver` e `onNext`, com o streaming em Python, implementado com `yield`. Qual abordagem você achou mais natural? Justifique.

Em Java, o servidor recebe um `StreamObserver<Aviso>` e envia cada item chamando `onNext`; ao final, precisa chamar `onCompleted` ou `onError`. Essa abordagem deixa explícito o ciclo de vida do fluxo, mas exige mais chamadas e controle manual.

Em Python, o método funciona como uma função geradora: cada `yield` entrega um aviso e a execução continua daquele ponto na próxima solicitação do fluxo. Achei a abordagem com `yield` mais natural de entender porque o código se parece com um laço que produz valores gradualmente, sem precisar controlar o observador diretamente. Apesar da diferença de sintaxe, as duas implementações alcançam o mesmo resultado para o cliente.

### 3. O que aconteceu quando o cliente fechou a conexão no meio do envio dos cinco avisos?

No teste, os clientes foram encerrados depois de receber o aviso 3. No Java, o fechamento do canal não interrompeu imediatamente a thread que executava o laço: o servidor ainda registrou o envio dos avisos 4 e 5 e chegou ao final do método, embora o cliente não pudesse mais recebê-los.

No Python, o servidor chegou a preparar e registrar o aviso 4. Em seguida, o gRPC encerrou o gerador; o bloco `finally` encontrou o contexto inativo e registrou o fluxo como cancelado, sem concluir o envio do aviso 5. Os avisos recebidos antes do fechamento continuaram válidos, mas o cliente não pôde considerar a sequência completa. Uma implementação real deveria detectar o cancelamento, interromper o trabalho desnecessário e definir uma estratégia de retomada ou confirmação.
