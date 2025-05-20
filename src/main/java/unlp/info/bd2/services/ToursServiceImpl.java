package unlp.info.bd2.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.TourGuideUser;
import unlp.info.bd2.model.User;
import unlp.info.bd2.repositories.*;
import unlp.info.bd2.utils.ToursException;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.Stop;
import unlp.info.bd2.model.Supplier;
import unlp.info.bd2.model.ItemService;

import unlp.info.bd2.model.Review;

@org.springframework.stereotype.Service
public class ToursServiceImpl implements ToursService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ServiceRepository serviceRepository;
    @Autowired
    private TourGuideUserRepository tourGuideUserRepository;
    @Autowired
    private DriverUserRepository driverUserRepository;

    @Autowired
    private StopRepository stopRepository;

    @Autowired
    private RouteRepository routeRepository;
    @Autowired
    private PurchaseRepository purchaseRepository;
    @Autowired
    private ItemServiceRepository itemServiceRepository;
    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    /*
     * public ToursServiceImpl(ToursRepositoryImpl repository) {
     * this.repository = repository;
     * }
     */

    public ToursServiceImpl() {
        // repository = new ToursRepositoryImpl();
    }

    /*
     * @Transactional
     * private <T> void save(T o, CrudRepository<T, Long> repository) throws
     * ToursException {
     * try {
     * repository.save(o);
     * } catch (ConstraintViolationException e) {
     * throw new ToursException("Constraint Violation");
     * } catch (Exception e) {
     * throw new ToursException("Error al guardar el objeto");
     * }
     * }
     */

    @Transactional
    public User createUser(String username, String password, String fullName, String email, Date birthdate,
            String phoneNumber) throws ToursException {
        User user = new User(username, password, fullName, email, birthdate, phoneNumber);
        try {
            userRepository.save(user);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) throws ToursException {
        return userRepository.findUserByUsername(username);
    }

    @Transactional
    public DriverUser createDriverUser(String username, String password, String fullName, String email, Date birthdate,
            String phoneNumber, String expedient) throws ToursException {
        DriverUser driverUser = new DriverUser(username, password, fullName, email, birthdate, phoneNumber, expedient);
        try {
            driverUserRepository.save(driverUser);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }
        return driverUser;
    }

    @Transactional
    public TourGuideUser createTourGuideUser(String username, String password, String fullName, String email,
            Date birthdate, String phoneNumber, String education) throws ToursException {
        TourGuideUser tourGuideUser = new TourGuideUser(username, password, fullName, email, birthdate, phoneNumber,
                education);

        try {
            tourGuideUserRepository.save(tourGuideUser);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }

        return tourGuideUser;
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) throws ToursException {
        return userRepository.findById(id);
    }

    @Transactional
    public User updateUser(User user) throws ToursException {
        try {
            userRepository.save(user);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }

        return user;
    }

    @Transactional
    public void deleteUser(User user) throws ToursException {

        if (!user.isActive()) {
            throw new ToursException("El usuario ya se encuentra desactivado");
        }

        if (!user.canBeDeactivate()) {
            throw new ToursException("El usuario no puede ser desactivado");
        }

        if (!user.hasPurchase()) {
            user.setActive(false);
            userRepository.save(user);
        } else {
            userRepository.delete(user);
        }

    }

    @Transactional(readOnly = true)
    public List<Purchase> getAllPurchasesOfUsername(String username) {
        return purchaseRepository.findAllPurchaseByUser_Username(username);
    }

    @Transactional(readOnly = true)
    public List<User> getUserSpendingMoreThan(float mount) {
        return userRepository.findDistinctByPurchaseList_TotalPriceGreaterThanEqual(mount);
    }

    @Transactional(readOnly = true)
    public List<User> getTop5UsersMorePurchases() {
        Pageable pageable = PageRequest.of(0, 5);
        return userRepository.findTop5ByOrderByPurchaseList(pageable);
    }

    @Transactional(readOnly = true)
    public List<TourGuideUser> getTourGuidesWithRating1() {
        return tourGuideUserRepository.findByRating1();
    }

    public List<User> getUsersWithNumberOfPurchases(int number) {
        return userRepository.findUserWithNumberOfPurchases(number);
    }

    @Transactional(readOnly = true)
    public DriverUser getDriverUserWithMoreRoutes() {
        return driverUserRepository.findWithMoreRoute(PageRequest.of(0, 1)).get(0);
    }

    @Transactional
    public Purchase createPurchase(String code, Route route, User user) throws ToursException {
        Purchase purchase = new Purchase(code, route, user);
        user.addPurchase(purchase);
        try {
            purchaseRepository.save(purchase);
            // userRepository.save(user);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }
        return purchase;
    }

    @Transactional
    public Purchase createPurchase(String code, Date date, Route route, User user) throws ToursException {

        if (!isRouteAvailable(route, date)) {
            throw new ToursException("No puede realizarse la compra");
        }
        Purchase purchase = new Purchase(code, date, route, user);
        user.addPurchase(purchase);
        try {
            purchaseRepository.save(purchase);
            // userRepository.save(user);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }
        return purchase;
    }

    @Transactional(readOnly = true)
    public Optional<Purchase> getPurchaseByCode(String code) {
        Purchase purchase = purchaseRepository.findByCode(code);
        return Optional.ofNullable(purchase);
    }

    @Transactional
    public void deletePurchase(Purchase purchase) throws ToursException {
        // List<ItemService> items = new ArrayList<>(purchase.getItemServiceList());
        // for (ItemService item : items) {
        // item.setPurchase(null);
        // purchase.getItemServiceList().remove(item);
        // }
        purchaseRepository.delete(purchase);
    }

    @Transactional
    public Review addReviewToPurchase(int rating, String comment, Purchase purchase) throws ToursException {
        Review review = new Review(rating, comment, purchase);
        purchase.setReview(review);
        try {
            reviewRepository.save(review);
            // purchaseRepository.save(purchase); // actualiza el purchase recibido
            // asociando el review a él
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }
        return review;
    }

    @Transactional
    public ItemService addItemToPurchase(Service service, int quantity, Purchase purchase) throws ToursException {
        ItemService itemService = new ItemService(quantity, purchase, service);

        purchase.addItemService(itemService);
        service.addItemService(itemService);
        try {

            itemServiceRepository.save(itemService);
            // purchaseRepository.save(purchase);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }
        return itemService;

    }

    @Transactional(readOnly = true)
    public List<Purchase> getTop10MoreExpensivePurchasesWithServices() {
        return purchaseRepository.findTop10ByItemServiceListIsNotEmptyOrderByTotalPriceDesc(PageRequest.of(0, 10));
    }

    @Transactional(readOnly = true)
    public long getCountOfPurchasesBetweenDates(Date start, Date end) {
        return purchaseRepository.countByDateBetween(start, end);
    }

    @Transactional(readOnly = true)
    public List<Purchase> getPurchaseWithService(Service service) {
        return purchaseRepository.findByItemServiceList_Service(service);
    }

    @Transactional(readOnly = true)
    public List<Supplier> getTopNSuppliersInPurchases(int n) {

        return supplierRepository.getTopNSuppliersInPurchases(PageRequest.of(0, n));
    }

    @Transactional(readOnly = true)
    public List<Supplier> getTopNSuppliersItemsSold(int n) {
        return supplierRepository.getTopNSuppliersItemsSold(PageRequest.of(0, n));
    }

    @Transactional(readOnly = true)
    public Long getMaxServicesOfSupplier() {
        return supplierRepository.getMaxServicesOfSupplier();
    }

    @Transactional(readOnly = true)
    public List<Service> getServiceNoAddedToPurchases() {
        return serviceRepository.findByItemServiceListEmpty();
    }

    @Transactional(readOnly = true)
    public Service getMostDemandedService() {
        return serviceRepository.findByOrderByItemServiceListDesc(PageRequest.of(0, 1)).get(0);
    }

    @Transactional
    public Supplier createSupplier(String businessName, String authorizationNumber) throws ToursException {

        Supplier supplier = new Supplier(businessName, authorizationNumber);
        try {
            supplierRepository.save(supplier);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }

        return supplier;
    }

    @Transactional(readOnly = true)
    private boolean isRouteAvailable(Route route, Date date) {
        return routeRepository.findCountOfUsersByRoutes(route, date) < route.getMaxNumberUsers();
    }

    @Transactional
    public Service addServiceToSupplier(String name, float price, String description, Supplier supplier)
            throws ToursException {
        Service service = new Service(name, price, description, supplier);
        supplier.addService(service);
        try {
            serviceRepository.save(service);
            supplierRepository.save(supplier);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }

        return service;
    }

    @Transactional(readOnly = true)
    public Optional<Supplier> getSupplierById(Long id) {
        return supplierRepository.findById(id);
    }

    @Transactional
    public Stop createStop(String name, String description) throws ToursException {
        Stop stop = new Stop(name, description);
        try {
            stopRepository.save(stop);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }

        return stop;
    }

    @Transactional
    public Route createRoute(String name, float price, float totalKm, int maxNumberUsers,
            List<Stop> stops) throws ToursException {
        Route route = new Route(name, price, totalKm, maxNumberUsers, stops);
        try {
            routeRepository.save(route);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }
        return route;
    }

    @Transactional(readOnly = true)
    public Optional<Route> getRouteById(Long id) {
        return routeRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Stop> getStopByNameStart(String name) {
        return stopRepository.findByNameStartingWith(name);
    }

    @Transactional(readOnly = true)
    public List<Route> getRoutesBelowPrice(float price) {
        return routeRepository.findByPriceLessThan(price);
    }

    @Transactional
    public void assignDriverByUsername(String username, Long idRoute) throws ToursException {
        DriverUser driver = driverUserRepository.findByUsername(username);
        Optional<Route> optionalRoute = this.getRouteById(idRoute);

        if (driver == null || !optionalRoute.isPresent()) {
            throw new ToursException("No pudo realizarse la asignación");
        }

        Route route = optionalRoute.get();
        route.addDriver(driver);
        driver.addRoute(route);
        try {
            routeRepository.save(route);
            driverUserRepository.save(driver);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }

    }

    @Transactional
    public void assignTourGuideByUsername(String username, Long idRoute) throws ToursException {
        TourGuideUser guide = tourGuideUserRepository.findByUsername(username);
        Optional<Route> optionalRoute = this.getRouteById(idRoute);

        if (guide == null || !optionalRoute.isPresent()) {
            throw new ToursException("No pudo realizarse la asignación");
        }

        Route route = optionalRoute.get();
        route.addTourGuide(guide);
        guide.addRoute(route);
        try {
            routeRepository.save(route);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }
    }

    @Transactional
    public Service updateServicePriceById(Long id, float newPrice) throws ToursException {
        Optional<Service> serviceOptional = serviceRepository.findById(id);
        if (!serviceOptional.isPresent()) {
            throw new ToursException("No existe el producto");
        }
        Service service = serviceOptional.get();
        service.setPrice(newPrice);
        try {
            serviceRepository.save(service);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }
        return service;
    }

    @Transactional(readOnly = true)
    public Optional<Service> getServiceByNameAndSupplierId(String name, Long id)
            throws ToursException {
        return Optional.ofNullable(serviceRepository.findServiceByNameAndSupplierId(name, id));
    }

    @Transactional(readOnly = true)
    public Optional<Supplier> getSupplierByAuthorizationNumber(String authorizationNumber) {
        Supplier supplier = supplierRepository.findSupplierByAuthorizationNumber(authorizationNumber);
        return Optional.ofNullable(supplier);
    }

    @Transactional(readOnly = true)
    public List<Route> getRoutesWithStop(Stop stop) {
        return routeRepository.findByStops(stop);
    }

    @Transactional(readOnly = true)
    public Long getMaxStopOfRoutes() {
        return routeRepository.getMaxStopOfRoutes();
    }

    @Transactional(readOnly = true)
    public List<Route> getRoutsNotSell() {
        return routeRepository.getRoutsNotSell();
    }

    @Transactional(readOnly = true)
    public List<Route> getTop3RoutesWithMaxAverageRating() {
        Pageable pageable = PageRequest.of(0, 3);
        return routeRepository.getTop3RoutesWithMaxAverageRating(pageable);
    }

    @Transactional(readOnly = true)
    public List<Route> getRoutesWithMinRating() {
        return routeRepository.getRoutesWithMinRating();
    }

    @Transactional(readOnly = true)
    public Route getMostBestSellingRoute() {
        Pageable pageable = PageRequest.of(0, 1);
        return routeRepository.getMostBestSellingRoute(pageable).getContent().get(0);
    }

    @Transactional(readOnly = true)
    public List<Route> getTop3RoutesWithMoreStops() {
        Pageable pageable = PageRequest.of(0, 3);
        return routeRepository.getTop3RoutesWithMoreStops(pageable);
    }

}
