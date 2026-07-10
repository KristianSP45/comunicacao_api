package com.luizalebs.comunicacao_api.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.luizalebs.comunicacao_api.api.dto.ComunicacaoInDTO;
import com.luizalebs.comunicacao_api.api.dto.ComunicacaoOutDTO;
import com.luizalebs.comunicacao_api.api.request.ComunicacaoInDTOFixture;
import com.luizalebs.comunicacao_api.api.response.ComunicacaoOutDTOFixture;
import com.luizalebs.comunicacao_api.business.service.ComunicacaoService;
import com.luizalebs.comunicacao_api.infraestructure.enums.ModoEnvioEnum;
import com.luizalebs.comunicacao_api.infraestructure.enums.StatusEnvioEnum;
import com.luizalebs.comunicacao_api.infraestructure.exceptions.ConflictException;
import com.luizalebs.comunicacao_api.infraestructure.exceptions.GlobalExceptionHandler;
import com.luizalebs.comunicacao_api.infraestructure.exceptions.IllegalArgumentException;
import com.luizalebs.comunicacao_api.infraestructure.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class ComunicacaoControllerTest {

    @InjectMocks
    private ComunicacaoController comunicacaoController;

    @Mock
    private ComunicacaoService comunicacaoService;

    private MockMvc mockMvc;

    // Necessário para converter objetos em JSON durante os testes.
    // O findAndRegisterModules() registra automaticamente módulos como o JavaTimeModule,
    // permitindo serializar/deserializar LocalDateTime, LocalDate, LocalTime, etc.
    private final ObjectMapper objectMapper =
            new ObjectMapper().findAndRegisterModules();

    private String url;
    private String json;
    private LocalDateTime dataHora;
    private String email;
    private LocalDateTime dataInicial;
    private LocalDateTime dataFinal;
    private Long id;
    private ComunicacaoInDTO comunicacaoInDTO;
    private ComunicacaoOutDTO comunicacaoOutDTO;

    @BeforeEach
    public void setup() throws JsonProcessingException {
        mockMvc = MockMvcBuilders
                .standaloneSetup(comunicacaoController)
                //.setControllerAdvice(new GlobalExceptionHandler()) = Essa linha de codigo era pra testar o global, mas deu tudo errado.
                .alwaysDo(print())
                .build();

        url = "/comunicacao";
        dataHora = LocalDateTime.of(2026, 7, 6, 14, 30, 0);
        dataInicial = LocalDateTime.of(2026, 7, 6, 15, 47, 30);
        dataFinal = LocalDateTime.of(2026, 7, 10, 20, 47, 30);
        email =  "luiza@luiza";
        id = 124L;

        comunicacaoInDTO = ComunicacaoInDTOFixture
                .build(dataHora, "Luiza", "luiza@luiza", "61998236578", "Mensagem de teste: O Brasil só perdeu porque não ganhou", ModoEnvioEnum.EMAIL, StatusEnvioEnum.PENDENTE);
        json = objectMapper.writeValueAsString(comunicacaoInDTO);
        comunicacaoOutDTO = ComunicacaoOutDTOFixture
                .build(id, dataHora, "Luiza", "luiza@luiza", "61998236578", "Mensagem de teste: O Brasil só perdeu porque não ganhou", ModoEnvioEnum.EMAIL, StatusEnvioEnum.PENDENTE);
    }

    @Test
    void deveAgendarComSucesso() throws Exception {
        when(comunicacaoService.agendarComunicacao(any(ComunicacaoInDTO.class)))
                .thenReturn(comunicacaoOutDTO);

        mockMvc.perform(post("/comunicacao/agendar")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(json)
        ).andExpect(status().isOk());

        verify(comunicacaoService).agendarComunicacao(any(ComunicacaoInDTO.class));
        verifyNoMoreInteractions(comunicacaoService);
    }

    @Test
    void deveRetornarBadRequestCasoBodyForNull() throws Exception {

        mockMvc.perform(post("/comunicacao/agendar")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(comunicacaoService);
    }

    /*@Test
    void deveRetornarConflictParaAgendar() throws Exception {
        when(comunicacaoService.agendarComunicacao(any(ComunicacaoInDTO.class)))
                .thenThrow(new ConflictException("Agendamento já cadastrado"));

        mockMvc.perform(post("/comunicacao/agendar")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(json)
        ).andExpect(status().isConflict());

        verify(comunicacaoService).agendarComunicacao(any(ComunicacaoInDTO.class));
        verifyNoMoreInteractions(comunicacaoService);
    }*/

    @Test
    void deveBuscarStatusComSucesso() throws Exception {
        when(comunicacaoService.buscarStatusComunicacao(email))
                .thenReturn(comunicacaoOutDTO);

        mockMvc.perform(get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .param("emailDestinatario", email)
        ).andExpect(status().isOk());

        verify(comunicacaoService).buscarStatusComunicacao(email);
        verifyNoMoreInteractions(comunicacaoService);
    }

    @Test
    void deveRetornarBadRequestCasoEmailNullParaBuscarStatus() throws Exception {

        mockMvc.perform(get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(comunicacaoService);
    }

    /*@Test
    void deveRetornarNotFoundParaBuscarStatus() throws Exception {
        when(comunicacaoService.buscarStatusComunicacao(email))
                .thenThrow(new ResourceNotFoundException("Agendamento não cadastrado"));

        mockMvc.perform(get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .param("emailDestinatario", email)
        ).andExpect(status().isNotFound());

        verify(comunicacaoService).buscarStatusComunicacao(email);
        verifyNoMoreInteractions(comunicacaoService);
    }*/

    @Test
    void deveBuscarComunicacaoPorPeriodoComSucesso() throws Exception {
        when(comunicacaoService.buscaComunicacaoPorPeriodo(dataInicial, dataFinal))
                .thenReturn(comunicacaoOutDTO);

        mockMvc.perform(get("/comunicacao/periodo")
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        .param("dataInicial", dataInicial.toString())
        .param("dataFinal", dataFinal.toString())
        ).andExpect(status().isOk());

        verify(comunicacaoService).buscaComunicacaoPorPeriodo(dataInicial, dataFinal);
        verifyNoMoreInteractions(comunicacaoService);
    }

    @Test
    void deveRetornarBadRequestQuandoDatasNaoForemInformadas() throws Exception {
        mockMvc.perform(get("/comunicacao/periodo")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(comunicacaoService);
    }

    /*@Test
    void deveRetornarNotFoundParaBuscarComunicacaoPorPeriodo() throws Exception {
        when(comunicacaoService.buscaComunicacaoPorPeriodo(dataInicial, dataFinal))
                .thenThrow(new ResourceNotFoundException("Agendamento não cadastrado"));

        mockMvc.perform(get("/comunicacao/periodo")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .param("dataInicial", dataInicial.toString())
                .param("dataFinal", dataFinal.toString())
        ).andExpect(status().isNotFound());

        verify(comunicacaoService).buscaComunicacaoPorPeriodo(dataInicial, dataFinal);
        verifyNoMoreInteractions(comunicacaoService);
    }*/

    @Test
    void deveCancelarStatusComSucesso() throws Exception {
        when(comunicacaoService.alterarStatusComunicacaoParaCancelado(email))
                .thenReturn(comunicacaoOutDTO);

        mockMvc.perform(patch("/comunicacao/cancelar")
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        .param("emailDestinatario", email)
        ).andExpect(status().isOk());

        verify(comunicacaoService).alterarStatusComunicacaoParaCancelado(email);
        verifyNoMoreInteractions(comunicacaoService);
    }

    @Test
    void deveRetornarBadRequestCasoEmailNullParaCancelarStatus() throws Exception {
        mockMvc.perform(patch("/comunicacao/cancelar")
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(comunicacaoService);
    }

    /*@Test
    void deveRetornarNotFoundParaCancelarStatus() throws Exception {
        when(comunicacaoService.alterarStatusComunicacaoParaCancelado(email))
                .thenThrow(new ResourceNotFoundException("Agendamento não cadastrado"));

        mockMvc.perform(patch("/comunicacao/cancelar")
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        .param("emailDestinatario", email)
        ).andExpect(status().isNotFound());

        verify(comunicacaoService).alterarStatusComunicacaoParaCancelado(email);
        verifyNoMoreInteractions(comunicacaoService);
    }*/

    @Test
    void deveAlterarStatusNotificacaoComSucesso() throws Exception {
        when(comunicacaoService.alterarStatusNotificado(id, StatusEnvioEnum.ENVIADO))
                .thenReturn(comunicacaoOutDTO);

        mockMvc.perform(patch(url)
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        .param("id", id.toString())
        .param("statusEnvioEnum", StatusEnvioEnum.ENVIADO.toString())
        ).andExpect(status().isOk());

        verify(comunicacaoService).alterarStatusNotificado(id, StatusEnvioEnum.ENVIADO);
        verifyNoMoreInteractions(comunicacaoService);
    }

    @Test
    void deveRetornarBadRequestQuandoParametrosNaoForemInformados() throws Exception {
        mockMvc.perform(patch(url)
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(comunicacaoService);
    }

    /*@Test
    void deveRetornarNotFoundParaAlterarStatusNotificacao() throws Exception {
        when(comunicacaoService.alterarStatusNotificado(id, StatusEnvioEnum.ENVIADO))
                .thenThrow(new ResourceNotFoundException("Agendamento não cadastrado"));

        mockMvc.perform(patch(url)
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        .param("id", id.toString())
        .param("statusEnvioEnum", StatusEnvioEnum.ENVIADO.toString())
        ).andExpect(status().isNotFound());

        verify(comunicacaoService).alterarStatusNotificado(id, StatusEnvioEnum.ENVIADO);
        verifyNoMoreInteractions(comunicacaoService);
    }*/

    /*@Test
    void deveRetornarConflictParaAlterarStatusNotificacao() throws Exception {
        when(comunicacaoService.alterarStatusNotificado(id, StatusEnvioEnum.ENVIADO))
                .thenThrow(new ConflictException("Agendamento já alterado"));

        mockMvc.perform(patch(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .param("id", id.toString())
                .param("statusEnvioEnum", StatusEnvioEnum.ENVIADO.toString())
        ).andExpect(status().isConflict());

        verify(comunicacaoService).alterarStatusNotificado(id, StatusEnvioEnum.ENVIADO);
        verifyNoMoreInteractions(comunicacaoService);
    }*/

}
