package unlp.info.bd2.services;

import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import unlp.info.bd2.repositories.ToursRepositoryImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;
import unlp.info.bd2.utils.ToursException;

public class ToursServiceImpl implements ToursService {

    private EntityManager manager;
    private ToursRepositoryImpl repository;


    public ToursServiceImpl(EntityManager manager) {
        this.manager = manager;
        this.repository = new ToursRepositoryImpl(manager);
    }

    public Stop createStop(String name, String description) throws ToursException {
        Stop stop = new Stop(name, description);
        EntityTransaction transaction = manager.getTransaction();

        transaction.begin();
        repository.saveObject(stop);
        transaction.commit();
        return stop;
    }

    public Route createRoute(String name, float price, float totalKm, int maxNumberUsers, List<Stop> stops) throws ToursException {
        Route route = new Route(name, price, totalKm, maxNumberUsers);
        EntityTransaction transaction = manager.getTransaction();

        transaction.begin();
        repository.saveObject(route);
        transaction.commit();
        return route;
    }

    public Optional<Route> getRouteById(Long id) {
        EntityTransaction transaction = manager.getTransaction();

        transaction.begin();
        Optional<Route> route = repository.getObjectById(Route.class, id);
        transaction.commit();
        return route;
    }
    
    public List<Stop> getStopsByNameStart(String name) {
        EntityTransaction transaction = manager.getTransaction();
        
        transaction.begin();
        List<Stop> stops = repository.getStopsByNameStart(name);
        transaction.commit();
        return stops;
    }

}