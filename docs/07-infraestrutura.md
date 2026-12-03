# 7. Infraestrutura, imagens e publicação

## Desenvolvimento local
Utilizar Docker Compose para coordenar:
- Frontend Angular.
- Backend Spring Boot.
- PostgreSQL.

Configurar:
- Volume persistente para PostgreSQL.
- Variáveis de ambiente.
- Health checks.
- Dependências entre serviços.
- Exposição somente das portas necessárias.

Não versionar `.env` com credenciais reais. Fornecer arquivo de exemplo sem segredos quando necessário.

## Armazenamento de imagens
Não armazenar arquivos de imagem no PostgreSQL nem no filesystem efêmero do container.

O provedor escolhido para esta etapa é o Cloudinary. O backend envia as imagens usando o SDK Java; credenciais são fornecidas somente por variáveis de ambiente (`CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY` e `CLOUDINARY_API_SECRET`) e nunca são expostas ao Angular.

O banco armazena as URLs seguras e o `public_id` retornados pelo Cloudinary. Cada produto terá três imagens JPEG, com limite de 200.000 bytes por arquivo. O identificador permite localizar os ativos em futuras substituições e exclusões.

Implementar:
- Validação de formatos permitidos.
- Limite de tamanho.
- Nomes seguros.
- Otimização/compressão quando apropriado.
- Carregamento otimizado no catálogo.
- Tratamento de falhas de upload.
- Substituição e exclusão de arquivos antigos.
- Estratégia resiliente para falhas na exclusão de arquivos externos.
- Retentativa agendada para exclusões pendentes; produtos nessa situação ficam ocultos do catálogo até a remoção dos ativos.

No fluxo de cadastro e substituição, se o envio de uma imagem posterior ou a transação do banco falhar, solicitar a remoção dos ativos recém-enviados. Ao substituir uma imagem, registrar a remoção do ativo antigo como pendência transacional. Na exclusão do produto, ocultá-lo do catálogo e manter seus registros até que todos os ativos tenham sido removidos. O processamento automático ocorre em lotes a cada 60 segundos, com intervalo exponencial limitado em caso de falha.

## Hospedagem inicial
Utilizar Render:
- Angular compilado e publicado como Static Site.
- Spring Boot como Docker Web Service.
- PostgreSQL gerenciado.
- Serviço externo para imagens.

Inicialmente utilizar o domínio fornecido pela Render. A possibilidade de comprar e configurar domínio próprio fica para uma etapa futura.

Antes da implantação, verificar limites, custos, persistência, disponibilidade, backups, políticas de suspensão e condições atuais dos planos. Não presumir que planos gratuitos oferecem disponibilidade contínua ou persistência suficiente.

## Monitoramento e logs
Implementar solução proporcional ao projeto:
- Logs estruturados no backend.
- Registro de erros e exceções.
- Não registrar segredos, cookies ou tokens.
- Health checks.
- Monitoramento básico de disponibilidade.
- Níveis de log apropriados.

Evitar infraestrutura paga ou complexa sem necessidade.

## Privacidade
A política de privacidade e as definições finais de adequação à LGPD serão tratadas no final do projeto. Desde o início, minimizar coleta de dados e adotar boas práticas de privacidade.
