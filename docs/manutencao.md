# Manutenção

- Preservar os diretórios dos laboratórios, as respostas e as evidências da entrega acadêmica.
- Usar `lab-grpc/proto/central.proto` como fonte do contrato. Maven aponta para essa pasta; os stubs Python são regenerados conforme o [guia](execucao.md).
- O servidor TCP lê mensagens terminadas por linha em UTF-8. TCP é um fluxo de bytes e uma leitura isolada pode receber partes de uma mensagem ou várias mensagens.
- As imagens de evidência pertencem à entrega anterior. Uma execução nova depende de portas, runtimes e configuração de rede disponíveis.
- O repositório passou a se chamar `DistributedSystemsLab`. O pacote Java `br.pucminas.labdamd` foi mantido para preservar as referências acadêmicas e o contrato Protobuf.
- Portas e endereços são configuráveis por variáveis de ambiente. Os padrões e exemplos estão no [guia de execução](execucao.md).

## Referência consultada

[Triangulum](https://github.com/PHnsilva/Triangulum/tree/42a9c8d7d11754849c920fd345a48081895795e5), revisão `42a9c8d`: guia de início e organização documental. A estrutura existente foi mantida para preservar os exercícios e suas referências.

## Revisão futura

A comunicação entre máquinas diferentes depende das interfaces, rotas e regras de rede disponíveis. As evidências antigas permanecem como registro da entrega acadêmica.
