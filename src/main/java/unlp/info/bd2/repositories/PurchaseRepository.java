package unlp.info.bd2.repositories;

import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.User;

@Repository
public interface PurchaseRepository extends CrudRepository<Purchase, Long> {

    List<Purchase> findAllPurchaseByUser_Username(String userUsername);

    // @Query("FROM Purchase p WHERE size(p.itemServiceList) > 0 ORDER BY
    // p.totalPrice DESC")
    List<Purchase> findTop10ByItemServiceListIsNotEmptyOrderByTotalPriceDesc(Pageable pageable);

    // @Query("FROM Purchase p JOIN p.itemServiceList its JOIN its.service s WHERE s
    // = :service")
    // List<Purchase> getPurchaseWithService(@Param("service") Service service);
    List<Purchase> findByItemServiceList_Service(Service service);

    Long countByDateBetween(Date start, Date end);

    Purchase findByCode(String code);

}
