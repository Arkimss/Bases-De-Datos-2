package unlp.info.bd2.repositories;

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

    private static SessionFactory factory;
    private static EntityManager manager;



    public ToursRepositoryImpl() {
        final StandardServiceRegistry registry = new StandardServiceRegistryBuilder().configure().build();
        factory = new MetadataSources(registry).buildMetadata().buildSessionFactory();
        manager = factory.createEntityManager();

    };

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

    };
//    public List<TourGuideUser> getTourGuidesWithRating1();

    public List<Purchase> AllPurchasesOfUsername(String username){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        List<Purchase> purchases = sessionFetch.createQuery("from Purchase p where p.username = :username", Purchase.class).setParameter("username", username).getResultList();
        manager.getTransaction().commit();
        return purchases;
    };
}
