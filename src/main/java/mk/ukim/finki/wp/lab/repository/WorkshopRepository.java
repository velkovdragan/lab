package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// findAll, findById, save, deleteById, count ... are inherited from JpaRepository
@Repository
public interface WorkshopRepository extends JpaRepository<Workshop, Long> {

    // SELECT * FROM workshops WHERE title = ?
    Optional<Workshop> findByTitle(String title);

    // SELECT * FROM workshops WHERE instructor_id = ?
    List<Workshop> findAllByInstructor_Id(Long instructorId);
}
