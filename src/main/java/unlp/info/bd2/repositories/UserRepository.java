package unlp.info.bd2.repositories;

import java.util.List;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;
import unlp.info.bd2.model.TourGuideUser;
import unlp.info.bd2.utils.ToursException;
import org.hibernate.exception.ConstraintViolationException;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.User;
import java.util.Date;
import unlp.info.bd2.model.Supplier;
import org.springframework.data.repository.CrudRepository;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {
    //List<User> getUsersWithNumberOfPurchases(int number);
    //List<User> getUserSpendingMoreThan(float mount);
    //List<User> getTop5UsersMorePurchases();

//    @Query("FROM User u WHERE size(u.purchaseList) >= :number")
//    List<User> findUserWithNumberOfPurchases(@Param("number") int number);

    List<User> findByPurchaseListGreaterThanEqual(int number);

    List<User> findUserByPurchaseListTotalPriceGreaterThanEqual(float mount);

    @Query("FROM User u ORDER BY size(u.purchaseList) DESC")
    List<User> findTop5UsersMorePurchases(Pageable pageable);

    List<User> findTop5ByPurchaseListIsNotEmpty(Pageable pageable);

    Optional<User> findUserByUsername(String username);


    Optional<User> findUserById(Long id);
}
