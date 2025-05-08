package unlp.info.bd2.repositories;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import unlp.info.bd2.model.*;
import unlp.info.bd2.utils.ToursException;
import org.hibernate.exception.ConstraintViolationException;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceRepository extends CrudRepository<Service, Long> {

    // List<Service> getServiceNoAddedToPurchases();
    // Service getMostDemandedService()

    List<Service> findByItemServiceListEmpty(); // revisar

    // No iria el optional?
    @Query("SELECT s FROM Service s JOIN s.itemServiceList i GROUP BY s ORDER BY SUM(i.quantity) DESC")
    List<Service> findTopByOrderByItemServiceQuantityDesc(Pageable pageable);

    Service findServiceByNameAndSupplierId(String name, Long id);

}
