package farmix.com.spring_core.dao;

import java.util.List;
import java.util.Optional;

public interface GenericDAO<T>{
    T save(T t);
    Optional<T> findById(Long id);
    List<T> findAll();
    T update(T t);
    void deleteById(Long id);

}
