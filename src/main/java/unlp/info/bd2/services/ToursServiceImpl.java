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

public class ToursServiceImpl implements ToursService{

    private static ToursRepositoryImpl repository;

    public ToursServiceImpl(ToursRepositoryImpl repository) {
        this.repository = repository;
    }

    @Transactional
    public User createUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber) throws ToursException {
        User user = new User(username, password, fullName, email, birthdate, phoneNumber);
        this.repository.save(user);
        return user;
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) throws ToursException {
        User user = this.repository.userByUsername(username);
        return Optional.ofNullable(user);
    }


    @Transactional
    public DriverUser createDriverUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String expedient) throws ToursException {
        DriverUser driverUser = new DriverUser(username,password,fullName,email,birthdate,phoneNumber,expedient);
        this.repository.save(driverUser);
        return driverUser;
    }

    @Transactional
    public TourGuideUser createTourGuideUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String education) throws ToursException {
        TourGuideUser tourGuideUser = new TourGuideUser(username,password,fullName,email,birthdate,phoneNumber,education);
        this.repository.save(tourGuideUser);
        return tourGuideUser;
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) throws ToursException{
        User user = this.repository.userById(id);
        return Optional.ofNullable(user);
    }

    @Transactional
    public User updateUser(User user) throws ToursException{
        this.repository.updateUser(user);
        return user;
    }
    @Transactional
    public void deleteUser(User user) throws ToursException{

        if (!user.isActive()){
            throw new ToursException("El usuario ya se encuentra desactivado");
        }

        if (!user.canBeDesactivated()){
            throw new ToursException("El usuario no puede ser desactivado");
        }

        this.repository.deleteUser(user);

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
}
