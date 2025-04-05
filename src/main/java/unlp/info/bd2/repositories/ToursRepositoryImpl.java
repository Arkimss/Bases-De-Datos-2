package unlp.info.bd2.repositories;

import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Review;

import java.util.Optional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import jakarta.persistence.*;
import unlp.info.bd2.model.Purchase;

public class ToursRepositoryImpl {

    private static SessionFactory factory;

    ToursRepositoryImpl() {
        // Cargar la configuración de Hibernate desde el archivo hibernate.cfg.xml
        final StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .configure("hibernate.cfg.xml") // Cargar la configuración de Hibernate
                .build();
        factory = new MetadataSources(registry).buildMetadata().buildSessionFactory();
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
}
