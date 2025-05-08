package unlp.info.bd2.repositories;

import unlp.info.bd2.model.ItemService;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemServiceRepository extends CrudRepository<ItemService, Long> {
    
}
