# Respostas — Laboratório de Redes

## Parte A — TCP

### 1. O que acontece ao iniciar o cliente antes do servidor?

Quando o cliente é iniciado antes do servidor, a tentativa de conexão é recusada. Em Java, normalmente ocorre uma `ConnectException`; em Python, pode ocorrer `ConnectionRefusedError`. Isso acontece porque o TCP é orientado a conexão e precisa realizar o handshake com um servidor que já esteja escutando na porta 5078. Sem o servidor, não existe processo para aceitar a conexão.

### 2. Como o TCP garante a ordem das mensagens?

O TCP numera os segmentos enviados usando números de sequência. O destinatário confirma o recebimento por meio de reconhecimentos, chamados ACKs. Quando um segmento chega fora de ordem, ele pode ser armazenado até que os anteriores cheguem. Segmentos perdidos também podem ser retransmitidos. Assim, a aplicação recebe um fluxo de bytes confiável e na ordem correta.

### 3. O servidor atual suporta dois clientes simultaneamente?

Não. O servidor chama `accept()` apenas uma vez e atende o cliente aceito no mesmo fluxo de execução. Enquanto esse cliente está sendo atendido, não existe outra chamada a `accept()` nem uma nova thread para processar outro cliente. Um segundo cliente pode ficar aguardando temporariamente na fila do sistema operacional, mas o código encerra o servidor depois que o primeiro cliente envia `sair`, portanto ele não é atendido. Para suportar vários clientes, seria necessário manter `accept()` em um laço e tratar cada conexão separadamente, por exemplo usando threads.

## Parte B — UDP

### 1. O que aconteceu quando a mensagem foi enviada com o servidor desligado?

Durante o teste normal, o cliente enviou os datagramas e recebeu as respostas do servidor. Depois que o servidor foi encerrado, o método `sendto` ainda conseguiu enviar a mensagem porque o UDP não realiza uma conexão ou um handshake antes do envio. Ao tentar receber a resposta, o cliente Python apresentou `ConnectionResetError`, com o código `WinError 10054`, indicando que não existia processo atendendo naquela porta.

No TCP, essa falha normalmente seria identificada durante a tentativa de conexão, antes da troca de mensagens. No UDP, o envio pode acontecer mesmo sem um destinatário disponível, pois o protocolo não confirma previamente a existência do receptor.

### 2. Quais aplicações reais utilizam UDP?

Um exemplo é o DNS. Consultas DNS normalmente são pequenas e precisam de resposta rápida. Se a resposta não chegar, o cliente pode repetir a consulta, evitando o custo de estabelecer uma conexão TCP para cada pedido.

Outro exemplo é a transmissão de voz e vídeo em tempo real, como chamadas pela internet. Nesse caso, um pacote atrasado pode deixar de ser útil. É melhor continuar reproduzindo os pacotes mais recentes do que interromper a comunicação esperando a retransmissão de um pacote antigo.

### 3. Seria possível manter um registro dos clientes em uma aplicação UDP?

Sim, mas esse registro precisaria ser implementado pela própria aplicação. O UDP não possui conexões persistentes nem informa automaticamente quando um cliente entra ou sai. O servidor poderia armazenar o endereço IP, a porta, um identificador de sessão e o horário do último datagrama recebido.

Também seriam necessários mecanismos como registro inicial, mensagens periódicas de atividade e expiração por tempo. Assim, a aplicação criaria um conceito lógico de sessão sobre o UDP, aumentando a complexidade da arquitetura.

## Parte C — Multicast

### 1. Qual é a diferença entre unicast repetido e multicast?

No unicast, o remetente precisa enviar uma cópia separada da mensagem para cada cliente. Para três clientes, são realizados três envios, aumentando o processamento do remetente e o tráfego gerado na origem.

No multicast, o remetente envia apenas um datagrama para o endereço do grupo. A infraestrutura de rede replica o pacote somente quando necessário para alcançar os integrantes inscritos. Isso reduz a quantidade de dados enviados pelo servidor e torna a distribuição para muitos destinatários mais eficiente.

### 2. O que é TTL no multicast?

TTL significa `time-to-live` e determina quantos saltos por roteadores um pacote multicast pode percorrer. Cada roteador reduz esse valor e descarta o pacote quando ele chega a zero.

No projeto foi utilizado TTL igual a 2. Esse valor mantém os avisos limitados à rede local ou a uma região muito próxima, impedindo que pacotes multicast sejam propagados indefinidamente por outras redes.

### 3. Um cliente recebe os avisos enviados enquanto estava offline?

Não. O multicast utilizado no projeto funciona sobre UDP e não mantém histórico, confirmação de recebimento ou mecanismo de retransmissão. O cliente recebe somente os datagramas enviados enquanto está inscrito no grupo e com o programa em execução.

Para recuperar avisos perdidos, seria necessário adicionar outro componente à aplicação, como um banco de dados ou serviço de mensagens persistentes, permitindo que o cliente consultasse o histórico ao se reconectar.
