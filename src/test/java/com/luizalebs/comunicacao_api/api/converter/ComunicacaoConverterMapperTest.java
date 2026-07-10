package com.luizalebs.comunicacao_api.api.converter;

import com.luizalebs.comunicacao_api.api.dto.ComunicacaoInDTO;
import com.luizalebs.comunicacao_api.api.dto.ComunicacaoOutDTO;
import com.luizalebs.comunicacao_api.api.request.ComunicacaoInDTOFixture;
import com.luizalebs.comunicacao_api.api.response.ComunicacaoOutDTOFixture;
import com.luizalebs.comunicacao_api.business.converter.ComunicacaoConverterMapper;
import com.luizalebs.comunicacao_api.infraestructure.entities.ComunicacaoEntity;
import com.luizalebs.comunicacao_api.infraestructure.enums.ModoEnvioEnum;
import com.luizalebs.comunicacao_api.infraestructure.enums.StatusEnvioEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class ComunicacaoConverterMapperTest {

    private ComunicacaoEntity comunicacaoEntity;
    private ComunicacaoInDTO comunicacaoInDTO;
    private ComunicacaoOutDTO comunicacaoOutDTO;
    private ComunicacaoConverterMapper comunicacaoConverterMapper;

    LocalDateTime dataHora;

    @BeforeEach
    public void setup() {
        comunicacaoConverterMapper = Mappers.getMapper(ComunicacaoConverterMapper.class);
        dataHora = LocalDateTime.of(2026, 7, 6, 14, 30, 0);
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
        comunicacaoOutDTO = ComunicacaoOutDTOFixture.build(124L, dataHora, "Luiza", "luiza@luiza", "61998236578", "Mensagem de teste: O Brasil só perdeu porque não ganhou", ModoEnvioEnum.EMAIL, StatusEnvioEnum.PENDENTE);
    }

    @Test
    void deveConveterParaComunicacaoDTO(){

        comunicacaoEntity.setId(124L);

        ComunicacaoOutDTO dto = comunicacaoConverterMapper.paraDTO(comunicacaoEntity);
        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(comunicacaoOutDTO);
    }

    @Test
    void deveConveterParaComunicacaoEntity(){

        ComunicacaoEntity entity = comunicacaoConverterMapper.paraEntity(comunicacaoInDTO);
        assertThat(entity)
        .usingRecursiveComparison()
                .isEqualTo(comunicacaoEntity);
    }
}
