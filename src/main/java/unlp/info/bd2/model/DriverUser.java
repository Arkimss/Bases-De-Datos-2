package unlp.info.bd2.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;

@Entity
@DiscriminatorValue("driver")
public class DriverUser extends User {

    @Column
    private String expedient;

    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.PERSIST) // revisar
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

    public boolean isNotAsociated() {
        return (super.isNotAsociated() & this.routes.isEmpty());
    }

    public boolean isLogical() {
        return false;
    }

    public void addRoute(Route route) {
        this.routes.add(route);
    }
}
