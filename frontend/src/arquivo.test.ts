import { expect, test } from 'vitest'
import { lerArquivo } from './arquivo'

test('lê TXT em UTF-8 e no formato antigo do Windows', async () => {
  const antigo = new Uint8Array([67, 108, 225, 117, 115, 117, 108, 97]) // "Cláusula" em windows-1252
  expect(await lerArquivo(new File(['Cláusula 1\r\nObjeto\n'], 'a.txt'))).toBe('Cláusula 1\nObjeto')
  expect(await lerArquivo(new File([antigo], 'b.TXT'))).toBe('Cláusula')
})

test.each([
  ['contrato.doc', 'x', 'formato antigo do Word'],
  ['foto.png', 'x', 'não é aceito'],
  ['vazio.txt', '  ', 'Não há texto'],
  ['quebrado.docx', 'isto não é um docx', 'Não foi possível abrir'],
])('explica o problema em %s', async (nome, conteudo, mensagem) => {
  await expect(lerArquivo(new File([conteudo], nome))).rejects.toThrow(mensagem)
})

test('recusa arquivo grande demais', async () => {
  await expect(lerArquivo(new File([new Uint8Array(10 * 1024 * 1024 + 1)], 'a.pdf'))).rejects.toThrow('10 MB')
})
