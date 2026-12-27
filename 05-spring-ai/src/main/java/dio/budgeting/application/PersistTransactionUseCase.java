package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
public class PersistTransactionUseCase {
    private final TransactionRepository transactionRepository;

    public PersistTransactionUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public TransactionOutput execute(PersistTransactionInput input) {
        validate(input);

        var transaction = transactionRepository.save(
                new Transaction(input.description().trim(), input.amount(), input.category(), input.type()));

        return TransactionOutput.from(transaction);
    }

    @Tool(name = "persist-transaction", description = "Persiste uma nova transação financeira (receita ou despesa)")
    public String persistTransactionTool(PersistTransactionInput input) {
        try {
            var output = execute(input);
            return "Transação registrada com sucesso: id=%s, descrição='%s', categoria=%s, tipo=%s, valorEmCentavos=%.0f"
                    .formatted(output.id(), output.description(), output.category(), output.type(), output.value());
        } catch (IllegalArgumentException e) {
            return "Erro de validação ao salvar transação: " + e.getMessage();
        }
    }

    private void validate(PersistTransactionInput input) {
        if (input == null) {
            throw new IllegalArgumentException("Os dados da transação são obrigatórios.");
        }
        if (input.description() == null || input.description().isBlank()) {
            throw new IllegalArgumentException("A descrição da transação é obrigatória e não pode estar em branco.");
        }
        if (input.amount() <= 0) {
            throw new IllegalArgumentException("O valor da transação deve ser maior que zero.");
        }
        if (input.category() == null) {
            throw new IllegalArgumentException("A categoria da transação é obrigatória.");
        }
        if (input.type() == null) {
            throw new IllegalArgumentException("O tipo da transação é obrigatório (INCOME para receita ou EXPENSE para despesa).");
        }
    }
}
