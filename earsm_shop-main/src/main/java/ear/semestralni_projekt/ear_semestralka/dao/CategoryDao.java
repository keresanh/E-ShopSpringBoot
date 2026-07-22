package ear.semestralni_projekt.ear_semestralka.dao;

import ear.semestralni_projekt.ear_semestralka.model.Category;
import org.springframework.stereotype.Repository;

@Repository
public class CategoryDao extends BaseDao<Category>{

    public CategoryDao() {
        super(Category.class);
    }
}
