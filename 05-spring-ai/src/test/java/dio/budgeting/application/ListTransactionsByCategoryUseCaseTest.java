package dio.budgeting.application;

import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListTransactionsByCategoryUseCaseTest {
    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private ListTransactionsByCategoryUseCase useCase;

    @Test
    @DisplayName("Retornar a lista de transacoes convertidas quando existem registros na categoria")
    void shouldReturnTransactionsWhenCategoryHasRecords() {
        // arr
        var transaction = new Transaction("comprar na farmacia", 8000L, Category.PHARMA);
        when(transactionRepository.findAllByCategory(Category.PHARMA))
                .thenReturn(List.of(transaction));

        //act
        List<TransactionOutput> result = useCase.execute(Category.PHARMA);

        //Assert
        assertEquals(1, result.size());
        assertEquals(transaction.getId().uuid().toString(), result.get(0).id());
        assertEquals("comprar na farmacia", result.get(0).description());
        assertEquals("PHARMA", result.get(0).category());
        assertEquals(8000.0, result.get(0).value());

        verify(transactionRepository, times(1)).findAllByCategory(Category.PHARMA);

    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver transações na categoria")
    void shouldReturnEmptyListWhenCategoryHasNoRecords() {
        // Arrange
        when(transactionRepository.findAllByCategory(Category.AUTO))
                .thenReturn(List.of());
        // Act
        List<TransactionOutput> result = useCase.execute(Category.AUTO);

        // Assert
        assertTrue(result.isEmpty());
        verify(transactionRepository, times(1)).findAllByCategory(Category.AUTO);
    }
}
