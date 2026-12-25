package dev.elianacris.contratos.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AnaliseControllerTest {

    private final MockMvc api = MockMvcBuilders
            .standaloneSetup(new AnaliseController(new AnaliseConfig().analisadorDeContratos()))
            .build();

    @Test
    void devolveOsCincoPontos() throws Exception {
        String contrato = "Contrato entre empresas. ".repeat(6) + "A Beta nao se responsabiliza por vazamentos.";

        api.perform(post("/api/analises").contentType(MediaType.APPLICATION_JSON).content("{\"texto\":\"" + contrato + "\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"vermelhos\":5")))
                .andExpect(content().string(containsString("\"ponto\":\"RESPONSABILIDADE\"")))
                .andExpect(content().string(containsString("nao se responsabiliza por vazamentos")));
    }

    @Test
    void explicaOErroQuandoOTextoECurto() throws Exception {
        api.perform(post("/api/analises").contentType(MediaType.APPLICATION_JSON).content("{\"texto\":\"oi\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("curto demais")));
    }
}
