package com.transithub.location.repository;

import com.transithub.location.entity.Location;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class LocationRepositoryTest {

    @Autowired
    private LocationRepository locationRepository;

    @Test
    @DisplayName("Should save location with aliases and find by normalized alias")
    void testSaveAndFindByAlias() {
        Location location = Location.builder()
                .code("SGN")
                .name("TP. Hồ Chí Minh")
                .province("Hồ Chí Minh")
                .build();
        location.addAlias("Sài Gòn", "sai gon");
        location.addAlias("TPHCM", "tphcm");

        Location savedLocation = locationRepository.save(location);
        assertThat(savedLocation.getId()).isNotNull();

        Optional<Location> foundByAlias = locationRepository.findByNormalizedAlias("sai gon");
        assertThat(foundByAlias).isPresent();
        assertThat(foundByAlias.get().getName()).isEqualTo("TP. Hồ Chí Minh");
    }
}
