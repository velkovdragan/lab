package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataHolder {

    private final InstructorRepository instructorRepository;
    private final WorkshopRepository workshopRepository;

    public DataHolder(InstructorRepository instructorRepository, WorkshopRepository workshopRepository) {
        this.instructorRepository = instructorRepository;
        this.workshopRepository = workshopRepository;
    }

    @PostConstruct
    public void init() {
        // Insert only into empty tables, so PostgreSQL does not get duplicates on every restart.

        // 1. Instructors first - workshops need them.
        if (instructorRepository.count() == 0) {
            instructorRepository.saveAll(List.of(
                    new Instructor("Ana", "Petrovska", "ana@finki.mk", "Programming"),
                    new Instructor("Marko", "Jovanov", "marko@finki.mk", "Artificial Intelligence"),
                    new Instructor("Elena", "Stojanova", "elena@finki.mk", "Design")
            ));
        }

        // 2. Workshops, each linked to an instructor that is already saved (it has an id).
        if (workshopRepository.count() == 0) {
            List<Instructor> instructors = instructorRepository.findAll(Sort.by("id"));
            Instructor i1 = instructors.get(0);
            Instructor i2 = instructors.get(1);
            Instructor i3 = instructors.get(2);

            workshopRepository.saveAll(List.of(
                    new Workshop("Java Basics", "Programming", 1200.0, 20, i1),
                    new Workshop("Web Development", "Programming", 1500.0, 15, i2),
                    new Workshop("Python for Beginners", "Programming", 1000.0, 25, i3),
                    new Workshop("Introduction to AI", "Artificial Intelligence", 2000.0, 12, i1),
                    new Workshop("Machine Learning", "Artificial Intelligence", 2500.0, 0, i2),
                    new Workshop("Graphic Design", "Design", 1300.0, 18, i3),
                    new Workshop("UI/UX Fundamentals", "Design", 1700.0, 10, i1),
                    new Workshop("Cybersecurity Basics", "Security", 1800.0, 20, i2),
                    new Workshop("Database Management", "Databases", 1400.0, 15, i3),
                    new Workshop("Mobile App Development", "Programming", 2200.0, 8, i1)
            ));
        }
    }
}
