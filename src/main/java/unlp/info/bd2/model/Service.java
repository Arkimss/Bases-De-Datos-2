package unlp.info.bd2.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "service")
public class Service {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 60)
    private String name;

    @Column(name = "price", nullable = false)
    private float price;

    @Column(name = "description",nullable = false, length = 150)
    private String description;

    @OneToMany(mappedBy = "service", cascade = {}, fetch = FetchType.LAZY, orphanRemoval = false)
    private List<ItemService> itemServiceList;

    @ManyToOne(fetch = FetchType.EAGER, cascade = {})
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    public Service() {
    };

    public Service(String name, float price, String description, Supplier supplier) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.supplier = supplier;
        this.itemServiceList = new ArrayList<ItemService>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ItemService> getItemServiceList() {
        return itemServiceList;
    }

    public void setItemServiceList(List<ItemService> itemServiceList) {
        this.itemServiceList = itemServiceList;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public void addItemService(ItemService itemService) {
        this.itemServiceList.add(itemService);
    }
}
