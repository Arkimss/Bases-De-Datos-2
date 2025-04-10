package unlp.info.bd2.repositories;

import org.springframework.beans.factory.annotation.Autowired;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.User;
import unlp.info.bd2.model.TourGuideUser;

import org.hibernate.SessionFactory;

import java.util.List;

public class ToursRepositoryImpl {


    @Autowired
    private static SessionFactory sessionFactory;


    public ToursRepositoryImpl() {

    };
    public void save(Object o){
        this.sessionFactory.getCurrentSession().persist(o);
    }
    public User userByUsername(String username){
        return sessionFactory.getCurrentSession().createQuery("from User u where u.username = :username", User.class).setParameter("username", username).getSingleResultOrNull();
    }

    // borrado fisico en user  y purchase bajo ciertas condiciones
    // para el find/calculos, en usuario, no importas i esta activo o  no



    public List<User> userSpendingMoreThan(float mount){
        return this.sessionFactory.getCurrentSession().createQuery("select p.user from Purchase p group by p.user having sum(p.totalPrice) > :mount", User.class).setParameter("mount", mount).getResultList();
    };
    public List<User> top5UsersMorePurchases(){
        return this.sessionFactory.getCurrentSession().createQuery("select u from User u join u.purchaseList p group by u order by count(p.id) desc", User.class).setMaxResults(5).getResultList();
    };

    public List<Purchase> allPurchasesOfUsername(String username){
        return this.sessionFactory.getCurrentSession().createQuery("from Purchase p where p.username = :username", Purchase.class).setParameter("username", username).getResultList();
    };

     //REVISAR
    public List<TourGuideUser> tourGuidesWithRating1(){
        return this.sessionFactory.getCurrentSession().createQuery("select t from Review re join re.purchase p join p.routes r.tourGuideList t where re.rating = 1",TourGuideUser.class).getResultList();
    }

    public User userById(long id) {

        return this.sessionFactory.getCurrentSession().createQuery("from User u where u.id = id", User.class).setParameter("id",id).getSingleResultOrNull();
    }


    public User updateUser(User user){
        this.sessionFactory.getCurrentSession().merge(user);
        return user;
    }

    public void deleteUser(User user){
        user.setActive(false);
        this.sessionFactory.getCurrentSession().merge(user);

    }
}
