package repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T> {

    void save(T item);

    Optional<T> findById(String id);

    List<T> findAll();

    boolean delete(String id);

    boolean exists(String id);
}
