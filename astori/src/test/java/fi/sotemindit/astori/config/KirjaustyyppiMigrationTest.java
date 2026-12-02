package fi.sotemindit.astori.config;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fi.sotemindit.astori.repository.KirjausRepository;
import fi.sotemindit.astori.repository.KirjaustyyppiRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class KirjaustyyppiMigrationTest {

    @Mock
    private KirjaustyyppiRepository kirjaustyyppiRepository;

    @Mock
    private KirjausRepository kirjausRepository;

    private KirjaustyyppiMigration migration;

    @BeforeEach
    void setUp() {
        migration = new KirjaustyyppiMigration();
        ReflectionTestUtils.setField(migration, "kirjaustyyppiRepository", kirjaustyyppiRepository);
        ReflectionTestUtils.setField(migration, "kirjausRepository", kirjausRepository);
    }

    @Test
    void doesNotRecreateGeneralTypeWhenNoLegacyTypeExists() {
        when(kirjaustyyppiRepository.findByNimiIgnoreCase("Yleinen")).thenReturn(Optional.empty());
        when(kirjaustyyppiRepository.findByNimiIgnoreCase("Yleinen merkintä")).thenReturn(Optional.empty());
        when(kirjaustyyppiRepository.findByNimiIgnoreCase("Normaali")).thenReturn(Optional.empty());
        when(kirjaustyyppiRepository.findByNimiIgnoreCase("Normaali merkintä")).thenReturn(Optional.empty());

        migration.run(new DefaultApplicationArguments(new String[0]));

        verify(kirjaustyyppiRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verify(kirjausRepository, never()).findAll();
    }
}
