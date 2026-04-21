package org.example.service;

import org.example.model.Transaction;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    private final JdbcTemplate jdbcTemplate;

    public TransactionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(Transaction transaction) {
        jdbcTemplate.update(
                "INSERT INTO TRANSACTION (date, montant_avant, montant_apres, remise_id) VALUES (?, ?, ?, ?)",
                transaction.getDate(),
                transaction.getMontantAvant(),
                transaction.getMontantApres(),
                transaction.getRemiseId()
        );
        System.out.println("Transaction saved.");
    }

    public void update(Long id, double newMontantApres) {
        jdbcTemplate.update(
                "UPDATE TRANSACTION SET montant_apres = ? WHERE id = ?",
                newMontantApres, id
        );
        System.out.println("Transaction updated.");
    }

    public void deleteById(Long id) {
        jdbcTemplate.update(
                "DELETE FROM TRANSACTION WHERE id = ?", id
        );
        System.out.println("Transaction deleted.");
    }

    public java.util.List<Transaction> findAll() {
        return jdbcTemplate.query(
                "SELECT * FROM TRANSACTION",
                (rs, rowNum) -> new Transaction(
                        rs.getLong("id"),
                        rs.getTimestamp("date") != null ? rs.getTimestamp("date").toLocalDateTime() : null,
                        rs.getDouble("montant_avant"),
                        rs.getDouble("montant_apres"),
                        rs.getLong("remise_id")
                )
        );
    }
}