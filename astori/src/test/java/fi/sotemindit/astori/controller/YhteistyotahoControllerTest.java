package fi.sotemindit.astori.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fi.sotemindit.astori.model.Loki;
import fi.sotemindit.astori.model.Yhteistyotaho;
import fi.sotemindit.astori.repository.LokiRepository;
import fi.sotemindit.astori.repository.YhteistyotahoRepository;
import fi.sotemindit.astori.repository.YhteistyotahoKirjausRepository;
import fi.sotemindit.astori.model.YhteistyotahoKirjaus;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class YhteistyotahoControllerTest {

	@Mock
	private YhteistyotahoRepository yhteistyotahoRepository;

	@Mock
	private LokiRepository lokiRepository;

	@Mock
	private YhteistyotahoKirjausRepository yhteistyotahoKirjausRepository;

	@Mock
	private HttpSession session;

	private YhteistyotahoController controller;

	@BeforeEach
	void setUp() {
		controller = new YhteistyotahoController();
		ReflectionTestUtils.setField(controller, "yhteistyotahoRepository", yhteistyotahoRepository);
		ReflectionTestUtils.setField(controller, "lokiRepository", lokiRepository);
		ReflectionTestUtils.setField(controller, "yhteistyotahoKirjausRepository", yhteistyotahoKirjausRepository);
		when(session.getAttribute("kirjautunutKayttaja")).thenReturn("kayttaja");
	}

	@Test
	void savesSharedPartnerAndItsContactDetails() {
		String result = controller.lisaaYhteistyotaho(" Sote Oy ", " 040 123 4567 ",
				" info@sote.fi ", " Palveluntuottaja ", " Esimerkki Oy ", " Alueellinen kumppani ", session);

		assertEquals("redirect:/yhteistyotahot?success=created", result);
		ArgumentCaptor<Yhteistyotaho> yhteistyotahoCaptor = ArgumentCaptor.forClass(Yhteistyotaho.class);
		verify(yhteistyotahoRepository).save(yhteistyotahoCaptor.capture());
		Yhteistyotaho tallennettu = yhteistyotahoCaptor.getValue();
		assertEquals("Sote Oy", tallennettu.getNimi());
		assertEquals("040 123 4567", tallennettu.getPuhelin());
		assertEquals("info@sote.fi", tallennettu.getSahkoposti());
		assertEquals("Palveluntuottaja", tallennettu.getRooli());
		assertEquals("Esimerkki Oy", tallennettu.getYritys());
		assertEquals("Alueellinen kumppani", tallennettu.getSelite());
		verify(lokiRepository).save(any(Loki.class));
	}

	@Test
	void allowsOptionalFieldsToBeEmpty() {
		String result = controller.lisaaYhteistyotaho("Kumppani", "", "", "", "", "", session);

		assertEquals("redirect:/yhteistyotahot?success=created", result);
		ArgumentCaptor<Yhteistyotaho> yhteistyotahoCaptor = ArgumentCaptor.forClass(Yhteistyotaho.class);
		verify(yhteistyotahoRepository).save(yhteistyotahoCaptor.capture());
		Yhteistyotaho tallennettu = yhteistyotahoCaptor.getValue();
		assertNull(tallennettu.getPuhelin());
		assertNull(tallennettu.getSahkoposti());
		assertNull(tallennettu.getRooli());
		assertNull(tallennettu.getYritys());
		assertNull(tallennettu.getSelite());
	}

	@Test
	void updatesExistingPartnerDetails() {
		Yhteistyotaho yhteistyotaho = new Yhteistyotaho();
		yhteistyotaho.setId(12L);
		yhteistyotaho.setNimi("Vanha nimi");
		when(yhteistyotahoRepository.findById(12L)).thenReturn(Optional.of(yhteistyotaho));

		String result = controller.muokkaaYhteistyotaho(12L, " Uusi nimi ", " 040 555 ",
				" uusi@example.fi ", " Uusi rooli ", " Uusi yritys Oy ", " Uusi selite ", session);

		assertEquals("redirect:/yhteistyotahot?success=updated", result);
		assertEquals("Uusi nimi", yhteistyotaho.getNimi());
		assertEquals("040 555", yhteistyotaho.getPuhelin());
		assertEquals("uusi@example.fi", yhteistyotaho.getSahkoposti());
		assertEquals("Uusi rooli", yhteistyotaho.getRooli());
		assertEquals("Uusi yritys Oy", yhteistyotaho.getYritys());
		assertEquals("Uusi selite", yhteistyotaho.getSelite());
		verify(yhteistyotahoRepository).save(yhteistyotaho);
		verify(lokiRepository).save(any(Loki.class));
	}

	@Test
	void deletesExistingPartner() {
		Yhteistyotaho yhteistyotaho = new Yhteistyotaho();
		yhteistyotaho.setId(12L);
		yhteistyotaho.setNimi("Poistettava");
		when(yhteistyotahoRepository.findById(12L)).thenReturn(Optional.of(yhteistyotaho));

		String result = controller.poistaYhteistyotaho(12L, session);

		assertEquals("redirect:/yhteistyotahot?success=deleted", result);
		verify(yhteistyotahoRepository).delete(yhteistyotaho);
		verify(lokiRepository).save(any(Loki.class));
	}

	@Test
	void addsJournalEntryToExistingPartner() {
		Yhteistyotaho yhteistyotaho = new Yhteistyotaho();
		yhteistyotaho.setId(12L);
		yhteistyotaho.setNimi("Yhteistyökumppani");
		when(yhteistyotahoRepository.findById(12L)).thenReturn(Optional.of(yhteistyotaho));

		String result = controller.lisaaKirjaus(12L, " Sovittu yhteydenotto ", session);

		assertEquals("redirect:/yhteistyotahot?success=kirjaus", result);
		ArgumentCaptor<YhteistyotahoKirjaus> kirjausCaptor =
				ArgumentCaptor.forClass(YhteistyotahoKirjaus.class);
		verify(yhteistyotahoKirjausRepository).save(kirjausCaptor.capture());
		YhteistyotahoKirjaus tallennettu = kirjausCaptor.getValue();
		assertEquals("Sovittu yhteydenotto", tallennettu.getTeksti());
		assertEquals("kayttaja", tallennettu.getKayttajatunnus());
		assertEquals(yhteistyotaho, tallennettu.getYhteistyotaho());
		verify(lokiRepository).save(any(Loki.class));
	}
}
