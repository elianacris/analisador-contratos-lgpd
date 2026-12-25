# Analisador de contratos LGPD

Anexe um contrato em PDF, Word ou TXT, ou cole o texto, e veja se ele cobre cinco pontos importantes da Lei Geral de Proteção de Dados. As cláusulas encontradas aparecem grifadas, com uma explicação e uma sugestão de ajuste.

![Contrato com cláusulas grifadas e a lista de pontos ao lado](docs/tela.png)

## O problema

Muitos contratos citam a LGPD em uma frase genérica e deixam de fora o que realmente protege as pessoas. Este projeto ajuda quem não é da área jurídica a perceber o que falta antes de assinar ou de pedir uma revisão.

## O que é verificado

| Ponto | Pergunta | Base legal (Lei 13.709/2018) |
|---|---|---|
| Finalidade | Para que os dados serão usados? | art. 6º, I a III, e art. 9º, I |
| Prazo de guarda | Por quanto tempo serão guardados? | art. 9º, II, e arts. 15 e 16 |
| Compartilhamento | Podem ir para terceiros? | art. 7º, § 5º, e art. 9º, V |
| Direitos do titular | Como pedir acesso, correção ou exclusão? | arts. 9º, VII, e 18 |
| Responsabilidade | Quem responde se houver problema? | arts. 42 e 52 |

Cada ponto recebe um resultado:

- **Previsto (verde):** o contrato trata do ponto de forma clara.
- **Incompleto (amarelo):** o contrato toca no ponto, mas falta algo.
- **Atenção (vermelho):** o ponto não aparece ou a cláusula é arriscada.

## Como rodar

Você precisa de Java 21, Maven e Node 22.12 ou mais novo.

```bash
# Terminal 1: API em http://localhost:8080
cd backend
mvn spring-boot:run

# Terminal 2: tela em http://localhost:5173
cd frontend
npm install
npm run dev
```

Ou tudo junto com Docker, em http://localhost:8080:

```bash
docker build -t analisador .
docker run -p 8080:8080 analisador
```

Testes: `mvn test` no `backend` e `npm test` no `frontend`.

## Como funciona

```
frontend (React) ── POST /api/analises ──> web ──> dominio <── regras
```

- `dominio`: divide o contrato em frases e reúne os resultados. Não depende do Spring.
- `regras`: uma classe por ponto. Para criar um novo ponto, implemente `Regra`.
- `web`: API e configuração do Spring.

### Decisões

- **Regras antes de IA.** O resultado é previsível, testável e gratuito, e serve de referência para avaliar a IA depois.
- **Proibição não é risco.** "É vedado compartilhar sem autorização" protege o titular, mesmo citando uma prática arriscada. As regras tratam essa diferença.
- **A API devolve posições, não só texto.** Assim a tela grifa o contrato original sem procurar as frases de novo.
- **Um serviço só.** Em produção, o Spring Boot entrega a tela e a API no mesmo endereço, sem CORS. O `Dockerfile` monta tudo e o `render.yaml` publica no Render.
- **Privacidade.** O arquivo é lido no navegador e só o texto vai para a API, que não salva nem registra em log.

## Limites

A análise procura palavras e expressões. Ela pode errar com redações incomuns e não entende o contexto como uma pessoa. **Não substitui a leitura de um advogado.** PDF escaneado não funciona, porque é só imagem. Os contratos da pasta `exemplos` são fictícios.

## Próximos passos

- [ ] Explicação das cláusulas com IA, com a chave guardada só no back-end
- [ ] Leitura de documentos escaneados (OCR)
