package com.amay.expenseflow.repository;

import com.amay.expenseflow.entity.Expense;
import com.amay.expenseflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Get all expenses for logged-in user
    List<Expense> findByUser(User user);

    // Get specific expense belonging to logged-in user
    Optional<Expense> findByIdAndUser(Long id, User user);

    // Get recent 5 expenses
    List<Expense> findTop5ByUserOrderByIdDesc(User user);

    // Get expenses between two dates
    List<Expense> findByUserAndExpenseDateBetween(
            User user,
            LocalDate startDate,
            LocalDate endDate
    );

    // Get total expenses for user
    @Query("""
            SELECT COALESCE(SUM(e.amount), 0)
            FROM Expense e
            WHERE e.user = :user
            """)
    Double getTotalExpense(@Param("user") User user);

    // Get total expense for a category in a specific month and year
    @Query("""
            SELECT COALESCE(SUM(e.amount), 0)
            FROM Expense e
            WHERE e.user = :user
            AND e.category = :category
            AND MONTH(e.expenseDate) = :month
            AND YEAR(e.expenseDate) = :year
            """)
    Double getTotalExpenseForCategoryAndMonth(
            @Param("user") User user,
            @Param("category") String category,
            @Param("month") Integer month,
            @Param("year") Integer year
    );
}