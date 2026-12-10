package fi.sotemindit.astori.config;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PotilastietojarjestelmaMigrationTest {

	@Mock
	private JdbcTemplate jdbcTemplate;

	private PotilastietojarjestelmaMigration migration;

	@BeforeEach
	void setUp() {
		migration = new PotilastietojarjestelmaMigration();
		ReflectionTestUtils.setField(migration, "jdbcTemplate", jdbcTemplate);
	}

	@Test
	void updatesPostgresCheckConstraintToIncludeSofia() {
		migration.run(new DefaultApplicationArguments(new String[0]));

		verify(jdbcTemplate, times(2)).execute(org.mockito.ArgumentMatchers.anyString());
		verify(jdbcTemplate).execute(contains("'SOFIA'"));
	}
}
