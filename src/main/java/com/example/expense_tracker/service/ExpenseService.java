package com.example.expense_tracker.service;
import com.example.expense_tracker.model.Expense;
import com.example.expense_tracker.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ExpenseService {
    @Autowired
    private ExpenseRepository repo;

    public List<Expense> getAllExpenses() { return repo.findAll(); }
    public void saveExpense(Expense expense) { repo.save(expense); }
    public void deleteExpense(Long id) { repo.deleteById(id); }
    public Expense getExpenseById(Long id) { return repo.findById(id).orElse(null); }
    public List<Expense> getByCategory(String category) { return repo.findByCategory(category); }
}