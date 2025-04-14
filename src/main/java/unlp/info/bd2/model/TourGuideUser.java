package unlp.info.bd2.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;

@Entity
@DiscriminatorValue("guide")
public class TourGuideUser extends User {

    @Column
    private String education;

    @ManyToMany(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    private List<Route> routes;

    public TourGuideUser() {
    };

    public TourGuideUser(String username, String password, String fullName, String email, Date birthdate,
            String phoneNumber, String education) {
        super(username, password, fullName, email, birthdate, phoneNumber);
        this.education = education;
        this.routes = new ArrayList<Route>();
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public List<Route> getRoutes() {
        return routes;
    }

    public void setRoutes(List<Route> routes) {
        this.routes = routes;
    }

    public boolean isNotAsociated() {
        return (super.isNotAsociated() && this.routes.isEmpty());
    }

    public boolean isLogical() {
        return false;
    }

    public void addRoute(Route route) {
        this.routes.add(route);
    }

}
