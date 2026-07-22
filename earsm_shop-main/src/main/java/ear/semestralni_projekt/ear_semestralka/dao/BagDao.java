package ear.semestralni_projekt.ear_semestralka.dao;

import ear.semestralni_projekt.ear_semestralka.model.Bag;
import ear.semestralni_projekt.ear_semestralka.model.User;
import jakarta.persistence.NoResultException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class BagDao extends BaseDao<Bag>{
    public BagDao() {
        super(Bag.class);
    }

    public Optional<Bag> findByOwner(User owner) {
        try {
            return Optional.ofNullable(
                    entityManager.createQuery("SELECT c FROM Bag c WHERE c.owner = :owner", Bag.class)
                            .setParameter("owner", owner)
                            .getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

}
