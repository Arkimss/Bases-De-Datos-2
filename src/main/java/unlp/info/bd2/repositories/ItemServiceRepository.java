package unlp.info.bd2.repositories;

import unlp.info.bd2.model.ItemService;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemServiceRepository extends MongoRepository<ItemService, ObjectId> {

}
