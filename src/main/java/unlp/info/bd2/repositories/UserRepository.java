package unlp.info.bd2.repositories;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;
import unlp.info.bd2.model.TourGuideUser;
import unlp.info.bd2.utils.ToursException;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.User;
import java.util.Date;
import unlp.info.bd2.model.Supplier;
import org.springframework.data.repository.CrudRepository;

@Repository
public interface UserRepository extends MongoRepository<User, ObjectId> {
    //List<User> getUsersWithNumberOfPurchases(int number);
    //List<User> getUserSpendingMoreThan(float mount);
    //List<User> getTop5UsersMorePurchases();

//    @Query("FROM User u WHERE size(u.purchaseList) >= :number")
//    List<User> findUserWithNumberOfPurchases(@Param("number") int number);

    @Aggregation(pipeline = {
            "{ $match: { $expr: { $gte: [ { $size: \"$purchaseList\" }, ?0 ] } } }"
    })
    List<User> findUserWithNumberOfPurchases(int number);


//    @Query("from User u order by size(u.purchaseList) desc")
//    List<User> findTop5ByOrderByPurchaseList(Pageable pageable);

    @Aggregation(pipeline = {
            "{ $addFields: { purchaseCount: { $size: \"$purchaseList\" } } }",
            "{ $sort: { purchaseCount: -1 } }",
            "{ $limit: 5 }",
            "{ $project: { purchaseCount: 0 } }"
    })
    List<User> findTop5ByOrderByPurchaseList();


    Optional<User> findUserByUsername(String username);

    List<User> findDistinctByPurchaseList_TotalPriceGreaterThanEqual(float totalPrice);

}
