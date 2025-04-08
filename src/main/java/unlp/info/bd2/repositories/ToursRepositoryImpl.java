package unlp.info.bd2.repositories;

import java.util.List;
import java.util.Optional;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;
import unlp.info.bd2.utils.ToursException;

public class ToursRepositoryImpl {

    @Autowired
    private static SessionFactory sessionFactory;

    public ToursRepositoryImpl() {

    }

    public void save(Object object) {
        sessionFactory.getCurrentSession().persist(object);
    }

    public Route findRouteById(Long id) {
        return sessionFactory.getCurrentSession().createQuery
        ("FROM Route r WHERE r.id = :id", Route.class).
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

    public Long findDriverByUsername(String username) {
        return sessionFactory.getCurrentSession().createQuery
        ("SELECT d.id FROM DriverUser d WHERE d.username = :username", Long.class).
        setParameter("username", username).getSingleResultOrNull();
    }

    public Long findTourGuideByUsername(String username) {
        return sessionFactory.getCurrentSession().createQuery
        ("SELECT t.id FROM TourGuideUser t WHERE t.username = :username", Long.class).
        setParameter("username", username).getSingleResultOrNull();
    }
}
