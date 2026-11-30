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

Utilizar serviço externo de armazenamento. Avaliar Cloudinary e Cloudflare R2, considerando preços, limites, transformação/otimização e facilidade de integração.

O banco armazena URLs e metadados. Cada produto terá três imagens.

Implementar:
- Validação de formatos permitidos.
- Limite de tamanho.
- Nomes seguros.
- Otimização/compressão quando apropriado.
- Carregamento otimizado no catálogo.
- Tratamento de falhas de upload.
- Substituição e exclusão de arquivos antigos.
- Estratégia resiliente para falhas na exclusão de arquivos externos.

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
