package app.persistence;

import java.util.List;

public interface IDAO<T, ID> {

    T create(T dto);

    T findById(ID id);

    List<T> findAll();

    T update(T dto);

    /**
     * @return true if an entity was deleted, false if not found
     */
    boolean delete(ID id);
}
