package org.example.controller;

import org.example.model.Transaction;
import org.example.service.TransactionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public java.util.List<Transaction> getAllTransactions() {
        return transactionService.findAll();
    }

    @PostMapping
    public String saveTransaction(@RequestBody Transaction transaction) {
        // En cas de null, on met la date actuelle
        if (transaction.getDate() == null) {
            transaction = new Transaction(
                transaction.getId(),
                java.time.LocalDateTime.now(),
                transaction.getMontantAvant(),
                transaction.getMontantApres(),
                transaction.getRemiseId()
            );
        }
        transactionService.save(transaction);
        return "Transaction saved successfully!";
    }

    @PutMapping("/{id}")
    public String updateTransaction(@PathVariable Long id, @RequestParam double newMontantApres) {
        transactionService.update(id, newMontantApres);
        return "Transaction updated successfully!";
    }

    @DeleteMapping("/{id}")
    public String deleteTransaction(@PathVariable Long id) {
        transactionService.deleteById(id);
        return "Transaction deleted successfully!";
    }
}
