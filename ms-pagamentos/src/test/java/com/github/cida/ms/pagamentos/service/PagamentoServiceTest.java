package com.github.cida.ms.pagamentos.service;

import com.github.cida.ms.pagamentos.dto.PagamentoDTO;
import com.github.cida.ms.pagamentos.entities.Pagamento;
import com.github.cida.ms.pagamentos.exceptions.ResourceNotFoundException;
import com.github.cida.ms.pagamentos.repository.PagamentoRepository;
import com.github.cida.ms.pagamentos.tests.Factory;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;


@ExtendWith(MockitoExtension.class)
public class PagamentoServiceTest {

    // Cenário: A SUT (classe testada) depende do PagamentoRepository

    @Mock // clona o repo mock para teste
    private PagamentoRepository pagamentoRepository;

    @InjectMocks // instancia o mock e injeta
    private PagamentoService pagamentoService;

    private Long existingId;
    private Long nonExistingId;

    private Pagamento pagamento;

    //////////////////////////////////// Padrão AAA
    // ARRANGE - ACT - ASSERT
    // ARRANGE: PREPARA OS DADOS E MOCKS
    // ACT: EXECUTA O MÉTODO
    // ASSERT: VALIDA OS RESULTADOS, EFEITOS E EXCEÇÕES

    @BeforeEach
    void setUp() {
        existingId = 1L;
        nonExistingId = Long.MAX_VALUE;

        pagamento = Factory.createPagamento();
    }

    @Test
    void deletePagamentoByIdShouldDeleteWhenIdExists() {
        Mockito.when(pagamentoRepository.existsById(existingId)).thenReturn(true);

        pagamentoService.deletePagamentobyId(existingId);

        // verifica se o mock recebeu uma chamada ao metodo
        Mockito.verify(pagamentoRepository).existsById(existingId);

        // verifica se o metodo deleteById do repo foi chamado exatamente 1 vez
        Mockito.verify(pagamentoRepository, Mockito.times(1)).deleteById(existingId);

    }

    @Test
    @DisplayName("deletePagamentoById deveria lançar ResourceNotFoundException quando o Id não existir")
    void deletePagamentoByIdShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
        // Arrange
        Mockito.when(pagamentoRepository.existsById(nonExistingId)).thenReturn(false);

        // Act + Assert
        Assertions.assertThrows(ResourceNotFoundException.class,
                () -> {
                    pagamentoService.deletePagamentobyId(nonExistingId);
                }
        );

        // Verificações (Behavior)
        Mockito.verify(pagamentoRepository).existsById(nonExistingId);

        // never() = equivalente a times(0) -> ele não pode ter sido chamado nenhuma vez
        // anyLong() = matcher coringa: aceita qualquer valor Long/long

        Mockito.verify(pagamentoRepository, Mockito.never()).deleteById(Mockito.anyLong());
    }

    @Test
    void findPagamentoByIdShouldReturnPagamentoDTOWhenIdExists() {
        // Arrange
        Mockito.when(pagamentoRepository.findById(existingId))
                .thenReturn(Optional.of(pagamento));

        // Act
        PagamentoDTO result = pagamentoService.findPagamentoById(existingId);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(pagamento.getId(), result.getId());
        Assertions.assertEquals(pagamento.getValor(), result.getValor());

        Mockito.verify(pagamentoRepository).findById(existingId);
        Mockito.verifyNoMoreInteractions(pagamentoRepository);
    }

    @Test
    @DisplayName("Dado parâmetros válidos e ID nulo" + "quando chamar salvar pagamento" +
            "então deve gerar Id e persistir um pagamento.")
    void givenValidParameterandNullId_whenSave_thenShouldPersistPagamento(){
        // Arrange
        Mockito.when(pagamentoRepository.save(any(Pagamento.class))).thenReturn(pagamento);
        PagamentoDTO inputDTO = new PagamentoDTO(pagamento);

        //Act
        PagamentoDTO result = pagamentoService.savePagamento(inputDTO);

        //Assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals(pagamento.getId(), result.getId());

        //Verify
        Mockito.verify(pagamentoRepository).save(any(Pagamento.class));
        Mockito.verifyNoMoreInteractions(pagamentoRepository);
    }

    @Test
    void updatePagamentoShouldReturnPagamentoDTOWhenIdExists(){
        // Arrange
        Long id = pagamento.getId();
        Mockito.when(pagamentoRepository.getReferenceById(id)).thenReturn(pagamento);
        Mockito.when(pagamentoRepository.save(any(Pagamento.class))).thenReturn(pagamento);

        //Act
        PagamentoDTO result = pagamentoService.updatePagamento(id, new PagamentoDTO(pagamento));

        //Assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals(id, result.getId());
        Assertions.assertEquals(pagamento.getValor(), result.getValor());

        //Verify
        Mockito.verify(pagamentoRepository).getReferenceById(id);
        Mockito.verify(pagamentoRepository).save(Mockito.any(Pagamento.class));
        Mockito.verifyNoMoreInteractions(pagamentoRepository);
    }

    @Test
    void updatePagamentoShouldThrowResourceNotFoundExceptionWhenIdDoesNotExists(){
        Mockito.when(pagamentoRepository.getReferenceById(nonExistingId)).thenThrow(EntityNotFoundException.class);
        PagamentoDTO inputDto = new PagamentoDTO(pagamento);

        Assertions.assertThrows(ResourceNotFoundException.class,
                () -> pagamentoService.updatePagamento(nonExistingId, inputDto)
                );

        Mockito.verify(pagamentoRepository).getReferenceById(nonExistingId);
        Mockito.verify(pagamentoRepository, Mockito.never()).save(Mockito.any(Pagamento.class));
        Mockito.verifyNoMoreInteractions(pagamentoRepository);
    }
}
