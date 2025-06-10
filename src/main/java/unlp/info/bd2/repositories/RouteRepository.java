package unlp.info.bd2.repositories;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;

@Repository
public interface RouteRepository extends MongoRepository<Route, ObjectId> {

        public List<Route> findByPriceLessThan(float price);

        /*
         * @Query("SELECT r FROM Route r WHERE r NOT IN (SELECT p.route FROM Purchase p)"
         * )
         * public List<Route> getRoutsNotSell();
         */

        @Aggregation(pipeline = {
                        "{ $lookup: { from: 'purchase', localField: '_id', foreignField: 'route.$id', as: 'purchases' } }",
                        "{ $match: { purchases: { $size: 0 } } }",
                        "{ $project: { purchases: 0 } }"
        })
        List<Route> getRoutsNotSell();

        /*
         * @Query("SELECT DISTINCT p.route FROM Purchase p WHERE p.review.rating = 1")
         * public List<Route> getRoutesWithMinRating();
         */

        @Aggregation(pipeline = {
                        "{ $lookup: { from: 'purchase', localField: '_id', foreignField: 'route.$id', as: 'purchases' } }",
                        "{ $unwind: '$purchases' }",
                        "{ $match: { 'purchases.review.rating': { $exists: true } } }",
                        "{ $addFields: { rating: '$purchases.review.rating' } }",
                        "{ $sort: { rating: 1 } }",
                        "{ $group: { _id: '$rating', routes: { $addToSet: { _id: '$_id', name: '$name', price: '$price', totalKm: '$totalKm', maxNumberUsers: '$maxNumberUsers', stops: '$stops', driverList: '$driverList', tourGuideList: '$tourGuideList' } } } }",
                        "{ $sort: { _id: 1 } }",
                        "{ $limit: 1 }",
                        "{ $unwind: '$routes' }",
                        "{ $replaceRoot: { newRoot: '$routes' } }"
        })
        List<Route> getRoutesWithMinRating();

        @Query("SELECT COUNT(u) FROM User u JOIN u.purchaseList p JOIN p.route r WHERE r = :route")
        Long findCountOfUsersByRoutes(@Param("route") Route route);

        // Métodos pedidos para el TP3

        public List<Route> findByStops(Stop stop);

        @Query("SELECT r FROM Route r ORDER BY SIZE(r.stops) DESC")
        public List<Route> getTop3RoutesWithMoreStops(Pageable pageable);

        // @Query("SELECT MAX(SIZE(r.stops)) FROM Route r")

        @Aggregation(pipeline = {
                        "{ $project: { maxStops: { $size: '$stops' } } }",
                        "{ $group: { _id: null, maxStops: { $max: '$maxStops' } } }"
        })
        Long getMaxStopOfRoutes();

        @Query("SELECT p.route FROM Purchase p GROUP BY p.route ORDER BY AVG(p.review.rating) DESC")
        public List<Route> getTop3RoutesWithMaxAverageRating(Pageable pageable);

        @Query("SELECT p.route FROM Purchase p GROUP BY p.route ORDER BY COUNT(p.route) DESC")
        public Page<Route> getMostBestSellingRoute(Pageable pageable);

}