package fi.sotemindit.astori.config;

import fi.sotemindit.astori.model.Potilastietojarjestelma;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class PotilastietojarjestelmaMigration implements ApplicationRunner {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Override
	public void run(ApplicationArguments args) {
		String arvot = Arrays.stream(Potilastietojarjestelma.values())
				.map(jarjestelma -> "'" + jarjestelma.name().replace("'", "''") + "'")
				.collect(Collectors.joining(", "));

		jdbcTemplate.execute(
				"ALTER TABLE asiakas_potilastietojarjestelmat "
						+ "DROP CONSTRAINT IF EXISTS "
						+ "asiakas_potilastietojarjestelmat_potilastietojarjestelma_check");
		jdbcTemplate.execute(
				"ALTER TABLE asiakas_potilastietojarjestelmat "
						+ "ADD CONSTRAINT "
						+ "asiakas_potilastietojarjestelmat_potilastietojarjestelma_check "
						+ "CHECK (potilastietojarjestelma IN (" + arvot + "))");
	}
}
