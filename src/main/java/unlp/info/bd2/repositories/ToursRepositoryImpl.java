package unlp.info.bd2.repositories;

import org.springframework.beans.factory.annotation.Autowired;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.User;
import unlp.info.bd2.model.TourGuideUser;

import org.hibernate.SessionFactory;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;

import unlp.info.bd2.model.ItemService;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Review;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.Supplier;
import unlp.info.bd2.model.User;
import unlp.info.bd2.utils.ToursException;

public class ToursRepositoryImpl {

    @Autowired
    private static SessionFactory sessionFactory;

    public ToursRepositoryImpl() {
    };

    public void save(Object o) throws ToursException {
        try {
            this.sessionFactory.getCurrentSession().persist(o);
        } catch (ConstraintViolationException e) {
            throw new ToursException("Constraint violation: ");
        }
    }

    public User userByUsername(String username) {
        return sessionFactory.getCurrentSession().createQuery("from User u where u.username = :username", User.class)
                .setParameter("username", username).getSingleResultOrNull();
    }

    // borrado fisico en user y purchase bajo ciertas condiciones
    // para el find/calculos, en usuario, no importas i esta activo o no

    public List<User> userSpendingMoreThan(float mount) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("select p.user from Purchase p group by p.user having sum(p.totalPrice) > :mount",
                        User.class)
                .setParameter("mount", mount).getResultList();
    };

    public List<User> top5UsersMorePurchases() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("select u from User u join u.purchaseList p group by u order by count(p.id) desc",
                        User.class)
                .setMaxResults(5).getResultList();
    };

    public List<Purchase> allPurchasesOfUsername(String username) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("from Purchase p where p.user.username = :username", Purchase.class)
                .setParameter("username", username).getResultList();
    };

    // REVISAR
    public List<TourGuideUser> tourGuidesWithRating1() {
        return this.sessionFactory.getCurrentSession().createQuery(
                "select t from Review re join re.purchase p join p.route r join r.tourGuideList t where re.rating = 1",
                TourGuideUser.class).getResultList();
    }

    public User userById(long id) {

        return this.sessionFactory.getCurrentSession().createQuery("from User u where u.id = id", User.class)
                .setParameter("id", id).getSingleResultOrNull();
    }

    public User updateUser(User user) {
        this.sessionFactory.getCurrentSession().merge(user);
        return user;
    }

    public void deleteUser(User user) {
        user.setActive(false);
        this.sessionFactory.getCurrentSession().merge(user);

    }

    public Optional<Purchase> getPurchaseByCode(String code) {
        Purchase p = sessionFactory.getCurrentSession().createQuery("FROM Purchase WHERE code = :code", Purchase.class)
                .setParameter("code", code)
                .uniqueResult();
        return Optional.ofNullable(p); // Retorna un Optional<Purchase> para evitar NullPointerException
    }

    public void delete(Object object) {
        sessionFactory.getCurrentSession().remove(object);
    }

    public void update(Object object) {
        sessionFactory.getCurrentSession().merge(object);
    }

    // PREGUNTAR
    public List<Purchase> Top10MoreExpensivePurchasesInServices() {
        return sessionFactory.getCurrentSession()
                .createQuery(
                        "FROM Purchase p ORDER BY p.totalPrice DESC",
                        Purchase.class)
                .setMaxResults(10)
                .getResultList();
    }

    public long countOfPurchasesBetweenDates(Date start, Date end) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(p) FROM Purchase p WHERE p.date > :start AND p.date < :end", Long.class)
                .setParameter("start", start)
                .setParameter("end", end).getSingleResult();

    }

    public Optional<Purchase> getPurchaseByDate(Date date, User user) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Purchase p WHERE p.date = :date AND p.user = :user", Purchase.class)
                .setParameter("date", date)
                .setParameter("user", user).uniqueResultOptional();
    }

    public List<Supplier> getTopNSuppliersInPurchases(int n) {
        return sessionFactory.getCurrentSession()
                .createQuery(
                        "SELECT s FROM Supplier s JOIN s.services se JOIN se.itemServiceList its GROUP BY s.id ORDER BY COUNT(its) DESC ",
                        Supplier.class)
                .setMaxResults(n)
                .getResultList();
    }

    public Service mostDemandedService() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Service s JOIN s.itemServiceList its GROUP BY s.id ORDER BY COUNT(its) DESC",
                        Service.class)
                .uniqueResult();
    }

    public List<Service> serviceNoAddedToPurchases() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Service s WHERE s.id NOT IN (SELECT its.service.id FROM ItemService its)",
                        Service.class)
                .getResultList();
    }

    public Optional<Supplier> getSupplierByAuthorizationNumber(String authorizationNumber) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Supplier s WHERE s.authorizationNumber = :authorizationNumber", Supplier.class)
                .setParameter("authorizationNumber", authorizationNumber).uniqueResultOptional();
    }

    public Long getCountOfUsersByRoutes(Route route) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(u) FROM User u JOIN u.purchaseList p JOIN p.route r WHERE r = :route",
                        Long.class)
                .setParameter("route", route).getSingleResult();
    }
}
