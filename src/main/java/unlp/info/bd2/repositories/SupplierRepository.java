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

        // @Aggregation(pipeline = {
        // "{$lookup: {from: 'service', localField: 'services', foreignField: '_id', as:
        // 'services'}}",
        // "{$unwind: '$services'}",
        // // join con itemServiceList
        // "{$lookup: {from: 'itemService', localField: 'services.itemServiceList',
        // foreignField: '_id', as: 'items'}}",
        // "{$unwind: '$items'}",
        // "{$group: {_id: $id, total: {$sum: 1}} }",
        // "{$sort: {total: -1}}"
        // })

        @Query("SELECT s FROM Supplier s JOIN s.services se JOIN se.itemServiceList its GROUP BY s.id ORDER BY COUNT(its) DESC")
        List<Supplier> getTopNSuppliersInPurchases(Pageable pageable);

        // @Aggregation(pipeline = {
        // "{$lookup: {from: 'service', localField: 'services', foreignField: '_id', as:
        // 'services'}}",
        // "{$unwind: '$services'}",
        // // join con itemServiceList
        // "{$lookup: {from: 'itemService', localField: 'services.itemServiceList',
        // foreignField: '_id', as: 'items'}}",
        // "{$unwind: '$items'}",
        // "{$group: {_id: $id, total: {$sum: '$items.quantity'}} }",
        // "{$sort: {total: -1}}"
        // })
        @Query("SELECT s FROM Supplier s JOIN s.services se JOIN se.itemServiceList i GROUP BY s.id ORDER BY SUM(i.quantity) DESC")
        List<Supplier> getTopNSuppliersItemsSold(Pageable pageable);

        // List<Supplier> findByOrderByServices_ItemServiceList_quantityDesc(Pageable
        // pageable);

        @Aggregation(pipeline = {
                        "{$project: {maxServices: {$size: '$services'}}}",
                        "{$group: {_id: null, maxServices: {$max: '$maxServices'}}}"
        })
        Long getMaxServicesOfSupplier();

        Supplier findSupplierByAuthorizationNumber(String authorizationNumber);
}