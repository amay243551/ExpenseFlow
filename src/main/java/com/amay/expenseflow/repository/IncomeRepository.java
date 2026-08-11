package com.amay.expenseflow.repository;

import com.amay.expenseflow.dto.IncomeSourceSummaryDTO;
import com.amay.expenseflow.entity.Income;
import com.amay.expenseflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IncomeRepository extends JpaRepository<Income, Long> {

    // Get all income records for a user
    List<Income> findByUser(User user);

    // Find a specific income record belonging to a specific user
    Optional<Income> findByIdAndUser(Long id, User user);

    // Calculate total income of a user
    @Query("""
            SELECT COALESCE(SUM(i.amount), 0)
            FROM Income i
            WHERE i.user = :user
            """)
    Double getTotalIncome(@Param("user") User user);

    // Get income records between two dates
    List<Income> findByUserAndIncomeDateBetween(
            User user,
            LocalDate startDate,
            LocalDate endDate
    );

    // Income analytics by source
    @Query("""
            SELECT new com.amay.expenseflow.dto.IncomeSourceSummaryDTO(
                i.source,
                SUM(i.amount)
            )
            FROM Income i
            WHERE i.user = :user
            GROUP BY i.source
            ORDER BY SUM(i.amount) DESC
            """)
    List<IncomeSourceSummaryDTO> getIncomeSourceSummary(
            @Param("user") User user
    );

    // Monthly income analytics
    @Query("""
            SELECT
                YEAR(i.incomeDate),
                MONTH(i.incomeDate),
                SUM(i.amount)
            FROM Income i
            WHERE i.user = :user
            GROUP BY YEAR(i.incomeDate), MONTH(i.incomeDate)
            ORDER BY YEAR(i.incomeDate), MONTH(i.incomeDate)
            """)
    List<Object[]> getMonthlyIncomeGraph(
            @Param("user") User user
    );
}