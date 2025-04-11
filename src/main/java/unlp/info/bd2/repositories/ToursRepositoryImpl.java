package unlp.info.bd2.repositories;
import java.util.List;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;
import unlp.info.bd2.model.TourGuideUser;
import unlp.info.bd2.utils.ToursException;

public class ToursRepositoryImpl {

    @Autowired
    private static SessionFactory sessionFactory;

    public ToursRepositoryImpl() {

    }

    public void save(Object object) {
        sessionFactory.getCurrentSession().persist(object);
    }

    public void update(Object object) {
        sessionFactory.getCurrentSession().merge(object);
    }

    public Route findRouteById(Long id) {
        return sessionFactory.getCurrentSession().createQuery
        ("FROM Route r WHERE r.id = :id", Route.class).
        setParameter("id", id).getSingleResultOrNull();
    }

    public Service findServiceById(Long id) {
        return sessionFactory.getCurrentSession().createQuery
        ("FROM Service s WHERE s.id = :id", Service.class).
        setParameter("id", id).getSingleResultOrNull();
    }

    public List<Stop> findStopsByNameStart(String name) {
        return sessionFactory.getCurrentSession().createQuery
        ("FROM Stop s WHERE s.name LIKE :name", Stop.class).
        setParameter("name", name + "%").getResultList();
    }

    public List<Route> findRoutesBelowPrice(float price) {
        return sessionFactory.getCurrentSession().createQuery
        ("FROM Route r WHERE r.price < :price", Route.class).
        setParameter("price", price).getResultList();
    }

    public DriverUser findDriverByUsername(String username) {
        return sessionFactory.getCurrentSession().createQuery
        ("FROM DriverUser d WHERE d.username = :username", DriverUser.class).
        setParameter("username", username).getSingleResultOrNull();
    }

    public TourGuideUser findTourGuideByUsername(String username) {
        return sessionFactory.getCurrentSession().createQuery
        ("FROM TourGuideUser t WHERE t.username = :username", TourGuideUser.class).
        setParameter("username", username).getSingleResultOrNull();
    }

    public Service findServiceByNameAndSupplierId(String name, Long id) {
        return sessionFactory.getCurrentSession().createQuery
        ("SELECT se FROM Service se INNER JOIN se.supplier su WHERE se.name = :name AND su.id = :id",
        Service.class).setParameter("id", id).setParameter("name", name).
        getSingleResultOrNull();
    }

/*     public Long getMaxStopOfRoutes() {
        return sessionFactory.getCurrentSession().createQuery
        ("")
    } */
}
