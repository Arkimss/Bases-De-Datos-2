package unlp.info.bd2.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import unlp.info.bd2.model.DriverUser;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DriverUserRepository extends MongoRepository<DriverUser, ObjectId> {

    DriverUser findByUsername(String username);

    @Query("SELECT d FROM DriverUser d ORDER BY SIZE(d.routes) DESC")
    List<DriverUser> findWithMoreRoute(Pageable pageable);

}
