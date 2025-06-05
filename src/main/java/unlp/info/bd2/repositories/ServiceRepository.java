package unlp.info.bd2.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.mongodb.repository.MongoRepository;
import unlp.info.bd2.model.*;
import unlp.info.bd2.utils.ToursException;
import org.hibernate.exception.ConstraintViolationException;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceRepository extends MongoRepository<Service, ObjectId> {

    List<Service> findByItemServiceListEmpty();

    List<Service> findByOrderByItemServiceListDesc(Pageable pageable);

    Service findServiceByNameAndSupplierId(String name, ObjectId id);

}
