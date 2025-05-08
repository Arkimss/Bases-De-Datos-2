package unlp.info.bd2.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity

public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "code", unique = true, length = 255)
    private String code;

    @Column(name = "total_price", nullable = false)
    private float totalPrice;

    @Column(name = "date", nullable = true)
    private Date date;

    @ManyToOne(fetch = FetchType.EAGER, cascade = {})
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(cascade = {}, fetch = FetchType.EAGER)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @OneToOne( mappedBy = "purchase", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST, CascadeType.MERGE , CascadeType.REMOVE }, orphanRemoval = true)
    @JoinColumn(name = "review_id", nullable = true)
    private Review review;

    // En 2 de la consultas del repositorio, se necesitan valores de los its
    @OneToMany(mappedBy = "purchase", fetch = FetchType.EAGER, cascade = { CascadeType.PERSIST, CascadeType.REMOVE }, orphanRemoval = true)
    private List<ItemService> itemServiceList;

    public Purchase() {
    }

    public Purchase(String code, Date date, Route route, User user) {
        this(code, route, user); // Uso el segundo constructor para los atributos comunes
        this.date = date;
    }

    public Purchase(String code, Route route, User user) {
        this.code = code;
        this.totalPrice = route.getPrice();
        this.user = user;
        this.route = route;
        this.itemServiceList = new ArrayList<ItemService>();
        this.review = null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public float getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(float totalPrice) {
        this.totalPrice = totalPrice;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    public Review getReview() {
        return review;
    }

    public void setReview(Review review) {
        this.review = review;
    }

    public List<ItemService> getItemServiceList() {
        return itemServiceList;
    }

    public void setItemServiceList(List<ItemService> itemServiceList) {
        this.itemServiceList = itemServiceList;
    }

    public void addItemService(ItemService itemService) {
        this.itemServiceList.add(itemService);
        this.setTotalPrice(this.getTotalPrice() + itemService.getPrice());
    }
}