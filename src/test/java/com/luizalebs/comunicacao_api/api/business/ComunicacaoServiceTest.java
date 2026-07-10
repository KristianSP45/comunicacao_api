package com.luizalebs.comunicacao_api.api.business;

import com.luizalebs.comunicacao_api.api.dto.ComunicacaoInDTO;
import com.luizalebs.comunicacao_api.api.dto.ComunicacaoOutDTO;
import com.luizalebs.comunicacao_api.api.request.ComunicacaoInDTOFixture;
import com.luizalebs.comunicacao_api.api.response.ComunicacaoOutDTOFixture;
import com.luizalebs.comunicacao_api.business.converter.ComunicacaoConverter;
import com.luizalebs.comunicacao_api.business.converter.ComunicacaoConverterMapper;
import com.luizalebs.comunicacao_api.business.service.ComunicacaoService;
import com.luizalebs.comunicacao_api.infraestructure.entities.ComunicacaoEntity;
import com.luizalebs.comunicacao_api.infraestructure.enums.ModoEnvioEnum;
import com.luizalebs.comunicacao_api.infraestructure.enums.StatusEnvioEnum;
import com.luizalebs.comunicacao_api.infraestructure.exceptions.ConflictException;
import com.luizalebs.comunicacao_api.infraestructure.exceptions.IllegalArgumentException;
import com.luizalebs.comunicacao_api.infraestructure.exceptions.ResourceNotFoundException;
import com.luizalebs.comunicacao_api.infraestructure.repositories.ComunicacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ComunicacaoServiceTest {

    @InjectMocks
    private ComunicacaoService comunicacaoService;
    @Mock
    private ComunicacaoRepository comunicacaoRepository;
    @Mock
    private ComunicacaoConverter comunicacaoConverter;
    @Mock
    private ComunicacaoConverterMapper comunicacaoConverterMapper;

    ComunicacaoEntity comunicacaoEntity;
    ComunicacaoInDTO comunicacaoInDTO;
    ComunicacaoOutDTO comunicacaoOutDTO;

    private LocalDateTime dataHora;
    private String email;
    private LocalDateTime dataInicial;
    private LocalDateTime dataFinal;
    private Long id;

    @BeforeEach
    void setUp(){
        dataHora = LocalDateTime.of(2026, 7, 6, 14, 30, 0);
        dataInicial = LocalDateTime.of(2026, 7, 6, 15, 47, 30);
        dataFinal = LocalDateTime.of(2026, 7, 10, 20, 47, 30);
        email =  "luiza@luiza";
        id = 124L;
        comunicacaoEntity = ComunicacaoEntity.builder()
                .dataHoraEnvio(dataHora)
                .nomeDestinatario("Luiza")
                .emailDestinatario("luiza@luiza")
                .telefoneDestinatario("61998236578")
                .mensagem("Mensagem de teste: O Brasil só perdeu porque não ganhou")
                .modoDeEnvio(ModoEnvioEnum.EMAIL)
                .statusEnvio(StatusEnvioEnum.PENDENTE)
                .build();
        comunicacaoInDTO = ComunicacaoInDTOFixture.build(dataHora, "Luiza", "luiza@luiza", "61998236578", "Mensagem de teste: O Brasil só perdeu porque não ganhou", ModoEnvioEnum.EMAIL, StatusEnvioEnum.PENDENTE);
        comunicacaoOutDTO = ComunicacaoOutDTOFixture.build(id, dataHora, "Luiza", "luiza@luiza", "61998236578", "Mensagem de teste: O Brasil só perdeu porque não ganhou", ModoEnvioEnum.EMAIL, StatusEnvioEnum.PENDENTE);
    }

    @Test
    void deveAgendarComunicacaoComSucesso(){
        when(comunicacaoRepository.existsByEmailDestinatario(email)).thenReturn(Boolean.FALSE);
        when(comunicacaoConverterMapper.paraEntity(comunicacaoInDTO)).thenReturn(comunicacaoEntity);
        when(comunicacaoRepository.save(comunicacaoEntity)).thenReturn(comunicacaoEntity);
        when(comunicacaoConverterMapper.paraDTO(comunicacaoEntity)).thenReturn(comunicacaoOutDTO);

        ComunicacaoOutDTO dto = comunicacaoService.agendarComunicacao(comunicacaoInDTO);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(comunicacaoOutDTO);
        //O resultado retornado deve ser igual ao esperado.

        verify(comunicacaoRepository).existsByEmailDestinatario(email);
        verify(comunicacaoConverterMapper).paraEntity(comunicacaoInDTO);
        verify(comunicacaoRepository).save(comunicacaoEntity);
        verify(comunicacaoConverterMapper).paraDTO(comunicacaoEntity);
        //Agora quero saber se o Service realmente chamou seus colaboradores.

        verifyNoMoreInteractions(comunicacaoRepository,comunicacaoConverterMapper);
        //Você chamou somente esses métodos?
    }

    @Test
    void naoDeveAgendarComunicacaoComSucessoCasoDTONull(){
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> comunicacaoService.agendarComunicacao(null));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Dados da comunicação não podem ser nulos"));
        verifyNoInteractions(comunicacaoRepository,comunicacaoConverterMapper);
    }

    @Test
    void naoDeveAgendarComunicacaoComSucessoCasoAgendamentoCadastrado(){
        when(comunicacaoRepository.existsByEmailDestinatario(email)).thenReturn(Boolean.TRUE);

        ConflictException e = assertThrows(ConflictException.class, () -> comunicacaoService.agendarComunicacao(comunicacaoInDTO));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Agendamento já cadastrado"));
        verify(comunicacaoRepository).existsByEmailDestinatario(email);
        verifyNoMoreInteractions(comunicacaoRepository);
    }

    @Test
    void deveBuscarStatusComunicacaoComSucesso(){
        when(comunicacaoRepository.findByEmailDestinatario(email)).thenReturn(comunicacaoEntity);
        when(comunicacaoConverterMapper.paraDTO(comunicacaoEntity)).thenReturn(comunicacaoOutDTO);

        ComunicacaoOutDTO dto = comunicacaoService.buscarStatusComunicacao(email);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(comunicacaoOutDTO);
        verify(comunicacaoRepository).findByEmailDestinatario(email);
        verify(comunicacaoConverterMapper).paraDTO(comunicacaoEntity);
        verifyNoMoreInteractions(comunicacaoRepository,comunicacaoConverterMapper);

    }

    @Test
    void naoDeveBuscarStatusComunicacaoComSucessoCasoEmailDestinatarioNull(){
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> comunicacaoService.buscarStatusComunicacao(null));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Dados da comunicação não podem ser nulos"));
        verifyNoInteractions(comunicacaoRepository,comunicacaoConverterMapper);
    }

    @Test
    void deveGerarExcecaoCasoOcorraErroAoBuscarStatusComunicacao(){
        when(comunicacaoRepository.findByEmailDestinatario(email)).thenReturn(null);

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () -> comunicacaoService.buscarStatusComunicacao(email));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Agendamento não cadastrado"));
        verify(comunicacaoRepository).findByEmailDestinatario(email);
        verifyNoInteractions(comunicacaoConverterMapper);
        verifyNoMoreInteractions(comunicacaoRepository);
    }

    @Test
    void devebuscaComunicacaoPorPeriodoComSucesso(){
        when(comunicacaoRepository.findByDataHoraEnvioBetweenAndStatusEnvio(dataInicial, dataFinal, StatusEnvioEnum.PENDENTE)).thenReturn(comunicacaoEntity);
        when(comunicacaoConverterMapper.paraDTO(comunicacaoEntity)).thenReturn(comunicacaoOutDTO);

        ComunicacaoOutDTO dto = comunicacaoService.buscaComunicacaoPorPeriodo(dataInicial, dataFinal);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(comunicacaoOutDTO);
        verify(comunicacaoRepository).findByDataHoraEnvioBetweenAndStatusEnvio(dataInicial, dataFinal, StatusEnvioEnum.PENDENTE);
        verify(comunicacaoConverterMapper).paraDTO(comunicacaoEntity);
        verifyNoMoreInteractions(comunicacaoRepository,comunicacaoConverterMapper);
    }

    @Test
    void deveGerarExcecaoCasoOcorraErroAobuscaComunicacaoPorPeriodo(){
        when(comunicacaoRepository.findByDataHoraEnvioBetweenAndStatusEnvio(dataInicial, dataFinal, StatusEnvioEnum.PENDENTE)).thenReturn(null);

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () -> comunicacaoService.buscaComunicacaoPorPeriodo(dataInicial, dataFinal));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Agendamento não encontrado para o período informado"));
        verify(comunicacaoRepository).findByDataHoraEnvioBetweenAndStatusEnvio(dataInicial, dataFinal, StatusEnvioEnum.PENDENTE);
        verifyNoInteractions(comunicacaoConverterMapper);
        verifyNoMoreInteractions(comunicacaoRepository);
    }

    @Test
    void naoDeveBuscaComunicacaoPorPeriodoCasoDataInicialNull(){
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> comunicacaoService.buscaComunicacaoPorPeriodo(null, dataFinal));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("As datas não podem ser nulas"));
        verifyNoInteractions(comunicacaoRepository, comunicacaoConverterMapper);

    }

    @Test
    void naoDeveBuscaComunicacaoPorPeriodoCasoDataFinalNull(){
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> comunicacaoService.buscaComunicacaoPorPeriodo(dataInicial, null));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("As datas não podem ser nulas"));
        verifyNoInteractions(comunicacaoRepository, comunicacaoConverterMapper);

    }

    @Test
    void naoDeveBuscaComunicacaoPorPeriodoCasoDataInicialPassarDataFinalNull(){
        LocalDateTime inicio = LocalDateTime.of(2026, 7, 10, 10, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 7, 9, 10, 0);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> comunicacaoService.buscaComunicacaoPorPeriodo(inicio, fim));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("A data inicial não pode ser maior que a data final"));
        verifyNoInteractions(comunicacaoRepository, comunicacaoConverterMapper);

    }

    @Test
    void deveAlterarStatusComunicacaoParaCanceladoComSucesso(){
        when(comunicacaoRepository.findByEmailDestinatario(email)).thenReturn(comunicacaoEntity);
        when(comunicacaoRepository.save(comunicacaoEntity)).thenReturn(comunicacaoEntity);
        when(comunicacaoConverterMapper.paraDTO(comunicacaoEntity)).thenReturn(comunicacaoOutDTO);

        ComunicacaoOutDTO dto = comunicacaoService.alterarStatusComunicacaoParaCancelado(email);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(comunicacaoOutDTO);
        verify(comunicacaoRepository).findByEmailDestinatario(email);
        verify(comunicacaoRepository).save(comunicacaoEntity);
        verify(comunicacaoConverterMapper).paraDTO(comunicacaoEntity);
        verifyNoMoreInteractions(comunicacaoRepository,comunicacaoConverterMapper);
    }

    @Test
    void deveGerarExcecaoCasoOcorraErroAoAlterarStatusComunicacaoParaCancelado(){
        when(comunicacaoRepository.findByEmailDestinatario(email)).thenReturn(null);

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () -> comunicacaoService.alterarStatusComunicacaoParaCancelado(email));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Agendamento não cadastrado"));
        verify(comunicacaoRepository).findByEmailDestinatario(email);
        verifyNoInteractions(comunicacaoConverterMapper);
        verifyNoMoreInteractions(comunicacaoRepository);
    }

    @Test
    void naoDeveAlterarStatusComunicacaoParaCanceladoCasoStatusEnvioEnumJaCancelado(){
        comunicacaoEntity.setStatusEnvio(StatusEnvioEnum.CANCELADO);
        when(comunicacaoRepository.findByEmailDestinatario(email)).thenReturn(comunicacaoEntity);

        ConflictException e = assertThrows(ConflictException.class, () -> comunicacaoService.alterarStatusComunicacaoParaCancelado(email));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Agendamento já está cancelado"));
        verify(comunicacaoRepository).findByEmailDestinatario(email);
        verifyNoInteractions(comunicacaoConverterMapper);
        verifyNoMoreInteractions(comunicacaoRepository);
    }

    @Test
    void deveAlterarStatusNotificadoComSucesso(){
        when(comunicacaoRepository.findById(id)).thenReturn(Optional.of(comunicacaoEntity));
        when(comunicacaoRepository.save(comunicacaoEntity)).thenReturn(comunicacaoEntity);
        when(comunicacaoConverterMapper.paraDTO(comunicacaoEntity)).thenReturn(comunicacaoOutDTO);

        ComunicacaoOutDTO dto = comunicacaoService.alterarStatusNotificado(id, StatusEnvioEnum.ENVIADO);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(comunicacaoOutDTO);
        verify(comunicacaoRepository).findById(id);
        verify(comunicacaoRepository).save(comunicacaoEntity);
        verify(comunicacaoConverterMapper).paraDTO(comunicacaoEntity);
        verifyNoMoreInteractions(comunicacaoRepository, comunicacaoConverterMapper);
    }

    @Test
    void deveGerarExcecaoCasoOcorraErroAoalterarStatusNotificado(){
        comunicacaoEntity.setId(id);
        when(comunicacaoRepository.findById(id)).thenReturn(Optional.empty());

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () -> comunicacaoService.alterarStatusNotificado(id, StatusEnvioEnum.ENVIADO));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Agendamento não encontrado"+id));
        verify(comunicacaoRepository).findById(id);
        verifyNoInteractions(comunicacaoConverterMapper);
        verifyNoMoreInteractions(comunicacaoRepository);

    }

    @Test
    void naoDeveAlterarStatusNotificadoComSucesso(){
        comunicacaoEntity.setStatusEnvio(StatusEnvioEnum.ENVIADO);
        when(comunicacaoRepository.findById(id)).thenReturn(Optional.of(comunicacaoEntity));

        ConflictException e = assertThrows(ConflictException.class, () -> comunicacaoService.alterarStatusNotificado(id, StatusEnvioEnum.ENVIADO));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Agendamento já está com esse status"));
        verify(comunicacaoRepository).findById(id);
        verifyNoInteractions(comunicacaoConverterMapper);
        verifyNoMoreInteractions(comunicacaoRepository);
    }

}
/*  @InjectMocks é a classe que contém a regra que eu quero testar.
    @Mock são as ferramentas que ela usa.
    DTO e Entity são apenas os objetos que entram e saem da regra.

    verifyNoInteractions: usado quando nenhum mock deve ser chamado durante o teste.
    verifyNoMoreInteractions: usado quando algumas chamadas são esperadas, mas nenhuma chamada extra deve acontecer.*/

