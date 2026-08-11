package com.amay.expenseflow.repository;

import com.amay.expenseflow.entity.Budget;
import com.amay.expenseflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    // Get all budgets belonging to the logged-in user
    List<Budget> findByUser(User user);

    // Get a specific budget belonging to the logged-in user
    Optional<Budget> findByIdAndUser(Long id, User user);

    // Get total budget for a specific month and year
    @Query("""
            SELECT COALESCE(SUM(b.amount), 0)
            FROM Budget b
            WHERE b.user = :user
            AND b.month = :month
            AND b.year = :year
            """)
    Double getTotalBudgetForMonth(
            @Param("user") User user,
            @Param("month") String month,
            @Param("year") Integer year
    );
    boolean existsByUserAndCategoryAndMonthAndYear(
            User user,
            String category,
            String month,
            Integer year
    );
}