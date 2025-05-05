package unlp.info.bd2.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.TourGuideUser;
import unlp.info.bd2.model.User;
import unlp.info.bd2.repositories.PurchaseRepository;
import unlp.info.bd2.repositories.SupplierRepository;
import unlp.info.bd2.repositories.RouteRepository;
import unlp.info.bd2.repositories.StopRepository;
import unlp.info.bd2.repositories.ToursRepositoryImpl;
import unlp.info.bd2.repositories.*;
import unlp.info.bd2.utils.ToursException;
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

    private final ToursRepositoryImpl repository;

    @Autowired
    private SupplierRepository repositorySupplier;

    @Autowired
    private PurchaseRepository repositoryPurchase;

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

    public ToursServiceImpl(ToursRepositoryImpl repository) {
        this.repository = repository;
    }

    public ToursServiceImpl() {
        repository = new ToursRepositoryImpl();
    }

    @Transactional
    public User createUser(String username, String password, String fullName, String email, Date birthdate,
            String phoneNumber) throws ToursException {
        User user = new User(username, password, fullName, email, birthdate, phoneNumber);
        repository.save(user);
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
        repository.save(driverUser);
        return driverUser;
    }

    @Transactional
    public TourGuideUser createTourGuideUser(String username, String password, String fullName, String email,
            Date birthdate, String phoneNumber, String education) throws ToursException {
        TourGuideUser tourGuideUser = new TourGuideUser(username, password, fullName, email, birthdate, phoneNumber,
                education);
        repository.save(tourGuideUser);
        return tourGuideUser;
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) throws ToursException {
        return userRepository.findUserById(id);
    }

    @Transactional
    public User updateUser(User user) throws ToursException {
        updateUserAux(user);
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
            this.updateUserAux(user);
        } else {
            userRepository.delete(user);
        }

    }

    //Consultar esto me asegura que este solo se ejecute dentro de una transaccion?
    @Transactional(propagation = Propagation.MANDATORY)
    public void updateUserAux(User user) throws ToursException{
        try {
            userRepository.save(user);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint Violation");
        } catch (Exception e) {
            throw new ToursException("Error al guardar el objeto");
        }
    }

    @Transactional(readOnly = true)
    public List<Purchase> getAllPurchasesOfUsername(String username) {
        return repositoryPurchase.findAllPurchaseByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<User> getUserSpendingMoreThan(float mount) {
        return userRepository.findUserByPurchaseListTotalPriceGreaterThanEqual(mount);
    }

    @Transactional(readOnly = true)
    public List<User> getTop5UsersMorePurchases() {
        Pageable pageable = PageRequest.of(0, 5);
        return userRepository.findTop5ByPurchaseListIsNotEmpty(pageable);
    }

    @Transactional(readOnly = true)
    public List<TourGuideUser> getTourGuidesWithRating1() {
        return tourGuideUserRepository.findByRating1();
    }

    public List<User> getUsersWithNumberOfPurchases(int number){
        return userRepository.findByPurchaseListGreaterThanEqual(number);
    }

    @Transactional(readOnly = true)
    public DriverUser getDriverUserWithMoreRoutes(){
        return driverUserRepository.findFirstByRoutesEmpty();
    }

    @Transactional
    public Purchase createPurchase(String code, Route route, User user) throws ToursException {
        Purchase purchase = new Purchase(code, route, user);
        user.addPurchase(purchase);
        repository.save(user);
        return purchase;
    }

    @Transactional
    public Purchase createPurchase(String code, Date date, Route route, User user) throws ToursException {

        if (!isRouteAvailable(route)) {
            throw new ToursException("No puede realizarse la compra");
        }
        Purchase purchase = new Purchase(code, date, route, user);
        user.addPurchase(purchase);
        repository.save(user);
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
        repository.save(purchase); // actualiza el purchase recibido asociando el review a él
        return review;
    }

    @Transactional
    public ItemService addItemToPurchase(Service service, int quantity, Purchase purchase) throws ToursException {
        ItemService itemService = new ItemService(quantity, purchase, service);
        service.addItemService(itemService);
        purchase.addItemService(itemService);
        repository.save(service);
        return itemService;

    }

    @Transactional(readOnly = true)
    public List<Purchase> getTop10MoreExpensivePurchasesInServices() {
        return repositoryPurchase.getTop10MoreExpensivePurchasesWithServices(PageRequest.of(0, 10));
    }

    @Transactional(readOnly = true)
    public long getCountOfPurchasesBetweenDates(Date start, Date end) {
        return repositoryPurchase.countByDateBetween(start, end);
    }

    @Transactional(readOnly = true)
    public List<Purchase> getPurchaseWithService(Service service) {
        return repositoryPurchase.getPurchaseWithService(service);
    }

    @Transactional(readOnly = true)
    public List<Supplier> getTopNSuppliersInPurchases(int n) {

        return repositorySupplier.getTopNSuppliersInPurchases(PageRequest.of(0, n));
    }

    @Transactional(readOnly = true)
    public List<Supplier> getTopNSuppliersItemsSold(int n) {
        return repositorySupplier.getTopNSuppliersItemsSold(PageRequest.of(0, n));
    }

    @Transactional(readOnly = true)
    public Long getMaxServicesOfSupplier() {
        return repositorySupplier.getMaxServicesOfSupplier();
    }

    @Transactional(readOnly = true)
    public List<Service> getServiceNoAddedToPurchases() {
        return serviceRepository.findByItemServiceListEmpty();
    }

    @Transactional(readOnly = true)
    public Service getMostDemandedService() {
        return serviceRepository.findByItemServiceListOrderByQuantityDesc();
    }

    @Transactional
    public Supplier createSupplier(String businessName, String authorizationNumber) throws ToursException {

        Supplier supplier = new Supplier(businessName, authorizationNumber);
        repository.save(supplier);
        return supplier;
    }

    @Transactional(readOnly = true)
    public boolean isRouteAvailable(Route route) {
        return repository.getCountOfUsersByRoutes(route) < route.getMaxNumberUsers();
    }

    @Transactional
    public Service addServiceToSupplier(String name, float price, String description, Supplier supplier)
            throws ToursException {
        Service service = new Service(name, price, description, supplier);
        supplier.addService(service);
        repository.save(supplier);
        return service;
    }

    @Transactional(readOnly = true)
    public Optional<Supplier> getSupplierById(Long id) {
        return Optional.ofNullable(repository.getSupplierById(id));
    }

    @Transactional
    public Stop createStop(String name, String description) throws ToursException {
        Stop stop = new Stop(name, description);
        stopRepository.save(stop);
        return stop;
    }

    @Transactional
    public Route createRoute(String name, float price, float totalKm, int maxNumberUsers,
            List<Stop> stops) throws ToursException {
        Route route = new Route(name, price, totalKm, maxNumberUsers, stops);
        routeRepository.save(route);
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
        DriverUser driver = repository.findDriverByUsername(username);
        Optional<Route> optionalRoute = this.getRouteById(idRoute);

        if (driver == null || !optionalRoute.isPresent()) {
            throw new ToursException("No pudo realizarse la asignación");
        }

        Route route = optionalRoute.get();
        route.addDriver(driver);
        driver.addRoute(route);
        routeRepository.save(route);
    }

    @Transactional
    public void assignTourGuideByUsername(String username, Long idRoute) throws ToursException {
        TourGuideUser guide = repository.findTourGuideByUsername(username);
        Optional<Route> optionalRoute = this.getRouteById(idRoute);

        if (guide == null || !optionalRoute.isPresent()) {
            throw new ToursException("No pudo realizarse la asignación");
        }

        Route route = optionalRoute.get();
        route.addTourGuide(guide);
        guide.addRoute(route);
        routeRepository.save(route);
    }

    @Transactional
    public Service updateServicePriceById(Long id, float newPrice) throws ToursException {
        Service service = repository.findServiceById(id);
        if (service == null) {
            throw new ToursException("No existe el producto");
        }
        service.setPrice(newPrice);
        repository.update(service);
        return service;
    }

    @Transactional(readOnly = true)
    public Optional<Service> getServiceByNameAndSupplierId(String name, Long id)
            throws ToursException {
        return Optional.ofNullable(repository.findServiceByNameAndSupplierId(name, id));
    }

    @Transactional(readOnly = true)
    public Optional<Supplier> getSupplierByAuthorizationNumber(String authorizationNumber) {
        return repository.getSupplierByAuthorizationNumber(authorizationNumber);
    }

    @Transactional(readOnly = true)
    public List<Route> getRoutesWithStop(Stop stop) {
        return routeRepository.findByStops(stop);
    }

    @Transactional(readOnly = true)
    public Long getMaxStopOfRoutes() {
        Pageable pageable = PageRequest.of(0, 1);
        return routeRepository.getMaxStopOfRoutes(pageable).longValue();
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
        return routeRepository.getMostBestSellingRoute(pageable);
    }

}
