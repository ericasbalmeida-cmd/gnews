# Revisão de credenciais (P3)

Revisão local e somente leitura dos arquivos do projeto e dos commits alcançáveis
pelas referências Git locais em 17/12/2026. Não foram feitas chamadas externas.
Valores de credenciais foram omitidos.

## Achados

| Severidade | Arquivo e localização | Classificação | Evidência e impacto |
|---|---|---|---|
| Baixa | `src/main/resources/application.yml:9`; `extras/news-site.html:569`; `src/test/java/com/gnews/fake/controller/ArticleApiTest.java:26`; commit `b4a4404` | Chave de demonstração, não uma credencial real identificada | A configuração do servidor, o cliente público e o teste usam o mesmo valor fixo de demonstração (omitido). O README também o descreve como chave de teste (`README.md:24,38`). O interceptor usa a chave para autorizar as rotas da API (`src/main/java/com/gnews/fake/config/ApiKeyInterceptor.java:32-35`). Como a chave está no JavaScript entregue ao navegador, ela não pode ser considerada secreta. Se a implantação Render mantiver o padrão do repositório, qualquer pessoa pode usar essa chave; a configuração efetiva da implantação não foi verificada. |

## Workflow de revisão com Gemini

`.github/workflows/ai-review.yml:24-25` obtém `GITHUB_TOKEN` e `GEMINI_API_KEY`
por referências a `secrets` do GitHub Actions. O workflow mapeia o segredo
Gemini para a variável de ambiente `OPENAI_API_KEY`, usada pela ação de revisão.
Não há valor literal de chave Gemini ou token escrito no arquivo.

## Histórico e limites

Não foram identificadas credenciais reais prováveis nos arquivos atuais nem nos
14 commits alcançáveis pelas referências Git locais examinadas. A presença de
nomes de variáveis, placeholders e chaves de demonstração não foi classificada
como exposição de credencial real.

Esta revisão não confirma o valor dos secrets configurados no GitHub, a
configuração em execução no Render, eventuais logs de workflow ou objetos Git
inalcançáveis e arquivos locais não rastreados. Não houve acesso externo.

## Ações propostas

- Não reutilizar a chave embutida no cliente como autenticação secreta.
- Se a API exigir acesso restrito, manter a credencial somente no servidor,
  configurá-la fora do repositório e servir o cliente por um backend que não
  exponha essa credencial.
- Confirmar, por um canal autorizado, se a implantação Render substitui o
  valor padrão e se os secrets necessários estão configurados no GitHub Actions.
