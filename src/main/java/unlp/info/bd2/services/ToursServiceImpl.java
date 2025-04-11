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
import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.Stop;
import unlp.info.bd2.model.TourGuideUser;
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
        DriverUser driver = repository.findDriverByUsername(username);
        Route route = repository.findRouteById(idRoute);

        route.addDriver(driver);
        driver.addRoute(route);
        repository.update(route);
    }

    @Transactional
    public void assignTourGuideByUsername(String username, Long idRoute) throws ToursException {
        TourGuideUser guide = repository.findTourGuideByUsername(username);
        Route route = repository.findRouteById(idRoute);

        route.addTourGuide(guide);
        guide.addRoute(route);
        repository.update(route);
    }

    @Transactional
    public Service updateServicePriceById(Long id, float newPrice) throws ToursException {
        Service service = repository.findServiceById(id);

        service.setPrice(newPrice);
        repository.update(service);
        return service;
    }

    @Transactional
    public Optional<Service> getServiceByNameAndSupplierId(String name, Long id) 
        throws ToursException {
        return Optional.ofNullable(repository.findServiceByNameAndSupplierId(name, id));
    }

}