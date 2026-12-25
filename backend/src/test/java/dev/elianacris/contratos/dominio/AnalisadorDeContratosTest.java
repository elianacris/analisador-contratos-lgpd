package dev.elianacris.contratos.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.elianacris.contratos.web.AnaliseConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AnalisadorDeContratosTest {

    private static final String INTRODUCAO =
            "CONTRATO DE PRESTAÇÃO DE SERVIÇOS entre as empresas fictícias Alfa Ltda. e Beta Ltda., para serviços de consultoria.\n\n";

    private final AnalisadorDeContratos analisador = new AnaliseConfig().analisadorDeContratos();

    @ParameterizedTest(name = "{0}: {1} verdes, {2} amarelos, {3} vermelhos")
    @CsvSource({"protegido, 5, 0, 0", "com-lacunas, 0, 5, 0", "arriscado, 0, 0, 5"})
    void analisaOsContratosDeExemplo(String arquivo, int verdes, int amarelos, int vermelhos) throws IOException {
        Analise analise = analisador.analisar(Files.readString(Path.of("..", "exemplos", arquivo + ".txt")));

        assertEquals(List.of(verdes, amarelos, vermelhos),
                List.of(analise.verdes(), analise.amarelos(), analise.vermelhos()), () -> analise.achados().toString());
        assertEquals(List.of(Ponto.values()), analise.achados().stream().map(Achado::ponto).toList());
    }

    @ParameterizedTest(name = "{0} {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "FINALIDADE | VERDE | É vedado usar os dados pessoais para quaisquer finalidades diversas, que serão tratados exclusivamente para emitir notas.",
            "FINALIDADE | VERMELHO | A Beta poderá usar os dados pessoais para outros fins que julgar convenientes.",
            "FINALIDADE | AMARELO | A Beta terá acesso a dados pessoais dos clientes.",
            "PRAZO | VERDE | Os dados pessoais serão mantidos por 5 (cinco) anos.",
            "PRAZO | VERDE | A Beta não poderá armazenar dados pessoais por prazo indeterminado e deverá eliminar tudo ao final do contrato.",
            "PRAZO | VERMELHO | Os dados pessoais serão usados exclusivamente para cobrança.",
            "PRAZO | VERMELHO | Os dados\u00a0pessoais ficam armazenados por prazo\u00a0indeterminado.",
            "COMPARTILHAMENTO | VERDE | A Beta não compartilhará os dados pessoais com terceiros.",
            "COMPARTILHAMENTO | VERMELHO | Não será necessária autorização para compartilhar os dados pessoais com terceiros.",
            "COMPARTILHAMENTO | VERMELHO | O cliente não poderá se opor ao compartilhamento dos dados pessoais.",
            "DIREITOS | AMARELO | O titular pode pedir acesso, correção e portabilidade.",
            "DIREITOS | VERDE | O titular pode exercer os direitos do art. 18 pelo e-mail dpo@beta.example.",
            "RESPONSABILIDADE | AMARELO | A Beta é responsável pela segurança dos dados pessoais.",
            "RESPONSABILIDADE | VERMELHO | A Beta não se responsabiliza por vazamentos.",
            "RESPONSABILIDADE | VERDE | O uso indevido de dados pessoais gera multa de R$ 5.000,00."
    })
    void avaliaCadaPonto(Ponto ponto, Situacao esperada, String clausula) {
        assertEquals(esperada, achado(INTRODUCAO + clausula, ponto).situacao());
    }

    @Test
    @DisplayName("Sem nada sobre dados, os cinco pontos ficam vermelhos e sem trechos")
    void contratoSemClausulaDeDados() {
        Analise analise = analisador.analisar(INTRODUCAO + "O pagamento será feito no quinto dia útil do mês.");

        assertEquals(5, analise.vermelhos());
        assertTrue(analise.achados().stream().allMatch(achado -> achado.trechos().isEmpty()));
    }

    @Test
    @DisplayName("Os trechos apontam para a posição certa no texto original, com acentos")
    void trechosApontamParaOTextoOriginal() {
        String texto = INTRODUCAO + "Será permitida a cessão: os dados pessoais poderão ser cedidos livremente. Fim.";

        for (Trecho trecho : achado(texto, Ponto.COMPARTILHAMENTO).trechos()) {
            assertEquals(trecho.texto(), texto.substring(trecho.inicio(), trecho.fim()));
            assertTrue(trecho.texto().endsWith("cedidos livremente."));
        }
    }

    @Test
    @DisplayName("Quebra de linha no meio da frase, comum em texto de PDF, não atrapalha")
    void aceitaTextoCopiadoDePdf() {
        String texto = INTRODUCAO + "Os dados\npessoais serão armazenados por\nprazo indeterminado.";

        assertEquals(Situacao.VERMELHO, achado(texto, Ponto.PRAZO).situacao());
    }

    @Test
    void recusaTextoCurtoVazioOuLongoDemais() {
        assertThrows(ContratoInvalidoException.class, () -> analisador.analisar(null));
        assertThrows(ContratoInvalidoException.class, () -> analisador.analisar("contrato"));
        assertThrows(ContratoInvalidoException.class, () -> analisador.analisar("a".repeat(Contrato.TAMANHO_MAXIMO + 1)));
    }

    private Achado achado(String texto, Ponto ponto) {
        return analisador.analisar(texto).achados().get(ponto.ordinal());
    }
}
