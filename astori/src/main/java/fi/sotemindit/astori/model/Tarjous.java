package fi.sotemindit.astori.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "tarjoukset")
public class Tarjous {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "tarjous_numero", nullable = false, unique = true)
	private String tarjousNumero;
	private LocalDate pvm;
	private LocalDate voimassaoloPvm;
	@Column(nullable = false, columnDefinition = "boolean default false")
	private boolean hyvaksytty;
	private java.math.BigDecimal verotonYhteensa;
	private java.math.BigDecimal alvYhteensa;
	private java.math.BigDecimal verollinenYhteensa;

	@ManyToOne
	@JoinColumn(name = "asiakas_id", nullable = false)
	private Asiakas asiakas;

	@OneToMany(mappedBy = "tarjous", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<TarjousRivi> rivit = new ArrayList<>();

	@Column(name = "lisatiedot", columnDefinition = "TEXT")
	private String lisatiedot;

	public Tarjous() {
	}

	public void lisaaRivi(TarjousRivi rivi) {
		this.rivit.add(rivi);
		rivi.setTarjous(this);
	}

	public Map<TuoteYksikko, YksikkoYhteenveto> getYksikkoYhteenvedot() {
		Map<TuoteYksikko, YksikkoYhteenveto> yhteenvedot = new EnumMap<>(TuoteYksikko.class);
		for (TarjousRivi rivi : rivit) {
			YksikkoYhteenveto yhteenveto = yhteenvedot.computeIfAbsent(
					rivi.getYksikko(), yksikko -> new YksikkoYhteenveto());
			yhteenveto.lisaa(rivi.getVerotonYhteensa(), rivi.getAlvOsuus(), rivi.getVerollinenYhteensa());
		}
		return yhteenvedot;
	}

	// Getterit ja Setterit
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTarjousNumero() {
		return tarjousNumero;
	}

	public void setTarjousNumero(String tarjousNumero) {
		this.tarjousNumero = tarjousNumero;
	}

	public LocalDate getPvm() {
		return pvm;
	}

	public void setPvm(LocalDate pvm) {
		this.pvm = pvm;
	}

	public LocalDate getVoimassaoloPvm() {
		return voimassaoloPvm;
	}

	public void setVoimassaoloPvm(LocalDate voimassaoloPvm) {
		this.voimassaoloPvm = voimassaoloPvm;
	}

	public boolean isHyvaksytty() {
		return hyvaksytty;
	}

	public void setHyvaksytty(boolean hyvaksytty) {
		this.hyvaksytty = hyvaksytty;
	}

	public BigDecimal getVerotonYhteensa() {
		return verotonYhteensa;
	}

	public void setVerotonYhteensa(BigDecimal verotonYhteensa) {
		this.verotonYhteensa = verotonYhteensa;
	}

	public BigDecimal getAlvYhteensa() {
		return alvYhteensa;
	}

	public void setAlvYhteensa(BigDecimal alvYhteensa) {
		this.alvYhteensa = alvYhteensa;
	}

	public BigDecimal getVerollinenYhteensa() {
		return verollinenYhteensa;
	}

	public void setVerollinenYhteensa(BigDecimal verollinenYhteensa) {
		this.verollinenYhteensa = verollinenYhteensa;
	}

	public Asiakas getAsiakas() {
		return asiakas;
	}

	public void setAsiakas(Asiakas asiakas) {
		this.asiakas = asiakas;
	}

	public List<TarjousRivi> getRivit() {
		return rivit;
	}

	public void setRivit(List<TarjousRivi> rivit) {
		this.rivit = rivit;
	}

	public String getLisatiedot() {
		return lisatiedot;
	}

	public void setLisatiedot(String lisatiedot) {
		this.lisatiedot = lisatiedot;
	}

	public static class YksikkoYhteenveto {
		private BigDecimal verotonYhteensa = BigDecimal.ZERO;
		private BigDecimal alvYhteensa = BigDecimal.ZERO;
		private BigDecimal verollinenYhteensa = BigDecimal.ZERO;

		private void lisaa(BigDecimal veroton, BigDecimal alv, BigDecimal verollinen) {
			verotonYhteensa = verotonYhteensa.add(veroton);
			alvYhteensa = alvYhteensa.add(alv);
			verollinenYhteensa = verollinenYhteensa.add(verollinen);
		}

		public BigDecimal getVerotonYhteensa() {
			return verotonYhteensa;
		}

		public BigDecimal getAlvYhteensa() {
			return alvYhteensa;
		}

		public BigDecimal getVerollinenYhteensa() {
			return verollinenYhteensa;
		}
	}
}
