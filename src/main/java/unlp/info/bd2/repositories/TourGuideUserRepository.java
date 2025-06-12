package unlp.info.bd2.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import unlp.info.bd2.model.TourGuideUser;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface TourGuideUserRepository extends MongoRepository<TourGuideUser, ObjectId> {

    // @Query("select distinct t from Review re join re.purchase p join p.route r
    // join r.tourGuideList t where re.rating = 1")
    // List<TourGuideUser> findByRating1();

    @Aggregation(pipeline = {
        "{ $match: { { _class: 'driver' } }}"
    })

    List<TourGuideUser> findByRating1();

    TourGuideUser findByUsername(String username);

}
