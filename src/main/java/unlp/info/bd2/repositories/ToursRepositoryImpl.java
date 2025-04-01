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

    public List<User> getUserSpendingMoreThan(float mount){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        float total_spent = sessionFetch.createQuery("from Purchase")
        List<User> users = sessionFetch.createQuery("from User").getResultList();
        manager.getTransaction().commit();
        return users;
    };
    public List<User> getTop5UsersMorePurchases();
    public List<TourGuideUser> getTourGuidesWithRating1();

    public List<Purchase> getAllPurchasesOfUsername(String username){
        Session sessionFetch = factory.openSession();
        manager.getTransaction().begin();
        List<Purchase> purchases = sessionFetch.createQuery("from Purchase where username = :username").setParameter("username", username).getResultList();
        manager.getTransaction().commit();
        return purchases;
    };
}
