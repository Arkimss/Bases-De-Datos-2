package unlp.info.bd2.repositories;
import org.springframework.data.jpa.repository.Query;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.TourGuideUser;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TourGuideUserRepository extends CrudRepository<TourGuideUser, Long> {

    @Query("select distinct t from Review re join re.purchase p join p.route r join r.tourGuideList t where re.rating = 1")
    List<TourGuideUser> findByRating1();

    TourGuideUser findByUsername(String username);


}
