package fi.sotemindit.astori.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "yhteistyotaho_kirjaukset")
public class YhteistyotahoKirjaus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "yhteistyotaho_id", nullable = false)
	private Yhteistyotaho yhteistyotaho;

	@Column(columnDefinition = "TEXT", nullable = false)
	private String teksti;

	@Column(nullable = false)
	private LocalDateTime luontiaika;

	@Column(nullable = false)
	private String kayttajatunnus;

	public YhteistyotahoKirjaus() {
	}

	public YhteistyotahoKirjaus(Yhteistyotaho yhteistyotaho, String teksti, String kayttajatunnus) {
		this.yhteistyotaho = yhteistyotaho;
		this.teksti = teksti;
		this.kayttajatunnus = kayttajatunnus;
		this.luontiaika = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Yhteistyotaho getYhteistyotaho() {
		return yhteistyotaho;
	}

	public void setYhteistyotaho(Yhteistyotaho yhteistyotaho) {
		this.yhteistyotaho = yhteistyotaho;
	}

	public String getTeksti() {
		return teksti;
	}

	public void setTeksti(String teksti) {
		this.teksti = teksti;
	}

	public LocalDateTime getLuontiaika() {
		return luontiaika;
	}

	public void setLuontiaika(LocalDateTime luontiaika) {
		this.luontiaika = luontiaika;
	}

	public String getKayttajatunnus() {
		return kayttajatunnus;
	}

	public void setKayttajatunnus(String kayttajatunnus) {
		this.kayttajatunnus = kayttajatunnus;
	}
}
