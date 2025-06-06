package unlp.info.bd2.repositories;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.MongoRepository;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.TourGuideUser;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.mongodb.repository.Query;


@Repository
public interface TourGuideUserRepository extends MongoRepository<TourGuideUser, ObjectId> {

    @Query("select distinct t from Review re join re.purchase p join p.route r join r.tourGuideList t where re.rating = 1")
    List<TourGuideUser> findByRating1();

    TourGuideUser findByUsername(String username);

}
