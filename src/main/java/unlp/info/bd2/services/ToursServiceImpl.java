package unlp.info.bd2.services;

import java.util.Date;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import unlp.info.bd2.model.Route;
import unlp.info.bd2.model.Service;
import unlp.info.bd2.model.ItemService;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Review;
import unlp.info.bd2.model.User;
import unlp.info.bd2.repositories.ToursRepositoryImpl;
import unlp.info.bd2.utils.ToursException;

public class ToursServiceImpl implements ToursService {

    private ToursRepositoryImpl repository;

    public Purchase createPurchase(String code, Route route, User user) throws ToursException {
        Purchase purchase = new Purchase(code, user, route);
        repository.savePurchase(purchase);
        return purchase;
    }

    public Purchase createPurchase(String code, Date date, Route route, User user) throws ToursException {
        Purchase purchase = new Purchase(code, date, user, route);
        repository.savePurchase(purchase);
        return purchase;
    }

    public Optional<Purchase> getPurchaseByCode(String code) {
        return repository.getPurchaseByCode(code);
    }

    public void deletePurchase(Purchase purchase) throws ToursException {
        repository.deletePurchase(purchase);
    }

    public Review addReviewToPurchase(int rating, String comment, Purchase purchase) throws ToursException {
        Review review = new Review(rating, comment, purchase);
        purchase.setReview(review);
        repository.saveReview(review); // Guardar la reseña en la base de datos y actualiza el purchase recibido.
        return review;
    }

    public ItemService addItemToPurchase(Service service, int quantity, Purchase purchase) throws ToursException {
        ItemService itemService = new ItemService(quantity, purchase, service);
        purchase.addItemService(itemService);
        repository.saveItemService(itemService); // Guardar el ItemService en la base de datos y actualiza el purchase
                                                 // recibido.
        return itemService;

    }

}
