import { useRef, useState, type FormEvent } from 'react'
import arriscado from '../../exemplos/arriscado.txt?raw'
import comLacunas from '../../exemplos/com-lacunas.txt?raw'
import protegido from '../../exemplos/protegido.txt?raw'
import { analisarContrato, type Analise, type Situacao } from './api'
import { grifar } from './grifos'

const EXEMPLOS = [
  { nome: 'Folha de pagamento', texto: protegido },
  { nome: 'Sistema escolar', texto: comLacunas },
  { nome: 'Clube de vantagens', texto: arriscado },
]

const ROTULO: Record<Situacao, string> = {
  VERDE: 'Previsto',
  AMARELO: 'Incompleto',
  VERMELHO: 'Atenção',
}

const PERGUNTAS = [
  'Para que os dados serão usados?',
  'Por quanto tempo serão guardados?',
  'Podem ir para terceiros?',
  'Como a pessoa pede acesso, correção ou exclusão?',
  'Quem responde se houver vazamento?',
]

export function App() {
  const [texto, setTexto] = useState('')
  const [analise, setAnalise] = useState<Analise | null>(null)
  const [aberto, setAberto] = useState<string | null>(null)
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)
  const folha = useRef<HTMLDivElement>(null)
  const resultado = useRef<HTMLHeadingElement>(null)

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const nova = await analisarContrato(texto)
      setAnalise(nova)
      setAberto(nova.achados.find((achado) => achado.situacao !== 'VERDE')?.ponto ?? null)
      requestAnimationFrame(() => resultado.current?.focus())
    } catch (falha) {
      setErro((falha as Error).message)
    } finally {
      setEnviando(false)
    }
  }

  function abrir(ponto: string) {
    const novo = aberto === ponto ? null : ponto
    setAberto(novo)
    if (novo) {
      folha.current?.querySelector(`[data-pontos~="${novo}"]`)?.scrollIntoView({ block: 'nearest' })
    }
  }

  return (
    <>
      <header>
        <h1>Este contrato cuida bem dos dados pessoais?</h1>
        <p>
          Cole o texto e veja se ele cobre cinco pontos da LGPD. As cláusulas encontradas aparecem grifadas, com uma
          sugestão do que ajustar.
        </p>
      </header>

      <main>
        {analise ? (
          <section className="folha" aria-label="Contrato com grifos">
            <div className="folha-acoes">
              <button type="button" className="discreto" onClick={() => setAnalise(null)}>
                Editar o texto
              </button>
            </div>
            <div className="contrato" ref={folha} tabIndex={0}>
              {grifar(texto, analise.achados).map((pedaco) =>
                pedaco.situacao ? (
                  <mark
                    key={pedaco.inicio}
                    className={pedaco.situacao.toLowerCase()}
                    data-pontos={pedaco.pontos.join(' ')}
                    data-ativo={aberto !== null && pedaco.pontos.includes(aberto)}
                    onClick={() => setAberto(pedaco.pontos[0])}
                  >
                    {pedaco.texto}
                  </mark>
                ) : (
                  <span key={pedaco.inicio}>{pedaco.texto}</span>
                ),
              )}
            </div>
          </section>
        ) : (
          <form className="folha" onSubmit={enviar}>
            <div className="folha-acoes">
              <span>Exemplos fictícios:</span>
              {EXEMPLOS.map((exemplo) => (
                <button key={exemplo.nome} type="button" className="discreto" onClick={() => setTexto(exemplo.texto)}>
                  {exemplo.nome}
                </button>
              ))}
            </div>
            <label htmlFor="contrato">Texto do contrato</label>
            <textarea
              id="contrato"
              className="contrato"
              value={texto}
              onChange={(evento) => setTexto(evento.target.value)}
              placeholder="Cole aqui as cláusulas do contrato."
              aria-describedby="privacidade"
            />
            {erro && (
              <p className="erro" role="alert">
                {erro}
              </p>
            )}
            <div className="envio">
              <button type="submit" className="principal" disabled={enviando || !texto.trim()}>
                {enviando ? 'Analisando…' : 'Analisar contrato'}
              </button>
              <p id="privacidade">O texto não é salvo. Mesmo assim, evite colar nomes, CPFs e valores reais.</p>
            </div>
          </form>
        )}

        <aside>
          {analise ? (
            <>
              <h2 ref={resultado} tabIndex={-1}>
                {resumir(analise)}
              </h2>
              <ul className="achados">
                {analise.achados.map((achado) => (
                  <li key={achado.ponto}>
                    <button type="button" aria-expanded={aberto === achado.ponto} onClick={() => abrir(achado.ponto)}>
                      <span>{achado.titulo}</span>
                      <mark className={achado.situacao.toLowerCase()}>{ROTULO[achado.situacao]}</mark>
                    </button>
                    {aberto === achado.ponto && (
                      <div className="detalhe">
                        <p>{achado.resumo}</p>
                        <p>
                          <strong>O que fazer:</strong> {achado.sugestao}
                        </p>
                        <p className="base">{achado.baseLegal}</p>
                      </div>
                    )}
                  </li>
                ))}
              </ul>
              <p className="aviso">{analise.aviso}</p>
            </>
          ) : (
            <>
              <h2>O que vamos procurar</h2>
              <ul className="perguntas">
                {PERGUNTAS.map((pergunta) => (
                  <li key={pergunta}>{pergunta}</li>
                ))}
              </ul>
            </>
          )}
        </aside>
      </main>
    </>
  )
}

function resumir({ verdes, achados }: Analise) {
  if (verdes === achados.length) return 'Todos os pontos estão previstos'
  if (verdes === 0) return 'Nenhum ponto está bem coberto'
  return `${verdes} de ${achados.length} pontos estão previstos`
}
