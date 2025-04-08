package unlp.info.bd2.repositories;

import org.springframework.beans.factory.annotation.Autowired;
import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.User;
import unlp.info.bd2.model.TourGuideUser;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

public class ToursRepositoryImpl {


    @Autowired
    private static SessionFactory sessionFactory;
    //private static EntityManager manager;

    public void save(Object o){
        this.sessionFactory.getCurrentSession().persist(o);
    }
    public User userByUsername(String username){
        return sessionFactory.getCurrentSession().createQuery("from User u where u.username = :username", User.class).setParameter("username", username).getSingleResultOrNull();
    }

    // borrado fisico en user  y purchase bajo ciertas condiciones
    // para el find/calculos, en usuario, no importas i esta activo o  no

//    public ToursRepositoryImpl() {
//        final StandardServiceRegistry registry = new StandardServiceRegistryBuilder().configure().build();
//        factory = new MetadataSources(registry).buildMetadata().buildSessionFactory();
//        manager = factory.createEntityManager();
//
//    };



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
        List<User> users = sessionFetch.createQuery("select u from User u join u.purchaseList p group by u order by count(p.id) desc", User.class).setMaxResults(5).getResultList();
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



    public User updateUser(User user){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        sessionFetch.merge(user);
        manager.getTransaction().commit();
        return user;
    }

    public void delateUser(User user){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        sessionFetch.remove(user);
        manager.getTransaction().commit();
    }
}
