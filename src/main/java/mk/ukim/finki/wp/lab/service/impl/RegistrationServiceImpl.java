package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationServiceImpl implements RegistrationService {
    private final RegistrationRepository registrationRepository;
    private final WorkshopRepository workshopRepository;

    public RegistrationServiceImpl(RegistrationRepository registrationRepository, WorkshopRepository workshopRepository) {
        this.registrationRepository = registrationRepository;
        this.workshopRepository = workshopRepository;
    }

    // Both writes (fewer free seats + new registration) succeed together or not at all.
    @Override
    @Transactional
    public Registration register(String workshopTitle,
                                 String participantName,
                                 String participantEmail,
                                 int numberOfSeats) {
        if (workshopTitle == null || workshopTitle.isEmpty() ||
                participantName == null || participantName.isEmpty() ||
                participantEmail == null || participantEmail.isEmpty() ||
                numberOfSeats < 1) {
            throw new IllegalArgumentException();
        }

        Workshop workshop = workshopRepository.findByTitle(workshopTitle)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        if (numberOfSeats > workshop.getCapacity()) {
            throw new IllegalArgumentException("Not enough free seats");
        }

        workshop.setCapacity(workshop.getCapacity() - numberOfSeats);
        workshopRepository.save(workshop);

        Registration registration = new Registration(
                workshop,
                participantName,
                participantEmail,
                numberOfSeats
        );

        return registrationRepository.save(registration);
    }
}
