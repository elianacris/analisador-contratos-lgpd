import type { Achado, Situacao } from './api'

export interface Pedaco {
  inicio: number
  texto: string
  situacao: Situacao | null
  pontos: string[]
}

const GRAVIDADE: Record<Situacao, number> = { VERDE: 1, AMARELO: 2, VERMELHO: 3 }

/**
 * Corta o contrato em pedaços com e sem grifo. Uma frase pode servir a mais de um ponto:
 * nesse caso o pedaço guarda todos e fica com a cor do mais grave.
 */
export function grifar(texto: string, achados: Achado[]): Pedaco[] {
  const cortes = new Set([0, texto.length])
  for (const achado of achados) {
    for (const trecho of achado.trechos) {
      cortes.add(trecho.inicio)
      cortes.add(trecho.fim)
    }
  }
  const posicoes = [...cortes].sort((a, b) => a - b)

  return posicoes.slice(0, -1).map((inicio, i) => {
    const fim = posicoes[i + 1]
    const donos = achados
      .filter((achado) => achado.trechos.some((trecho) => trecho.inicio <= inicio && trecho.fim >= fim))
      .sort((a, b) => GRAVIDADE[b.situacao] - GRAVIDADE[a.situacao])
    return {
      inicio,
      texto: texto.slice(inicio, fim),
      situacao: donos[0]?.situacao ?? null,
      pontos: donos.map((achado) => achado.ponto),
    }
  })
}
