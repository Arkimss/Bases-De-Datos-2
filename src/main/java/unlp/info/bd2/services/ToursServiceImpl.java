package unlp.info.bd2.services;

import java.util.List;
import java.util.Optional;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.springframework.transaction.annotation.Transactional;
import unlp.info.bd2.repositories.ToursRepositoryImpl;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;
import unlp.info.bd2.utils.ToursException;

public class ToursServiceImpl implements ToursService {

    private ToursRepositoryImpl repository;

    public ToursServiceImpl() {
        this.repository = new ToursRepositoryImpl();
    }

    @Transactional
    public Stop createStop(String name, String description) throws ToursException {
        Stop stop = new Stop(name, description);
        repository.save(stop);
        return stop;
    }

    @Transactional
    public Route createRoute(String name, float price, float totalKm, int maxNumberUsers,
        List<Stop> stops) throws ToursException {
        Route route = new Route(name, price, totalKm, maxNumberUsers);
        repository.save(route);
        return route;
    }

    @Transactional(readOnly = true)
    public Optional<Route> getRouteById(Long id) {
        return Optional.ofNullable(repository.findRouteById(id));
    }
    
    @Transactional(readOnly = true)
    public List<Stop> getStopsByNameStart(String name) {
        return repository.findStopsByNameStart(name);
    }

    @Transactional(readOnly = true)
    public List<Route> getRoutesBelowPrice(float price) {
        return repository.findRoutesBelowPrice(price);
    }

    @Transactional
    public void assignDriverByUsername(String username, Long idRoute) throws ToursException {
        Long driverId = repository.findDriverByUsername(username);

        if (driverId != null) {
            //Falta la lógica para insertar el conductor a la ruta
        }
    }

    @Transactional
    public void assignTourGuideByUsername(String username, Long idRoute) throws ToursException {
        Long guideId = repository.findTourGuideByUsername(username);

        if (guideId != null) {
            //Falta la lógica para insertar el guía a la ruta
        }
    }

}