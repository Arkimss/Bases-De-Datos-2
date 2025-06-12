package unlp.info.bd2.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import unlp.info.bd2.model.DriverUser;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface DriverUserRepository extends MongoRepository<DriverUser, ObjectId> {

    DriverUser findByUsername(String username);

    
    @Aggregation(pipeline = {
            "{ $match: { _class: 'driver' } }",
            "{ $lookup: { " +
                    "from: 'routes', " +
                    "localField: '_id', " +
                    "foreignField: 'driverList', " +
                    "as: 'routeData' " +
                    "} }",
            "{ $addFields: { routesCount: { $size: $routeData } } }",
            "{ $sort: { routesCount: -1 } }",
            "{ $limit: 1 }",

    })
    List<DriverUser> findWithMoreRoute();

}
