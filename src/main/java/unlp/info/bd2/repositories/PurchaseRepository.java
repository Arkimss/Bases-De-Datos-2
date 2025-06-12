package unlp.info.bd2.repositories;

import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Service;

@Repository
public interface PurchaseRepository extends MongoRepository<Purchase, ObjectId> {

        @Aggregation(pipeline = {
                        "{ $lookup: { " +
                                        "from: 'users', " +
                                        "localField: 'user.$id', " +
                                        "foreignField: '_id', " +
                                        "as: 'userPurchases' " +
                                        "} }",
                        "{ $match: { 'userPurchases.username': ?0 } }"
        })
        List<Purchase> findAllPurchaseByUserUsername(String userUsername);


        List<Purchase> findTop10ByItemServiceListIsNotEmptyOrderByTotalPriceDesc(Pageable pageable);


        List<Purchase> findByItemServiceListService(Service service);


        Long countByDateBetween(Date start, Date end);

        Purchase findByCode(String code);

        int countByDateAndRouteId(Date date, ObjectId routeId);


}
