package com.educash.service;

import com.educash.model.Transaction;
import com.educash.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    // Obtener todas las transacciones
    public List<Transaction> findAll() {
        return repository.findAll();
    }

    // Crear una nueva transacción
    public Transaction create(Transaction transaction) {
        // Si no se especifica la fecha, poner la fecha actual
        if (transaction.getDate() == null) {
    transaction.setDate(OffsetDateTime.now().toInstant());
}
        transaction.setId(null); // asegurarse que la DB genere el id
        return repository.save(transaction);
    }

    // Borrar transacción por id
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
