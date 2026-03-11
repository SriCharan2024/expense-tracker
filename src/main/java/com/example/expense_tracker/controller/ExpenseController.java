package com.example.expense_tracker.controller;
import com.example.expense_tracker.model.Expense;
import com.example.expense_tracker.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class ExpenseController {
    @Autowired
    private ExpenseService service;

    @GetMapping("/")
    public String home(Model model) {
        List<Expense> expenses = service.getAllExpenses();
        double total = expenses.stream()
            .mapToDouble(e -> e.getAmount() != null ? e.getAmount() : 0).sum();
        model.addAttribute("expenses", expenses);
        model.addAttribute("expense", new Expense());
        model.addAttribute("totalAmount", String.format("%.2f", total));
        return "index";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Expense expense) {
        service.saveExpense(expense);
        return "redirect:/";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteExpense(id);
        return "redirect:/";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Expense expense = service.getExpenseById(id);
        List<Expense> expenses = service.getAllExpenses();
        double total = expenses.stream()
            .mapToDouble(e -> e.getAmount() != null ? e.getAmount() : 0).sum();
        model.addAttribute("expense", expense);
        model.addAttribute("expenses", expenses);
        model.addAttribute("totalAmount", String.format("%.2f", total));
        return "index";
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String category, Model model) {
        List<Expense> expenses;
        if (category != null && !category.equals("All")) {
            expenses = service.getByCategory(category);
        } else {
            expenses = service.getAllExpenses();
        }
        double total = expenses.stream()
            .mapToDouble(e -> e.getAmount() != null ? e.getAmount() : 0).sum();
        model.addAttribute("expenses", expenses);
        model.addAttribute("expense", new Expense());
        model.addAttribute("totalAmount", String.format("%.2f", total));
        model.addAttribute("selectedCategory", category);
        return "index";
    }

    @GetMapping("/charts")
    public String charts(Model model) {
        model.addAttribute("expenses", service.getAllExpenses());
        return "charts";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        List<Expense> expenses = service.getAllExpenses();

        // Total
        double total = expenses.stream()
            .mapToDouble(e -> e.getAmount() != null ? e.getAmount() : 0).sum();
        double highest = expenses.stream()
            .mapToDouble(e -> e.getAmount() != null ? e.getAmount() : 0).max().orElse(0);

        // Category Report
        Map<String, Double> categoryReport = new LinkedHashMap<>();
        Map<String, Long> categoryCount = new LinkedHashMap<>();
        expenses.stream()
            .collect(Collectors.groupingBy(e -> e.getCategory() != null ? e.getCategory() : "Other"))
            .forEach((cat, list) -> {
                categoryReport.put(cat, list.stream().mapToDouble(e -> e.getAmount() != null ? e.getAmount() : 0).sum());
                categoryCount.put(cat, (long) list.size());
            });

        // Monthly Report
        Map<String, Double> monthlyReport = new LinkedHashMap<>();
        Map<String, Long> monthlyCount = new LinkedHashMap<>();
        expenses.stream()
            .filter(e -> e.getDate() != null)
            .collect(Collectors.groupingBy(e -> e.getDate().getYear() + "-" + String.format("%02d", e.getDate().getMonthValue())))
            .entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> {
                monthlyReport.put(entry.getKey(), entry.getValue().stream().mapToDouble(e -> e.getAmount() != null ? e.getAmount() : 0).sum());
                monthlyCount.put(entry.getKey(), (long) entry.getValue().size());
            });

        model.addAttribute("totalAmount", String.format("%.2f", total));
        model.addAttribute("totalCount", expenses.size());
        model.addAttribute("highestAmount", String.format("%.2f", highest));
        model.addAttribute("categoryReport", categoryReport);
        model.addAttribute("categoryCount", categoryCount);
        model.addAttribute("monthlyReport", monthlyReport);
        model.addAttribute("monthlyCount", monthlyCount);
        return "reports";
    }
}