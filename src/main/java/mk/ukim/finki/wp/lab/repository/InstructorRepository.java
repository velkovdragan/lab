package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// findAll, findById, save, count ... are inherited from JpaRepository
@Repository
public interface InstructorRepository extends JpaRepository<Instructor, Long> {
}
