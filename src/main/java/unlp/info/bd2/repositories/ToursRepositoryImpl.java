package unlp.info.bd2.repositories;

import java.util.List;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;

import unlp.info.bd2.model.ItemService;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Review;
import unlp.info.bd2.utils.ToursException;

public class ToursRepositoryImpl {

    @Autowired
    private static SessionFactory sessionFactory;

    public ToursRepositoryImpl() {
    }

    public void save(Object object) {
        sessionFactory.getCurrentSession().persist(object);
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

}
