package fi.sotemindit.astori.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class TehtavaTest {

	@Test
	void completionUpdatesCompletionDateAndReopeningClearsIt() {
		Tehtava tehtava = new Tehtava(
				"Ota yhteyttä",
				"Soita asiakkaalle",
				LocalDate.of(2026, 12, 2),
				LocalDate.of(2026, 12, 5),
				new Asiakas());

		assertFalse(tehtava.isValmis());
		assertNull(tehtava.getValmistumispaivamaara());

		tehtava.setValmis(true);
		assertTrue(tehtava.isValmis());
		assertEquals(LocalDate.now(), tehtava.getValmistumispaivamaara());

		tehtava.setValmis(false);
		assertFalse(tehtava.isValmis());
		assertNull(tehtava.getValmistumispaivamaara());
	}
}
