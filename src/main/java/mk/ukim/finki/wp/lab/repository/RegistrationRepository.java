package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// save, findAll ... are inherited from JpaRepository
@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    // DELETE FROM registrations WHERE workshop_id = ?
    // (needed before deleting a workshop, because registrations point to it with a foreign key)
    void deleteAllByWorkshop_Id(Long workshopId);
}
