package unlp.info.bd2.repositories;

import unlp.info.bd2.model.DriverUser;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DriverUserRepository extends CrudRepository<DriverUser, Long> {

    DriverUser findFirstByRoutesEmpty();

    DriverUser findByUsername(String username);



}
