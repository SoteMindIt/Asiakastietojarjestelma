package fi.sotemindit.astori.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TarjousTest {

	@Test
	void groupsNetTaxAndGrossTotalsByPricingUnit() {
		Tarjous tarjous = new Tarjous();
		tarjous.lisaaRivi(new TarjousRivi(
				"Asiantuntijapalvelu", new BigDecimal("2"), new BigDecimal("15"),
				TuoteYksikko.TUNTI, new BigDecimal("25.5"), tarjous));
		tarjous.lisaaRivi(new TarjousRivi(
				"Lisätyö", BigDecimal.ONE, new BigDecimal("10"),
				TuoteYksikko.TUNTI, new BigDecimal("25.5"), tarjous));
		tarjous.lisaaRivi(new TarjousRivi(
				"Kuukausipalvelu", BigDecimal.ONE, new BigDecimal("20"),
				TuoteYksikko.KK, new BigDecimal("25.5"), tarjous));

		Tarjous.YksikkoYhteenveto tuntiYhteenveto =
				tarjous.getYksikkoYhteenvedot().get(TuoteYksikko.TUNTI);

		assertEquals(new BigDecimal("40"), tuntiYhteenveto.getVerotonYhteensa());
		assertEquals(new BigDecimal("10.20"), tuntiYhteenveto.getAlvYhteensa());
		assertEquals(new BigDecimal("50.20"), tuntiYhteenveto.getVerollinenYhteensa());
		assertEquals(new BigDecimal("20"), tarjous.getYksikkoYhteenvedot()
				.get(TuoteYksikko.KK).getVerotonYhteensa());
	}
}
