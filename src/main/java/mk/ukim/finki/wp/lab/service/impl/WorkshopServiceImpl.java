package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final InstructorRepository instructorRepository;
    private final RegistrationRepository registrationRepository;

    public WorkshopServiceImpl(WorkshopRepository workshopRepository,
                               InstructorRepository instructorRepository,
                               RegistrationRepository registrationRepository) {
        this.workshopRepository = workshopRepository;
        this.instructorRepository = instructorRepository;
        this.registrationRepository = registrationRepository;
    }

    @Override
    public List<Workshop> listAll() {
        // A database returns rows in no guaranteed order, so sort by id to keep the list stable.
        return workshopRepository.findAll(Sort.by("id"));
    }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {
        // Same logic as before, now filtering the workshops loaded from the database with Java Streams.
        return listAll().stream()
                .filter(w -> text == null || text.isEmpty()
                        || w.getTitle().toLowerCase().contains(text.toLowerCase())
                        || w.getCategory().toLowerCase().contains(text.toLowerCase()))
                .filter(w -> maxPrice == null || w.getPrice() <= maxPrice)
                .toList();
    }

    @Override
    public List<Workshop> findAllByInstructor(Long instructorId) {
        return workshopRepository.findAllByInstructor_Id(instructorId);
    }

    @Override
    public Optional<Workshop> findById(Long id) {
        return workshopRepository.findById(id);
    }

    @Override
    public Workshop create(String title, String category, Double price, Integer capacity, Long instructorId) {
        validate(title, category, price, capacity);

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));

        Workshop workshop = new Workshop(title, category, price, capacity, instructor);
        return workshopRepository.save(workshop);   // INSERT - the database generates the id
    }

    @Override
    public Workshop update(Long id, String title, String category, Double price, Integer capacity, Long instructorId) {
        validate(title, category, price, capacity);

        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));

        workshop.setTitle(title);
        workshop.setCategory(category);
        workshop.setPrice(price);
        workshop.setCapacity(capacity);
        workshop.setInstructor(instructor);

        return workshopRepository.save(workshop);   // UPDATE - the id already exists
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        // Registrations reference the workshop (foreign key), so delete them first,
        // otherwise the database refuses to delete a workshop that has registrations.
        registrationRepository.deleteAllByWorkshop_Id(id);
        workshopRepository.deleteById(id);
    }

    private void validate(String title, String category, Double price, Integer capacity) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be empty");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category must not be empty");
        }
        if (price == null || price < 0) {
            throw new IllegalArgumentException("Price must be zero or positive");
        }
        if (capacity == null || capacity < 0) {
            throw new IllegalArgumentException("Capacity must be zero or positive");
        }
    }
}
