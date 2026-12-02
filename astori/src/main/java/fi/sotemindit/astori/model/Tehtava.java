package fi.sotemindit.astori.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tehtavat")
public class Tehtava {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String otsikko;

	@Column(columnDefinition = "TEXT", nullable = false)
	private String kuvaus;

	@Column(name = "luontipaivamaara", nullable = false)
	private LocalDate luontipaivamaara;

	@Column(name = "maarapaiva", nullable = false)
	private LocalDate maarapaiva;

	@Column(nullable = false)
	private boolean valmis = false;

	private LocalDate valmistumispaivamaara;

	@Column(name = "luoja_kayttaja")
	private String luojaKayttaja;

	@ManyToOne
	@JoinColumn(name = "asiakas_id", nullable = false)
	private Asiakas asiakas;

	public Tehtava() {
	}

	public Tehtava(String otsikko, String kuvaus, LocalDate luontipaivamaara, LocalDate maarapaiva,
			Asiakas asiakas) {
		this.otsikko = otsikko;
		this.kuvaus = kuvaus;
		this.luontipaivamaara = luontipaivamaara;
		this.maarapaiva = maarapaiva;
		this.asiakas = asiakas;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getOtsikko() {
		return otsikko;
	}

	public void setOtsikko(String otsikko) {
		this.otsikko = otsikko;
	}

	public String getKuvaus() {
		return kuvaus;
	}

	public void setKuvaus(String kuvaus) {
		this.kuvaus = kuvaus;
	}

	public LocalDate getLuontipaivamaara() {
		return luontipaivamaara;
	}

	public void setLuontipaivamaara(LocalDate luontipaivamaara) {
		this.luontipaivamaara = luontipaivamaara;
	}

	public LocalDate getMaarapaiva() {
		return maarapaiva;
	}

	public void setMaarapaiva(LocalDate maarapaiva) {
		this.maarapaiva = maarapaiva;
	}

	public boolean isValmis() {
		return valmis;
	}

	public void setValmis(boolean valmis) {
		this.valmis = valmis;
		if (valmis && valmistumispaivamaara == null) {
			valmistumispaivamaara = LocalDate.now();
		}
		if (!valmis) {
			valmistumispaivamaara = null;
		}
	}

	public LocalDate getValmistumispaivamaara() {
		return valmistumispaivamaara;
	}

	public void setValmistumispaivamaara(LocalDate valmistumispaivamaara) {
		this.valmistumispaivamaara = valmistumispaivamaara;
	}

	public String getLuojaKayttaja() {
		return luojaKayttaja;
	}

	public void setLuojaKayttaja(String luojaKayttaja) {
		this.luojaKayttaja = luojaKayttaja;
	}

	public Asiakas getAsiakas() {
		return asiakas;
	}

	public void setAsiakas(Asiakas asiakas) {
		this.asiakas = asiakas;
	}
}
