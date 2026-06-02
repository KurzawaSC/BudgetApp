package pk.ni.pasir_kurzawski_kacper.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import pk.ni.pasir_kurzawski_kacper.dto.DebtDTO;
import pk.ni.pasir_kurzawski_kacper.model.Debt;
import pk.ni.pasir_kurzawski_kacper.model.User;
import pk.ni.pasir_kurzawski_kacper.service.DebtService;
import pk.ni.pasir_kurzawski_kacper.service.TransactionService;

import java.util.List;

@Controller
public class DebtGraphQLController {
    private final DebtService debtService;
    private final TransactionService transactionService;

    public DebtGraphQLController(DebtService debtService, TransactionService transactionService) {
        this.debtService = debtService;
        this.transactionService = transactionService;
    }

    @QueryMapping
    public List<Debt> groupDebts(@Argument Long groupId) {
        return debtService.getGroupDebts(groupId);
    }

    @MutationMapping
    public Debt createDebt(@Valid @Argument DebtDTO debtDTO) {
        return debtService.createDebt(debtDTO);
    }

    @MutationMapping
    public Boolean deleteDebt(@Argument Long debtId) {
        User currentUser = transactionService.getCurrentUser();
        debtService.deleteDebt(debtId, currentUser);
        return true;
    }

    @MutationMapping
    public Debt markDebtAsPaid(@Argument Long debtId) {
        // Możesz użyć jednej z przygotowanych metod w serwisie, np:
        return debtService.markDebtAsPaid(debtId);
    }

    @MutationMapping
    public Debt confirmDebtPayment(@Argument Long debtId) {
        return debtService.confirmDebtPayment(debtId);
    }
}