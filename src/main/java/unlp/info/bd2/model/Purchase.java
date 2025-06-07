package unlp.info.bd2.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Document
public class Purchase {

    @MongoId
    ObjectId id;

    @Indexed(unique = true)
    private String code;

    private float totalPrice;

    private Date date;

    @DBRef(lazy = true)
    private User user;

    @DBRef(lazy = true)
    private Route route;

    @Field(name = "review")
    private Review review;

    @Field(name = "itemServiceList")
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

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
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