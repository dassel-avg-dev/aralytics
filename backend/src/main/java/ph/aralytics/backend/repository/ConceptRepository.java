package ph.aralytics.backend.repository;

import java.util.Locale;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ph.aralytics.backend.domain.Concept;

public interface ConceptRepository extends JpaRepository<Concept, Long> {

    Optional<Concept> findByNameIgnoreCase(String name);

    default Concept findOrCreateByName(String name) {
        String canonical = name.trim().toLowerCase(Locale.ROOT);
        return findByNameIgnoreCase(canonical).orElseGet(() -> {
            Concept created = new Concept();
            created.setName(canonical);
            return save(created);
        });
    }
}
