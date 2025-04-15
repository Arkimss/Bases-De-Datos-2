package unlp.info.bd2.repositories;

import java.util.List;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;
import unlp.info.bd2.model.TourGuideUser;
import unlp.info.bd2.utils.ToursException;
import org.hibernate.exception.ConstraintViolationException;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.User;
import java.util.Date;
import unlp.info.bd2.model.Supplier;

@Repository
public class ToursRepositoryImpl {

        @Autowired
        private SessionFactory sessionFactory;

        public ToursRepositoryImpl() {
        };

        public void save(Object o) throws ToursException {
                try {
                        sessionFactory.getCurrentSession().persist(o);
                } catch (ConstraintViolationException e) {
                        throw new ToursException("Constraint Violation");
                } catch (Exception e) {
                        throw new ToursException("Error al guardar el objeto");
                }
        }

        public User userByUsername(String username) {
                return sessionFactory.getCurrentSession()
                                .createQuery("from User u where u.username = :username", User.class)
                                .setParameter("username", username).getSingleResultOrNull();
        }

        public List<User> userSpendingMoreThan(float mount) {
                return sessionFactory.getCurrentSession()
                                .createQuery("select distinct p.user from Purchase p where p.totalPrice >= :mount",
                                                User.class)
                                .setParameter("mount", mount).getResultList();
        };

        public List<User> top5UsersMorePurchases() {
                return sessionFactory.getCurrentSession()
                                .createQuery("from User u order by size(u.purchaseList) desc", User.class)
                                .setMaxResults(5)
                                .getResultList();
        };

        public List<Purchase> allPurchasesOfUsername(String username) {
                return sessionFactory.getCurrentSession()
                                .createQuery("from Purchase p where p.user.username = :username", Purchase.class)
                                .setParameter("username", username).getResultList();
        };

        // REVISAR
        public List<TourGuideUser> tourGuidesWithRating1() {
                return sessionFactory.getCurrentSession().createQuery(
                                "select distinct t from Review re join re.purchase p join p.route r join r.tourGuideList t where re.rating = 1", // no
                                                                                                                                                 // hace
                                                                                                                                                 // falta
                                                                                                                                                 // el
                                                                                                                                                 // distinct
                                                                                                                                                 // no?
                                TourGuideUser.class).getResultList(); // puedo retornan la lista de guias directamente?
        }

        public User userById(long id) {

                return sessionFactory.getCurrentSession().createQuery("from User u where u.id = :id", User.class)
                                .setParameter("id", id).getSingleResultOrNull();
        }

        public Optional<Purchase> getPurchaseByCode(String code) {
                Purchase p = sessionFactory.getCurrentSession()
                                .createQuery("FROM Purchase p WHERE p.code = :code", Purchase.class)
                                .setParameter("code", code)
                                .uniqueResult();
                return Optional.ofNullable(p); // Retorna un Optional<Purchase> para evitar NullPointerException
        }

        public void delete(Object object) {
                sessionFactory.getCurrentSession().remove(object);
        }

        public void update(Object object) throws ToursException {
                try {
                        sessionFactory.getCurrentSession().merge(object);
                } catch (ConstraintViolationException e) {
                        throw new ToursException("Constraint Violation");
                } catch (Exception e) {
                        throw new ToursException("Error al guardar el objeto");
                }
        }

        // PREGUNTAR
        public List<Purchase> Top10MoreExpensivePurchasesInServices() {
                return sessionFactory.getCurrentSession()
                                .createQuery(
                                                "FROM Purchase p WHERE size(p.itemServiceList) > 0 ORDER BY p.totalPrice DESC",
                                                Purchase.class)
                                .setMaxResults(10)
                                .getResultList();
        }

        public long countOfPurchasesBetweenDates(Date start, Date end) {
                return sessionFactory.getCurrentSession()
                                .createQuery("SELECT COUNT(p) FROM Purchase p WHERE p.date >= :start AND p.date <= :end",
                                                Long.class)
                                .setParameter("start", start)
                                .setParameter("end", end).getSingleResult();

        }

        public Supplier getSupplierById(Long id) {
                return sessionFactory.getCurrentSession()
                                .createQuery("from Supplier s where s.id = :id", Supplier.class)
                                .setParameter("id", id).getSingleResultOrNull();
        };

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
                                .createQuery("SELECT s FROM Service s JOIN s.itemServiceList its GROUP BY s.id ORDER BY SUM(its.quantity) DESC",
                                                Service.class)
                                .setMaxResults(1)
                                .getSingleResult();

        }

        public List<Service> serviceNoAddedToPurchases() {
                return sessionFactory.getCurrentSession()
                                .createQuery("FROM Service s WHERE s.id NOT IN (SELECT its.service.id FROM ItemService its)",
                                                Service.class)
                                .getResultList();
        }

        public Optional<Supplier> getSupplierByAuthorizationNumber(String authorizationNumber) {
                return sessionFactory.getCurrentSession()
                                .createQuery("FROM Supplier s WHERE s.authorizationNumber = :authorizationNumber",
                                                Supplier.class)
                                .setParameter("authorizationNumber", authorizationNumber).uniqueResultOptional();
        }

        public Long getCountOfUsersByRoutes(Route route) {
                return sessionFactory.getCurrentSession()
                                .createQuery("SELECT COUNT(u) FROM User u JOIN u.purchaseList p JOIN p.route r WHERE r = :route",
                                                Long.class)
                                .setParameter("route", route).getSingleResult();
        }

        public Route findRouteById(Long id) {
                return sessionFactory.getCurrentSession().createQuery("FROM Route r WHERE r.id = :id", Route.class)
                                .setParameter("id", id).getSingleResultOrNull();
        }

        public Service findServiceById(Long id) {
                return sessionFactory.getCurrentSession().createQuery("FROM Service s WHERE s.id = :id", Service.class)
                                .setParameter("id", id).getSingleResultOrNull();
        }

        public List<Stop> findStopsByNameStart(String name) {
                return sessionFactory.getCurrentSession().createQuery("FROM Stop s WHERE s.name LIKE :name", Stop.class)
                                .setParameter("name", name + "%").getResultList();
        }

        public List<Route> findRoutesBelowPrice(float price) {
                return sessionFactory.getCurrentSession()
                                .createQuery("FROM Route r WHERE r.price < :price", Route.class)
                                .setParameter("price", price).getResultList();
        }

        public DriverUser findDriverByUsername(String username) {
                return sessionFactory.getCurrentSession()
                                .createQuery("FROM DriverUser d WHERE d.username = :username", DriverUser.class)
                                .setParameter("username", username).getSingleResultOrNull();
        }

        public TourGuideUser findTourGuideByUsername(String username) {
                return sessionFactory.getCurrentSession()
                                .createQuery("FROM TourGuideUser t WHERE t.username = :username", TourGuideUser.class)
                                .setParameter("username", username).getSingleResultOrNull();
        }

        public Service findServiceByNameAndSupplierId(String name, Long id) {
                return sessionFactory.getCurrentSession()
                                .createQuery("SELECT se FROM Service se JOIN se.supplier su WHERE se.name = :name AND su.id = :id",
                                                Service.class)
                                .setParameter("id", id).setParameter("name", name).getSingleResultOrNull();
        }

        public Integer getMaxStopOfRoutes() {
                return sessionFactory.getCurrentSession()
                                .createQuery("SELECT size(r.stops) FROM Route r ORDER BY size(stops) DESC",
                                                Integer.class)
                                .setMaxResults(1)
                                .getSingleResult();
        }

        public List<Route> getRoutesWithStop(Stop stop) {
                return sessionFactory.getCurrentSession()
                                .createQuery("SELECT r FROM Route r JOIN r.stops s WHERE s = :stop ", Route.class)
                                .setParameter("stop", stop).getResultList();
        }

        public List<Route> getRoutsNotSell() {
                return sessionFactory.getCurrentSession()
                                .createQuery("SELECT r FROM Route r LEFT JOIN Purchase p ON r = p.route WHERE p.id IS NULL",
                                                Route.class)
                                .getResultList();
        }

        public List<Route> getTop3RoutesWithMaxRating() {
                return sessionFactory.getCurrentSession()
                                .createQuery("SELECT p.route FROM Purchase p GROUP BY p.route ORDER BY AVG(p.review.rating) DESC",
                                                Route.class)
                                .setMaxResults(3).getResultList();
        }
}
