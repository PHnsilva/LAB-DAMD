# Manutenção

- Preservar os diretórios dos laboratórios, as respostas e as evidências da entrega acadêmica.
- Usar `lab-grpc/proto/central.proto` como fonte do contrato. Maven aponta para essa pasta; os stubs Python são regenerados conforme o [guia](execucao.md).
- O servidor TCP lê mensagens terminadas por linha em UTF-8. TCP é um fluxo de bytes e uma leitura isolada pode receber partes de uma mensagem ou várias mensagens.
- As imagens de evidência pertencem à entrega anterior. Uma execução nova depende de portas, runtimes e configuração de rede disponíveis.
- O nome `DistributedSystemsLab` é uma proposta do planejamento. O identificador LAB-DAMD foi preservado para manter referências acadêmicas; a alteração do nome do repositório depende de decisão do autor.

## Referência consultada

[Triangulum](https://github.com/PHnsilva/Triangulum/tree/42a9c8d7d11754849c920fd345a48081895795e5), revisão `42a9c8d`: guia de início e organização documental. A estrutura existente foi mantida para preservar os exercícios e suas referências.

## Revisão futura

Confirmar com o autor se o nome do repositório pode mudar e se os exemplos devem aceitar endereços e portas por configuração. A compatibilidade entre implementações e a execução em redes diferentes exigem ambiente apropriado.
