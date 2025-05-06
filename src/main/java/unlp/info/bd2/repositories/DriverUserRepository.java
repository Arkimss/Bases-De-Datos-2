package unlp.info.bd2.repositories;

import org.springframework.data.jpa.repository.Query;
import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.DriverUser;
import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Stop;
import unlp.info.bd2.model.TourGuideUser;
import unlp.info.bd2.utils.ToursException;
import org.hibernate.exception.ConstraintViolationException;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.User;

import java.awt.print.Pageable;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import unlp.info.bd2.model.Supplier;
import org.springframework.data.repository.CrudRepository;

public interface DriverUserRepository extends CrudRepository<DriverUser, Long> {

    //DriverUser getDriverUserWithMoreRoutes();

    //consultar si no deberia ir el optional
    DriverUser findFirstByRoutesEmpty();




}
