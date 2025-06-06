package unlp.info.bd2.repositories;

import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Service;

@Repository
public interface PurchaseRepository extends MongoRepository<Purchase, ObjectId> {

    List<Purchase> findAllPurchaseByUserUsername(String userUsername);

    List<Purchase> findTop10ByItemServiceListIsNotEmptyOrderByTotalPriceDesc(Pageable pageable);

    List<Purchase> findByItemServiceListService(Service service);

    // Obtiene y retorna la cantidad de compras registradas entre dos fechas.
    Long countByDateBetween(Date start, Date end);

    Purchase findByCode(String code);

    int  countByDateAndRouteId(Date date, ObjectId routeId);

}
