package unlp.info.bd2.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.TourGuideUser;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TourGuideUserRepository extends MongoRepository<TourGuideUser, ObjectId> {

    // @Query("select distinct t from Review re join re.purchase p join p.route r
    // join r.tourGuideList t where re.rating = 1")
    // List<TourGuideUser> findByRating1();

    @Aggregation(pipeline = {
            // 1. Unir las rutas del TourGuideUser
            "{ $lookup: { from: 'route', localField: 'routes', foreignField: '_id', as: 'routesInfo' } }",
            "{ $unwind: '$routesInfo' }",

            // 2. Unir las compras relacionadas a esas rutas
            "{ $lookup: { from: 'purchase', localField: 'routesInfo._id', foreignField: 'route', as: 'purchases' } }",
            "{ $unwind: '$purchases' }",

            // 3. Filtrar solo compras cuya review (embebida) tenga rating = 1
            "{ $match: { 'purchases.review.rating': 1 } }",

            // 4. Agrupar para evitar duplicados
            "{ $group: { _id: '$_id', name: { $first: '$name' }, username: { $first: '$username' }, email: { $first: '$email' }, education: { $first: '$education' } } }",
            // "{ $replaceRoot: { newRoot: '$$ROOT' } }",
    })

    List<TourGuideUser> findByRating1();

    TourGuideUser findByUsername(String username);

}
