export type Situacao = 'VERDE' | 'AMARELO' | 'VERMELHO'

export interface Trecho {
  inicio: number
  fim: number
  texto: string
}

export interface Achado {
  ponto: string
  titulo: string
  situacao: Situacao
  resumo: string
  sugestao: string
  baseLegal: string
  trechos: Trecho[]
}

export interface Analise {
  verdes: number
  amarelos: number
  vermelhos: number
  achados: Achado[]
  aviso: string
}

const SEM_CONEXAO = 'Não foi possível falar com a API. Confira se o back-end está rodando na porta 8080 e tente de novo.'

export async function analisarContrato(texto: string): Promise<Analise> {
  let resposta: Response
  try {
    resposta = await fetch('/api/analises', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ texto }),
    })
  } catch {
    throw new Error(SEM_CONEXAO)
  }
  const corpo = await resposta.json().catch(() => null)
  if (!resposta.ok || !corpo) {
    throw new Error(corpo?.mensagem ?? SEM_CONEXAO)
  }
  return corpo as Analise
}
