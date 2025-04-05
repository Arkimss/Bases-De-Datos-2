package unlp.info.bd2.repositories;

import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.ItemService;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.User;
import unlp.info.bd2.model.TourGuideUser;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Review;

import java.util.Optional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import unlp.info.bd2.model.Purchase;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;

public class ToursRepositoryImpl {

    private static SessionFactory factory;
    private static EntityManager manager;



    public ToursRepositoryImpl() {
        final StandardServiceRegistry registry = new StandardServiceRegistryBuilder().configure().build();
        factory = new MetadataSources(registry).buildMetadata().buildSessionFactory();
        manager = factory.createEntityManager();

    };

    public void saveUser(User user){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        sessionFetch.persist(user);
        manager.getTransaction().commit();
    }

    public void saveDriverUser(DriverUser driverUser){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        sessionFetch.persist(driverUser);
        manager.getTransaction().commit();
    }

    public void saveTourGuideUser(TourGuideUser tourGuideUser){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        sessionFetch.persist(tourGuideUser);
        manager.getTransaction().commit();
    }

    public List<User> userSpendingMoreThan(float mount){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        List<User> users = sessionFetch.createQuery("select p.user from Purchase p group by p.user having sum(p.totalPrice) > :mount", User.class).setParameter("mount", mount).getResultList();
        manager.getTransaction().commit();
        return users;
    };
    public List<User> top5UsersMorePurchases(){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        List<User> users = sessionFetch.createQuery("select u from User u join u.purchaseList p group by u order by count(p.id) desc", User.class).setMaxResults(5).getResultList()
        manager.getTransaction().commit();
        return users;
    };

    public List<Purchase> allPurchasesOfUsername(String username){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        List<Purchase> purchases = sessionFetch.createQuery("from Purchase p where p.username = :username", Purchase.class).setParameter("username", username).getResultList();
        manager.getTransaction().commit();
        return purchases;
    };

     //REVISAR
    public List<TourGuideUser> tourGuidesWithRating1(){
        Session sessionFetch = factory.openSession();
        List<TourGuideUser> tourGuideUsers = sessionFetch.createQuery("select t from TourGuideUser join t.routes r join r.purchases p join p.review re where re.rating = 1",TourGuideUser.class)
        return tourGuideUsers;
    }

    public User userById(long id) {
        User user = null;
        try {
            Session sessionFetch = factory.openSession();
            user = sessionFetch.find(User.class, id);
        } catch (Exception e){
            System.out.println(e.getMessage());
        }
        return user;
    }

    public User userByUsername(String username){
        User user = null;
        try {
            Session sessionFetch = factory.openSession();
            user = sessionFetch.find(User.class, username);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        return user;
    }

    public User updateUser(User user){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        sessionFetch.merge(user);
        manager.getTransaction().commit();
        return user;
    }
    
    public void deleteUser(User user){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        sessionFetch.remove(user);
        manager.getTransaction().commit();
    }

    public void savePurchase(Purchase purchase) {
        // Implementación para guardar la compra en la base de datos
        Session session = factory.openSession();
        session.beginTransaction();
        session.persist(purchase);
        session.getTransaction().commit();
        session.close();

    }

    public Optional<Purchase> getPurchaseByCode(String code) {
        Session session = factory.openSession();
        session.beginTransaction();
        Purchase purchase = session.createQuery("FROM Purchase WHERE code = :code", Purchase.class)
                .setParameter("code", code).uniqueResult();
        session.getTransaction().commit();
        session.close();
        return Optional.ofNullable(purchase); // Retorna un Optional<Purchase> para evitar NullPointerException
    }

    public void deletePurchase(Purchase purchase) {
        Session session = factory.openSession();
        session.beginTransaction();
        session.remove(purchase);
        session.getTransaction().commit();
        session.close();
    }

    public void saveReview(Review review) {
        Session session = factory.openSession();
        session.beginTransaction();
        session.persist(review);
        session.merge(review.getPurchase()); // Actualiza la compra en la base de datos
        session.getTransaction().commit();
        session.close();
    }

    public void saveItemService(ItemService itemService) {
        Session session = factory.openSession();
        session.beginTransaction();
        session.persist(itemService);
        session.merge(itemService.getPurchase()); // Actualiza la compra en la base de datos
        session.getTransaction().commit();
        session.close();
    }

    public void saveObject(Object object) {
        manager.persist(object);
    }

    public <T> Optional<T> getObjectById(Class<T> entityClass, Long id) {
        return Optional.ofNullable(manager.find(entityClass, id));
    }

    public List<Stop> getStopsByNameStart(String name) {
        return manager.createQuery("FROM stops s WHERE s.name LIKE :name", Stop.class).
        setParameter("name", name + "%").getResultList();
    } 
}

