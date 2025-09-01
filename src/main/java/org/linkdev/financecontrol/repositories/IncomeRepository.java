package org.linkdev.financecontrol.repositories;

import org.linkdev.financecontrol.domain.Income;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * JPA Repository for Income entity operations.
 * Provides data access methods for income-related database operations,
 * including user-specific queries, date-based filtering, and complex queries
 * for financial reporting and analysis.
 * Extends JpaRepository to inherit common database operations.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface IncomeRepository extends JpaRepository<Income, Long> {

    /**
     * Finds all income records belonging to a specific user with pagination support.
     *
     * @param userId the ID of the user whose income to retrieve
     * @param pageable pagination information
     * @return Page containing the user's income records
     */
    Page<Income> findByUserId(Long userId, Pageable pageable);

    List<Income> findAllByUserIdOrderByCreationDateDesc(Long userId);

    /**
     * Finds income records for a specific user within a given year and month.
     * Uses custom JPQL query to extract year and month from creation date.
     *
     * @param userId the ID of the user
     * @param year the year to filter by
     * @param month the month to filter by (1-12)
     * @param pageable pagination information
     * @return Page containing income records for the specified month and year
     */
    @Query("""
      SELECT e
        FROM Income e
       WHERE e.user.id = :userId
         AND EXTRACT(YEAR FROM e.creationDate) = :year
         AND EXTRACT(MONTH FROM e.creationDate) = :month
    """)
    Page<Income> findByUserYearAndMonth(
            @Param("userId") Long userId,
            @Param("year")   int year,
            @Param("month")  int month,
            Pageable pageable
    );

    /**
     * Finds income records for a specific user within a given year.
     * Uses custom JPQL query to extract year from creation date.
     *
     * @param userId the ID of the user
     * @param year the year to filter by
     * @param pageable pagination information
     * @return Page containing income records for the specified year
     */
    @Query("""
      SELECT e
        FROM Income e
       WHERE e.user.id = :userId
         AND EXTRACT(YEAR FROM e.creationDate) = :year
    """)
    Page<Income> findByUserYear(
            @Param("userId") Long userId,
            @Param("year")   int year,
            Pageable pageable
    );

    /**
     * Finds all income records for a user within a specific date range.
     * Useful for generating reports for custom time periods.
     * Results are ordered by creation date in descending order.
     *
     * @param userId the ID of the user
     * @param startDate the start of the date range (inclusive)
     * @param endDate the end of the date range (inclusive)
     * @return List of income records within the specified date range
     */
    @Query("""
            SELECT i FROM Income i
            WHERE i.user.id = :userId
            AND i.creationDate BETWEEN :startDate AND :endDate
            ORDER BY i.creationDate DESC
            """)
    List<Income> findByUserIdAndCreationDateBetween(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Finds all income records for a user created after a specific date.
     * Useful for retrieving recent income (e.g., last 30 days).
     * Results are ordered by creation date in descending order.
     *
     * @param userId the ID of the user
     * @param startDate the minimum creation date (inclusive)
     * @param pageable pagination information
     * @return Page containing income records created after the specified date
     */
    @Query("""
            SELECT i FROM Income i
            WHERE i.user.id = :userId
            AND i.creationDate >= :startDate
            ORDER BY i.creationDate DESC
            """)
    Page<Income> findByUserIdAndCreationDateAfter(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            Pageable pageable
    );
}
