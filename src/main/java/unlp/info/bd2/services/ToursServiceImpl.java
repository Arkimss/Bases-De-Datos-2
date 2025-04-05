package unlp.info.bd2.services;

import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.TourGuideUser;
import java.util.Date;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.ItemService;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Review;
import unlp.info.bd2.model.User;
import unlp.info.bd2.repositories.ToursRepositoryImpl;
import unlp.info.bd2.utils.ToursException;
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

import java.util.Date;
import java.util.List;
import java.util.Optional;

public class ToursServiceImpl implements ToursService{

    private static ToursRepositoryImpl repository;
    private EntityManager manager;

    public ToursServiceImpl(ToursRepositoryImpl repository) {
        this.repository = repository;
        final StandardServiceRegistry registry = new StandardServiceRegistryBuilder().configure().build();
        SessionFactory factory = new MetadataSources(registry).buildMetadata().buildSessionFactory();
        manager = factory.createEntityManager();
    }

    
    @Override
    public User createUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber) throws ToursException {
        User user = new User(username, password, fullName, email, birthdate, phoneNumber);
        this.repository.saveUser(user);
        return user;
    }

    @Override
    public DriverUser createDriverUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String expedient) throws ToursException {
        DriverUser driverUser = new DriverUser(username,password,fullName,email,birthdate,phoneNumber,expedient);
        this.repository.saveDriverUser(driverUser);
        return driverUser;
    }

    public TourGuideUser createTourGuideUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String education) throws ToursException {
        TourGuideUser tourGuideUser = new TourGuideUser(username,password,fullName,email,birthdate,phoneNumber,education);
        this.repository.saveTourGuideUser(tourGuideUser);
        return tourGuideUser;
    }

    public Optional<User> getUserById(Long id) throws ToursException{
        User user = this.repository.userById(id);
        return Optional.ofNullable(user);
    }
    public Optional<User> getUserByUsername(String username) throws ToursException {
        User user = this.repository.userByUsername(username);
        return Optional.ofNullable(user);
    }

    public User updateUser(User user) throws ToursException{
        this.repository.updateUser(user);
        return user;
    }
    public void deleteUser(User user) throws ToursException{
        this.repository.deleteUser(user);
    }

    @Override
    public List<Purchase> getAllPurchasesOfUsername(String username) {
        return this.repository.allPurchasesOfUsername(username);
    }

    @Override
    public List<User> getUserSpendingMoreThan(float mount) {
        return this.repository.userSpendingMoreThan(mount);
    }

    @Override
    public List<User> getTop5UsersMorePurchases() {
        return this.repository.top5UsersMorePurchases();
    }

    @Override
    public List<TourGuideUser> getTourGuidesWithRating1() {
        return this.repository.tourGuidesWithRating1();
    }

    public Purchase createPurchase(String code, Route route, User user) throws ToursException {
        Purchase purchase = new Purchase(code, user, route);
        repository.savePurchase(purchase);
        return purchase;
    }

    public Purchase createPurchase(String code, Date date, Route route, User user) throws ToursException {
        Purchase purchase = new Purchase(code, date, user, route);
        repository.savePurchase(purchase);
        return purchase;
    }

    public Optional<Purchase> getPurchaseByCode(String code) {
        return repository.getPurchaseByCode(code);
    }

    public void deletePurchase(Purchase purchase) throws ToursException {
        repository.deletePurchase(purchase);
    }

    public Review addReviewToPurchase(int rating, String comment, Purchase purchase) throws ToursException {
        Review review = new Review(rating, comment, purchase);
        purchase.setReview(review);
        repository.saveReview(review); // Guardar la reseña en la base de datos y actualiza el purchase recibido.
        return review;
    }

    public ItemService addItemToPurchase(Service service, int quantity, Purchase purchase) throws ToursException {
        ItemService itemService = new ItemService(quantity, purchase, service);
        purchase.addItemService(itemService);
        repository.saveItemService(itemService); // Guardar el ItemService en la base de datos y actualiza el purchase
                                                 // recibido.
        return itemService;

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
        return repository.getObjectById(Route.class, id);
    }
    
    public List<Stop> getStopsByNameStart(String name) {
        return repository.getStopsByNameStart(name);
    }

}
