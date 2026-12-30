package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersistTransactionUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private PersistTransactionUseCase useCase;

    @Test
    @DisplayName("Deve criar a transação, salvar no repositório e retornar o output formatado")
    void shouldPersistTransactionAndReturnOutput() {
        // Arrange
        var input = new PersistTransactionInput("Mercado do mês", 15050L, Category.GROCERIES);

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        TransactionOutput output = useCase.execute(input);

        // Assert - verifica o retorno do Use Case
        assertNotNull(output.id());
        assertEquals("Mercado do mês", output.description());
        assertEquals("GROCERIES", output.category());
        assertEquals(15050.0, output.value());

        // Assert - captura o objeto Transaction enviado ao repositório para inspecioná-lo
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository, times(1)).save(captor.capture());

        Transaction savedTransaction = captor.getValue();
        assertNotNull(savedTransaction.getId());
        assertEquals("Mercado do mês", savedTransaction.getDescription());
        assertEquals(15050L, savedTransaction.getAmount());
        assertEquals(Category.GROCERIES, savedTransaction.getCategory());
    }
}