package com.learning.crudapi.order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Eagerly fetch line items to avoid lazy-loading issues after the transaction closes.
    @EntityGraph(attributePaths = "items")
    Optional<Order> findWithItemsById(Long id);

    // --- Two-step pagination to avoid the N+1 problem on list endpoints ---
    // Step 1 pages over IDs only (cheap, correct pagination). Step 2 fetches the
    // full graph for that page in a single query. We never fetch a collection and
    // paginate in the same query, which would force Hibernate to paginate in memory.

    @Query("select o.id from Order o")
    Page<Long> findAllOrderIds(Pageable pageable);

    @Query("select o.id from Order o where o.user.id = :userId")
    Page<Long> findOrderIdsByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("select distinct o from Order o "
            + "left join fetch o.items "
            + "join fetch o.user "
            + "where o.id in :ids")
    List<Order> findWithItemsAndUserByIdIn(@Param("ids") List<Long> ids);
}
