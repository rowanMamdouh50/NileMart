package org.route.repository;

//import org.yaml.snakeyaml.events.Event;
import java.util.List;
import java.util.Optional;

//generic repo fro all (contract)

interface BasicRepository<T, ID> {
    List<T> findAll();
    Optional<T> findById(ID id);
    T save(T entity);
}
