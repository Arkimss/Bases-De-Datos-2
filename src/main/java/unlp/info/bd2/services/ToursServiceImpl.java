package unlp.info.bd2.services;

import org.springframework.transaction.annotation.Transactional;
import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.TourGuideUser;
import unlp.info.bd2.model.User;
import unlp.info.bd2.repositories.ToursRepositoryImpl;
import unlp.info.bd2.utils.ToursException;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.Supplier;
import unlp.info.bd2.model.ItemService;

import unlp.info.bd2.model.Review;



public class ToursServiceImpl implements ToursService {

    private static ToursRepositoryImpl repository;

    public ToursServiceImpl(ToursRepositoryImpl repository) {
        repository = repository;
    }

    @Transactional
    public User createUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber) throws ToursException {
        User user = new User(username, password, fullName, email, birthdate, phoneNumber);

        if(repository.userById(user.getId()) == null ){
            throw new ToursException("Constraint Violation"); //Pasar a repository
        }

        repository.save(user);
        return user;
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) throws ToursException {
        User user = repository.userByUsername(username);
        return Optional.ofNullable(user);
    }


    @Transactional
    public DriverUser createDriverUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String expedient) throws ToursException {
        DriverUser driverUser = new DriverUser(username, password, fullName, email, birthdate, phoneNumber, expedient);
        repository.save(driverUser);
        return driverUser;
    }

    @Transactional
    public TourGuideUser createTourGuideUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String education) throws ToursException {
        TourGuideUser tourGuideUser = new TourGuideUser(username, password, fullName, email, birthdate, phoneNumber, education);
        repository.save(tourGuideUser);
        return tourGuideUser;
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) throws ToursException {
        User user = repository.userById(id);
        if( user == null ){
            throw new ToursException("No existe el usuario");
        }
        return Optional.ofNullable(user);
    }

    @Transactional
    public User updateUser(User user) throws ToursException {
        repository.update(user);
        return user;
    }

    @Transactional
    public void deleteUser(User user) throws ToursException {

        if (!user.isActive()) {
            throw new ToursException("El usuario ya se encuentra desactivado");
        }

        if (!user.canBeDesactivated()) {
            throw new ToursException("El usuario no puede ser desactivado");
        }

        if (user.isLogical()){
            user.setActive(false);
            repository.update(user); //Delete Logico
        }else{
            repository.delete(user);
        }

    }

    @Transactional(readOnly = true)
    public List<Purchase> getAllPurchasesOfUsername(String username) {
        return this.repository.allPurchasesOfUsername(username);
    }

    @Transactional(readOnly = true)
    public List<User> getUserSpendingMoreThan(float mount) {
        return this.repository.userSpendingMoreThan(mount);
    }

    @Transactional(readOnly = true)
    public List<User> getTop5UsersMorePurchases() {
        return this.repository.top5UsersMorePurchases();
    }

    @Transactional(readOnly = true)
    public List<TourGuideUser> getTourGuidesWithRating1() {
        return this.repository.tourGuidesWithRating1();
    }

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

    public Supplier createSupplier(String businessName, String authorizationNumber) throws ToursException {

        validateSupplierByAuthorizationNumber(authorizationNumber);
        Supplier supplier = new Supplier(businessName, authorizationNumber);
        repository.save(supplier);
        return supplier;
    }

    public void validateSupplierByAuthorizationNumber(String authorizationNumber) throws ToursException {
        // Verifico si existe un proveedor con el mismo número de autorización
        Boolean existentSupplier = repository.getSupplierByAuthorizationNumber(authorizationNumber).isPresent();
        if (existentSupplier) {
            throw new ToursException("Constraint Violation");
        }
    }
    //Revisar si pongo el cascade.MERGE esto guarda el supplier y actualiza el service no?
    public Service addServiceToSupplier(String name, float price, String description, Supplier supplier) throws ToursException{
        Service service = new Service(name,price,description,supplier);
        supplier.addService(service);
        repository.update(supplier);
        return service;
    }

    @Transactional(readOnly = true)
    public Optional<Supplier> getSupplierById(Long id){
        return Optional.ofNullable(repository.getSupplierById(id));
    }
}
