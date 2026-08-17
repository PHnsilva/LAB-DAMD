# Respostas — Laboratório de Redes

## Parte A — TCP

### 1. O que acontece ao iniciar o cliente antes do servidor?

Quando o cliente é iniciado antes do servidor, a tentativa de conexão é recusada. Em Java, normalmente ocorre uma `ConnectException`; em Python, pode ocorrer `ConnectionRefusedError`. Isso acontece porque o TCP é orientado a conexão e precisa realizar o handshake com um servidor que já esteja escutando na porta 5078. Sem o servidor, não existe processo para aceitar a conexão.

### 2. Como o TCP garante a ordem das mensagens?

O TCP numera os segmentos enviados usando números de sequência. O destinatário confirma o recebimento por meio de reconhecimentos, chamados ACKs. Quando um segmento chega fora de ordem, ele pode ser armazenado até que os anteriores cheguem. Segmentos perdidos também podem ser retransmitidos. Assim, a aplicação recebe um fluxo de bytes confiável e na ordem correta.

### 3. O servidor atual suporta dois clientes simultaneamente?

Não. O servidor chama `accept()` apenas uma vez e atende o cliente aceito no mesmo fluxo de execução. Enquanto esse cliente está sendo atendido, não existe outra chamada a `accept()` nem uma nova thread para processar outro cliente. Um segundo cliente pode ficar aguardando temporariamente na fila do sistema operacional, mas o código encerra o servidor depois que o primeiro cliente envia `sair`, portanto ele não é atendido. Para suportar vários clientes, seria necessário manter `accept()` em um laço e tratar cada conexão separadamente, por exemplo usando threads.
