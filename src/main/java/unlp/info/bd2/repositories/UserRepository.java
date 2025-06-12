package unlp.info.bd2.repositories;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import unlp.info.bd2.model.User;

@Repository
public interface UserRepository extends MongoRepository<User, ObjectId> {


    @Aggregation(pipeline = {
            "{ $match: { $expr: { $gte: [ { $size: \"$purchaseList\" }, ?0 ] } } }"
    })
    List<User> findUserWithNumberOfPurchases(int number);


    @Aggregation(pipeline = {
            "{ $addFields: { purchaseCount: { $size: \"$purchaseList\" } } }",
            "{ $sort: { purchaseCount: -1 } }",
            "{ $limit: 5 }"
    })
    List<User> findTop5ByOrderByPurchaseList();


    Optional<User> findUserByUsername(String username);

    @Aggregation(pipeline = {
            "{ $lookup: { " +
                    "from: 'purchase', " +
                    "localField: '_id', " +
                    "foreignField: 'user.$id', " +
                    "as: 'userPurchases' " +
                    "} }",
            "{ $match: { 'userPurchases.totalPrice': { $gte: ?0 } } }"
    })
    List<User> findDistinctUsersByTotalPriceGreaterEqual(float totalPrice);
}
