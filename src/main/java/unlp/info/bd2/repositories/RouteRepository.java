package unlp.info.bd2.repositories;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;

@Repository
public interface RouteRepository extends CrudRepository<Route, Long> {

    public List<Route> findByPriceLessThan(float price);

    public List<Route> findByStops(Stop stop);

    @Query("SELECT MAX(SIZE(r.stops)) FROM Route r")
    Long getMaxStopOfRoutes();

    // Route findFirstByOrderByStopsDesc(); //NO lo uso, probé hacer esto y luego en
    // el service preguntar por el size de la lista

    @Query("SELECT r FROM Route r WHERE r NOT IN (SELECT p.route FROM Purchase p)")
    public List<Route> getRoutsNotSell();

    @Query("SELECT p.route FROM Purchase p GROUP BY p.route ORDER BY AVG(p.review.rating) DESC")
    public List<Route> getTop3RoutesWithMaxAverageRating(Pageable pageable);

    @Query("SELECT DISTINCT p.route FROM Purchase p WHERE p.review.rating = 1")
    public List<Route> getRoutesWithMinRating();

    @Query("SELECT p.route FROM Purchase p GROUP BY p.route ORDER BY COUNT(p.route) DESC")
    public Page<Route> getMostBestSellingRoute(Pageable pageable);

    @Query("SELECT r FROM Route r ORDER BY SIZE(r.stops) DESC")
    public List<Route> getTop3RoutesWithMoreStops(Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u JOIN u.purchaseList p JOIN p.route r WHERE r = :route and p.date = :date")
    Long findCountOfUsersByRoutes(@Param("route") Route route, @Param("date") Date date);

}