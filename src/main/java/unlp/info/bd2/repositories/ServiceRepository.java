package unlp.info.bd2.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Pageable;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import unlp.info.bd2.model.*;
import unlp.info.bd2.utils.ToursException;


import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository
public interface ServiceRepository extends MongoRepository<Service, ObjectId> {

    //List<Service> findByItemServiceListEmpty();

    @Query("{ 'itemServiceList' : { $exists: true, $size: 0 } }")
    List<Service> findByItemServiceListEmpty();

    List<Service> findByOrderByItemServiceListDesc(Pageable pageable);

    Service findServiceByNameAndSupplierId(String name, ObjectId id);

}
