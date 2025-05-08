package unlp.info.bd2.repositories;

import org.springframework.data.domain.Pageable;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import unlp.info.bd2.model.Supplier;

@Repository
public interface SupplierRepository extends CrudRepository<Supplier, Long> {

    @Query("SELECT s FROM Supplier s JOIN s.services se JOIN se.itemServiceList its GROUP BY s.id ORDER BY COUNT(its) DESC")
    List<Supplier> getTopNSuppliersInPurchases(Pageable pageable);
    // List<Supplier> findByOrderByServices_ItemServiceListDesc(Pageable pageable);

    @Query("SELECT s FROM Supplier s JOIN s.services se JOIN se.itemServiceList its GROUP BY s.id ORDER BY SUM(its.quantity) DESC")
    List<Supplier> getTopNSuppliersItemsSold(Pageable pageable);
    // List<Supplier> findByOrderByServices_ItemServiceList_quantityDesc(Pageable
    // pageable);

    @Query("SELECT MAX(SIZE(s.services)) FROM Supplier s")

    Long getMaxServicesOfSupplier();

    Supplier findSupplierByAuthorizationNumber(String authorizationNumber);
}
