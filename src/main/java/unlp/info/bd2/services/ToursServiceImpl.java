package unlp.info.bd2.services;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.Supplier;
import unlp.info.bd2.model.ItemService;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Review;
import unlp.info.bd2.model.User;
import unlp.info.bd2.repositories.ToursRepositoryImpl;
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

    @Transactional
    public Purchase createPurchase(String code, Route route, User user) throws ToursException {
        this.validatePurchaseByCode(code); // Verifico si existe una compra con el mismo código
        Purchase purchase = new Purchase(code, user, route);
        repository.save(purchase);
        return purchase;
    }

    @Transactional
    public Purchase createPurchase(String code, Date date, Route route, User user) throws ToursException {

        this.validatePurchaseByCode(code); // Verifico si existe una compra con el mismo código
        this.validatePurchaseByDate(date, user); // Verifico si existe una compra con la misma fecha
        Purchase purchase = new Purchase(code, date, user, route);
        repository.update(purchase);
        return purchase;
    }

    @Transactional(readOnly = true)
    public Optional<Purchase> getPurchaseByCode(String code) {
        return repository.getPurchaseByCode(code);
    }

    @Transactional
    public void deletePurchase(Purchase purchase) throws ToursException {
        repository.delete(purchase);
    }

    @Transactional
    public Review addReviewToPurchase(int rating, String comment, Purchase purchase) throws ToursException {
        Review review = new Review(rating, comment, purchase);
        purchase.setReview(review);
        repository.update(purchase); // actualiza el purchase recibido asociando el review a él
        return review;
    }

    @Transactional
    public ItemService addItemToPurchase(Service service, int quantity, Purchase purchase) throws ToursException {
        ItemService itemService = new ItemService(quantity, purchase, service);
        purchase.addItemService(itemService);
        repository.update(purchase); // y actualiza el purchase recibido asociando el itemService a él
        return itemService;

    }

    @Transactional(readOnly = true)
    public List<Purchase> getTop10MoreExpensivePurchasesInServices() {
        return repository.Top10MoreExpensivePurchasesInServices();
    }

    @Transactional(readOnly = true)
    public long getCountOfPurchasesBetweenDates(Date start, Date end) {
        return repository.countOfPurchasesBetweenDates(start, end);
    }

    @Transactional(readOnly = true)
    public List<Supplier> getTopNSuppliersInPurchases(int n) {
        return repository.getTopNSuppliersInPurchases(n);
    }

    @Transactional(readOnly = true)
    public List<Service> getServiceNoAddedToPurchases() {
        return repository.serviceNoAddedToPurchases();
    }

    @Transactional(readOnly = true)
    public Service getMostDemandedService() {
        return repository.mostDemandedService();
    }

    public void validatePurchaseByCode(String code) throws ToursException {
        // Verifico si existe una compra con el mismo código
        Boolean existentPurchase = repository.getPurchaseByCode(code).isPresent();
        if (existentPurchase) {
            throw new ToursException("Constraint Violation");
        }
    }

    public void validatePurchaseByDate(Date date, User user) throws ToursException {
        // Verifico si existe una compra con la misma fecha
        Boolean existentPurchaseByDate = repository.getPurchaseByDate(date, user).isPresent();
        if (existentPurchaseByDate) {
            throw new ToursException("No puede realizarse la compra");
        }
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
            // Falta la lógica para insertar el conductor a la ruta
        }
    }

    @Transactional
    public void assignTourGuideByUsername(String username, Long idRoute) throws ToursException {
        Long guideId = repository.findTourGuideByUsername(username);

        if (guideId != null) {
            // Falta la lógica para insertar el guía a la ruta
        }
    }

}
