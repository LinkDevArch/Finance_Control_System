package org.linkdev.financecontrol.repositories;

import org.linkdev.financecontrol.domain.Expenses;
import org.linkdev.financecontrol.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for Expenses entity operations.
 * Provides data access methods for expense-related database operations,
 * including user-specific queries, date-based filtering, and complex queries
 * for financial reporting and analysis.
 * Extends JpaRepository to inherit common database operations.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface ExpensesRepository extends JpaRepository<Expenses, Long> {

    /**
     * Finds all expenses belonging to a specific user with pagination support.
     *
     * @param userId the ID of the user whose expenses to retrieve
     * @param pageable pagination information
     * @return Page containing the user's expenses
     */
    Page<Expenses> findAllByUserId(Long userId, Pageable pageable);

    List<Expenses> findAllByUserIdOrderByCreationDateDesc(Long userId);

    /**
     * Finds expenses for a specific user within a given year and month.
     * Uses custom JPQL query to extract year and month from creation date.
     * Results are ordered by creation date in descending order.
     *
     * @param userId the ID of the user
     * @param year the year to filter by
     * @param month the month to filter by (1-12)
     * @param pageable pagination information
     * @return Page containing expenses for the specified month and year
     */
    @Query("""
      SELECT e
        FROM Expenses e
       WHERE e.user.id = :userId
         AND EXTRACT(YEAR FROM e.creationDate) = :year
         AND EXTRACT(MONTH FROM e.creationDate) = :month
        ORDER BY e.creationDate DESC
    """)
    Page<Expenses> findByUserYearAndMonth(
            @Param("userId") Long userId,
            @Param("year")   int year,
            @Param("month")  int month,
            Pageable pageable
    );

    /**
     * Finds expenses for a specific user within a given year.
     * Uses custom JPQL query to extract year from creation date.
     *
     * @param userId the ID of the user
     * @param year the year to filter by
     * @param pageable pagination information
     * @return Page containing expenses for the specified year
     */
    @Query("""
      SELECT e
        FROM Expenses e
       WHERE e.user.id = :userId
         AND EXTRACT(YEAR FROM e.creationDate) = :year
    """)
    Page<Expenses> findByUserYear(
            @Param("userId") Long userId,
            @Param("year")   int year,
            Pageable pageable
    );

    /**
     * Finds all expenses for a user within a specific date range.
     * Useful for generating reports for custom time periods.
     * Results are ordered by creation date in descending order.
     *
     * @param userId the ID of the user
     * @param startDate the start of the date range (inclusive)
     * @param endDate the end of the date range (inclusive)
     * @return List of expenses within the specified date range
     */
    @Query("""
            SELECT e FROM Expenses e
            WHERE e.user.id = :userId
            AND e.creationDate BETWEEN :startDate AND :endDate
            ORDER BY e.creationDate DESC
            """)
    List<Expenses> findByUserIdAndCreationDateBetween(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Finds all expenses for a user created after a specific date.
     * Useful for retrieving recent expenses (e.g., last 30 days).
     * Results are ordered by creation date in descending order.
     *
     * @param userId the ID of the user
     * @param startDate the minimum creation date (inclusive)
     * @param pageable pagination information
     * @return Page containing expenses created after the specified date
     */
    @Query("""
            SELECT e FROM Expenses e
            WHERE e.user.id = :userId
            AND e.creationDate >= :startDate
            ORDER BY e.creationDate DESC
            """)
    Page<Expenses> findByUserIdAndCreationDateAfter(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            Pageable pageable
    );

    Long user(User user);
}
