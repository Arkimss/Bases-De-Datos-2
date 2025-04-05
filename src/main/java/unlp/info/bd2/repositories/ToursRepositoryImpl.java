package unlp.info.bd2.repositories;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;

public class ToursRepositoryImpl {

    private EntityManager manager;

    public ToursRepositoryImpl(EntityManager manager) {
        this.manager = manager;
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
