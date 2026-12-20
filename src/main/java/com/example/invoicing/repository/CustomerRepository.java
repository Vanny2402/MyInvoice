package com.example.invoicing.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.example.invoicing.entity.Customer;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long>{

    @Query(value = """
            WITH customer_activity AS (
                SELECT customer_id, MAX(activity_at) AS last_activity_at
                FROM (
                    SELECT customer_id, created_at AS activity_at FROM sales
                    WHERE customer_id IS NOT NULL
                    UNION ALL
                    SELECT customer_id, payment_date AS activity_at FROM payments
                    WHERE customer_id IS NOT NULL
                    UNION ALL
                    SELECT customer_id, created_at AS activity_at FROM sale_drafts
                    WHERE customer_id IS NOT NULL
                ) activity
                GROUP BY customer_id
            ),
            company_activity AS (
                SELECT LOWER(TRIM(c.company)) AS company_key,
                       MAX(a.last_activity_at) AS last_activity_at
                FROM customers c
                JOIN customer_activity a ON a.customer_id = c.id
                WHERE c.company IS NOT NULL AND TRIM(c.company) <> ''
                GROUP BY LOWER(TRIM(c.company))
            )
            SELECT c.*
            FROM customers c
            LEFT JOIN customer_activity ca ON ca.customer_id = c.id
            LEFT JOIN company_activity coa
                   ON coa.company_key = LOWER(TRIM(c.company))
            ORDER BY
                CASE
                    WHEN c.company IS NULL OR TRIM(c.company) = '' THEN 1
                    ELSE 0
                END,
                coa.last_activity_at DESC NULLS LAST,
                LOWER(TRIM(COALESCE(c.company, ''))) ASC,
                LOWER(TRIM(c.name)) ASC,
                c.id ASC
            """, nativeQuery = true)
    List<Customer> findAllForActivityOrder();
}
