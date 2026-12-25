// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, expect, test, vi } from 'vitest'
import { App } from './App'
import type { Achado, Situacao } from './api'
import { grifar } from './grifos'

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
})

function achado(ponto: string, situacao: Situacao, inicio: number, fim: number): Achado {
  return {
    ponto, situacao, titulo: `Título ${ponto}`, resumo: `Resumo ${ponto}`, sugestao: 'Ajuste', baseLegal: 'LGPD',
    trechos: [{ inicio, fim, texto: '' }],
  }
}

test('grifa os trechos sem perder nenhum caractere', () => {
  const pedacos = grifar('0123456789', [achado('A', 'VERDE', 2, 6), achado('B', 'VERMELHO', 4, 8)])

  expect(pedacos.map((p) => [p.texto, p.situacao])).toEqual([
    ['01', null], ['23', 'VERDE'], ['45', 'VERMELHO'], ['67', 'VERMELHO'], ['89', null],
  ])
  expect(pedacos[2].pontos).toEqual(['B', 'A'])
})

test('mostra o resultado e abre o primeiro ponto com problema', async () => {
  const corpo = {
    verdes: 1, amarelos: 0, vermelhos: 1, aviso: 'Pode errar.',
    achados: [achado('A', 'VERDE', 0, 5), achado('B', 'VERMELHO', 6, 9)],
  }
  vi.stubGlobal('fetch', vi.fn(async () => new Response(JSON.stringify(corpo))))
  render(<App />)

  fireEvent.click(screen.getByRole('button', { name: 'Clube de vantagens' }))
  fireEvent.click(screen.getByRole('button', { name: 'Analisar contrato' }))

  expect(await screen.findByText('1 de 2 pontos estão previstos')).toBeTruthy()
  expect(screen.getByText('Resumo B')).toBeTruthy()
  expect(screen.queryByText('Resumo A')).toBeNull()
})

test('mostra a mensagem da API quando o texto é recusado', async () => {
  vi.stubGlobal('fetch', vi.fn(async () => new Response('{"mensagem":"O texto é curto demais."}', { status: 400 })))
  render(<App />)

  fireEvent.change(screen.getByLabelText('Texto do contrato'), { target: { value: 'oi' } })
  fireEvent.click(screen.getByRole('button', { name: 'Analisar contrato' }))

  expect((await screen.findByRole('alert')).textContent).toBe('O texto é curto demais.')
})
