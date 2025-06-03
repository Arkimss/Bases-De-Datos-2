package unlp.info.bd2.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;
import org.springframework.data.mongodb.core.mapping.DBRef;

@Document(collection = "users")
@TypeAlias("driver")
public class DriverUser extends User {


    private String expedient;

    @DBRef(lazy = true)
    private List<Route> routes;

    public DriverUser(String username, String password, String fullName, String email, Date birthdate,
            String phoneNumber, String expedient) {
        super(username, password, fullName, email, birthdate, phoneNumber);
        this.expedient = expedient;
        this.routes = new ArrayList<Route>();
    }

    public DriverUser() {
    };

    public String getExpedient() {
        return expedient;
    }

    public void setExpedient(String expedient) {
        this.expedient = expedient;
    }

    public List<Route> getRoutes() {
        return routes;
    }

    public void setRouts(List<Route> routs) {
        this.routes = routs;
    }

    public boolean deleteCondition() {
        return (this.routes.isEmpty());
    }

    public void addRoute(Route route) {
        this.routes.add(route);
    }
}
