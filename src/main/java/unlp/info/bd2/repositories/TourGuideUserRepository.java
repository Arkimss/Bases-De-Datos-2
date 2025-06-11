package unlp.info.bd2.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Route;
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
            "{ $lookup: { from: 'route', localField: 'routes', foreignField: 'routes.$id', as: 'routesInfo' } }",
            "{ $unwind: '$routesInfo' }",

            // 2. Unir las compras relacionadas a esas rutas
            "{ $lookup: { from: 'purchase', localField: 'routesInfo._id', foreignField: 'route.$id', as: 'purchases' } }",
            "{ $unwind: '$purchases' }",

            // 3. Filtrar solo compras cuya review (embebida) tenga rating = 1
            "{ $match: { 'purchases.review.rating': 1 } }",

            // 4. Agrupar para evitar duplicados y presentar la información en el formato
            // solicitado
            "{ $group: { _id: '$purchases.review.rating', tourGuideUsers: { $addToSet: { _id: '$_id', name: '$name', username: '$username', email: '$email', education: '$education' } } } }",
            "{ $unwind: '$tourGuideUsers' }",
            "{ $replaceRoot: { newRoot: '$tourGuideUsers' } }",
            // "{ $replaceRoot: { newRoot: '$$ROOT' } }",
    })

    List<TourGuideUser> findByRating1();

    // @Aggregation(pipeline = {
    // "{ $lookup: { from: 'purchase', localField: '_id', foreignField: 'route.$id',
    // as: 'purchases' } }",
    // "{ $unwind: '$purchases' }",
    // "{ $match: { 'purchases.review.rating': { $exists: true } } }",
    // "{ $addFields: { rating: '$purchases.review.rating' } }",
    // "{ $sort: { rating: 1 } }",
    // "{ $group: { _id: '$rating', routes: { $addToSet: { _id: '$_id', name:
    // '$name', price: '$price', totalKm: '$totalKm', maxNumberUsers:
    // '$maxNumberUsers', stops: '$stops', driverList: '$driverList', tourGuideList:
    // '$tourGuideList' } } } }",
    // "{ $sort: { _id: 1 } }",
    // "{ $limit: 1 }",
    // "{ $unwind: '$routes' }",
    // "{ $replaceRoot: { newRoot: '$routes' } }"
    // })
    // List<Route> getRoutesWithMinRating();

    TourGuideUser findByUsername(String username);

}
