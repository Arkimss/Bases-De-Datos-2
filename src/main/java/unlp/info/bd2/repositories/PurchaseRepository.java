package unlp.info.bd2.repositories;

import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Route;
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
                        "{ $match: { 'userPurchases.username': ?0 } }",
                        "{ $unwind: '$userPurchases' }",
                        "{ $replaceRoot: { newRoot: '$$ROOT' } }",
        })
        List<Purchase> findAllPurchaseByUserUsername(String userUsername);

        /*
         * @Aggregation(pipeline = {
         * "{ $lookup: { from: 'users', localField: 'user', foreignField: '_id', as: 'user' } }"
         * ,
         * "{ $unwind: '$user' }",
         * "{ $match: { 'user.username': ?0 } }"
         * })
         * List<Purchase> findAllPurchaseByUserUsername(String username);
         */

        List<Purchase> findTop10ByItemServiceListIsNotEmptyOrderByTotalPriceDesc(Pageable pageable);

        /*
         * @Query("{ 'itemServiceList': { $exists: true, $not: { $size: 0 } }, $orderby: { 'totalPrice': -1 } }"
         * )
         * List<Purchase> findTop10ByItemServiceListIsNotEmptyOrderByTotalPriceDesc();
         */

        List<Purchase> findByItemServiceListService(Service service);

        // Obtiene y retorna la cantidad de compras registradas entre dos fechas.
        Long countByDateBetween(Date start, Date end);

        Purchase findByCode(String code);

        int countByDateAndRouteId(Date date, ObjectId routeId);

        @Aggregation(pipeline = {
                        "{ $match: { 'review.rating': 1 } }",
                        "{ $group: { _id: '$route' } }"
        })
        List<Route> getRoutesWithMinRating();

}
