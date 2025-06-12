package unlp.info.bd2.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Pageable;
import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import unlp.info.bd2.model.Supplier;

@Repository
public interface SupplierRepository extends MongoRepository<Supplier, ObjectId> {


        @Query("SELECT s FROM Supplier s JOIN s.services se JOIN se.itemServiceList its GROUP BY s.id ORDER BY COUNT(its) DESC")
        List<Supplier> getTopNSuppliersInPurchases(Pageable pageable);


        @Query("SELECT s FROM Supplier s JOIN s.services se JOIN se.itemServiceList i GROUP BY s.id ORDER BY SUM(i.quantity) DESC")
        List<Supplier> getTopNSuppliersItemsSold(Pageable pageable);


        @Aggregation(pipeline = {
                        "{$project: {maxServices: {$size: '$services'}}}",
                        "{$group: {_id: null, maxServices: {$max: '$maxServices'}}}"
        })
        Long getMaxServicesOfSupplier();

        Supplier findSupplierByAuthorizationNumber(String authorizationNumber);
}