package itses.edu.marg.gymcontrol.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import itses.edu.marg.gymcontrol.model.Plan;

// [REQUISITO - CRUD] MongoRepository da save/findById/findAll/deleteById para la colección planes.
public interface PlanRepository extends MongoRepository<Plan, String> {

    boolean existsByNombre(String nombre);
}
