package fi.sotemindit.astori.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import fi.sotemindit.astori.model.Muistiinpano;
import fi.sotemindit.astori.repository.MuistiinpanoRepository;
import jakarta.servlet.http.HttpSession;

@ExtendWith(MockitoExtension.class)
class MuistiinpanoControllerTest {

	@Mock
	private MuistiinpanoRepository muistiinpanoRepository;

	@Mock
	private HttpSession session;

	private MuistiinpanoController controller;

	@BeforeEach
	void setUp() {
		controller = new MuistiinpanoController();
		ReflectionTestUtils.setField(controller, "muistiinpanoRepository", muistiinpanoRepository);
		when(session.getAttribute("kirjautunutKayttaja")).thenReturn("kayttaja");
	}

	@Test
	void createsNoteWithSelectedDate() {
		when(muistiinpanoRepository.save(any(Muistiinpano.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		String result = controller.lisaaMuistiinpano(
				"Muistettavaa", LocalDate.of(2026, 12, 2), session);

		assertEquals("redirect:/", result);
		ArgumentCaptor<Muistiinpano> captor = ArgumentCaptor.forClass(Muistiinpano.class);
		verify(muistiinpanoRepository).save(captor.capture());
		assertEquals("Muistettavaa", captor.getValue().getTeksti());
		assertEquals(LocalDate.of(2026, 12, 2).atStartOfDay(),
				captor.getValue().getLuontiaika());
	}

	@Test
	void updatesNoteTextAndDate() {
		Muistiinpano muistiinpano = new Muistiinpano("Vanha teksti", "kayttaja");
		when(muistiinpanoRepository.findById(12L)).thenReturn(Optional.of(muistiinpano));

		String result = controller.muokkaaMuistiinpanoa(
				12L, "Uusi teksti", LocalDate.of(2026, 12, 5), session);

		assertEquals("redirect:/", result);
		assertEquals("Uusi teksti", muistiinpano.getTeksti());
		assertEquals(LocalDate.of(2026, 12, 5).atStartOfDay(),
				muistiinpano.getLuontiaika());
		verify(muistiinpanoRepository).save(muistiinpano);
	}

	@Test
	void deletesOwnedNote() {
		Muistiinpano muistiinpano = new Muistiinpano("Poistettava", "kayttaja");
		when(muistiinpanoRepository.findById(12L)).thenReturn(Optional.of(muistiinpano));

		String result = controller.poistaMuistiinpano(12L, session);

		assertEquals("redirect:/", result);
		verify(muistiinpanoRepository).delete(muistiinpano);
	}
}
