const TAMANHO_MAXIMO = 10 * 1024 * 1024

export const FORMATOS = '.pdf,.docx,.txt'

/** Lê o contrato no próprio navegador. O arquivo não é enviado para o servidor. */
export async function lerArquivo(arquivo: File): Promise<string> {
  const extensao = arquivo.name.split('.').pop()?.toLowerCase()
  const leitor = { pdf: lerPdf, docx: lerWord, txt: lerTexto }[extensao ?? '']

  if (!leitor) {
    throw new Error(
      extensao === 'doc'
        ? 'Este é o formato antigo do Word. Salve o arquivo como .docx e anexe de novo.'
        : 'Este formato não é aceito. Anexe um arquivo PDF, Word (.docx) ou TXT.',
    )
  }
  if (arquivo.size > TAMANHO_MAXIMO) {
    throw new Error('O arquivo passa de 10 MB. Anexe um menor ou cole o texto.')
  }

  let texto: string
  try {
    texto = await leitor(arquivo)
  } catch (falha) {
    throw new Error(
      (falha as Error).name === 'PasswordException'
        ? 'Este PDF tem senha. Anexe uma versão sem senha ou cole o texto.'
        : 'Não foi possível abrir o arquivo. Ele pode estar corrompido. Tente outro ou cole o texto.',
    )
  }
  if (!texto.trim()) {
    throw new Error('Não há texto neste arquivo. Se for um documento escaneado, ele é só uma imagem: cole o texto.')
  }
  return texto.replace(/\r\n?/g, '\n').trim()
}

async function lerTexto(arquivo: File) {
  const bytes = await arquivo.arrayBuffer()
  try {
    return new TextDecoder('utf-8', { fatal: true }).decode(bytes)
  } catch {
    return new TextDecoder('windows-1252').decode(bytes)
  }
}

async function lerPdf(arquivo: File) {
  const [pdfjs, { default: worker }] = await Promise.all([
    import('pdfjs-dist'),
    import('pdfjs-dist/build/pdf.worker.min.mjs?url'),
  ])
  pdfjs.GlobalWorkerOptions.workerSrc = worker
  const carga = pdfjs.getDocument({ data: await arquivo.arrayBuffer() })
  try {
    const pdf = await carga.promise
    const paginas: string[] = []
    for (let numero = 1; numero <= pdf.numPages; numero++) {
      const { items } = await (await pdf.getPage(numero)).getTextContent()
      paginas.push(items.map((item) => ('str' in item ? item.str + (item.hasEOL ? '\n' : '') : '')).join(''))
    }
    return paginas.join('\n')
  } finally {
    await carga.destroy()
  }
}

async function lerWord(arquivo: File) {
  const modulo = await import('mammoth')
  const mammoth = 'default' in modulo ? (modulo.default as typeof modulo) : modulo
  const { value } = await mammoth.extractRawText({ arrayBuffer: await arquivo.arrayBuffer() })
  return value
}
