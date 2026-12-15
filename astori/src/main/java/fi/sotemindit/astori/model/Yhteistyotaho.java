package fi.sotemindit.astori.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "yhteistyotahot")
public class Yhteistyotaho {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String nimi;

	private String puhelin;
	private String sahkoposti;
	private String rooli;

	@Column(length = 256)
	private String yritys;

	@Column(columnDefinition = "TEXT")
	private String selite;

	@OneToMany(mappedBy = "yhteistyotaho", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<YhteistyotahoKirjaus> kirjaukset = new ArrayList<>();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNimi() {
		return nimi;
	}

	public void setNimi(String nimi) {
		this.nimi = nimi;
	}

	public String getPuhelin() {
		return puhelin;
	}

	public void setPuhelin(String puhelin) {
		this.puhelin = puhelin;
	}

	public String getSahkoposti() {
		return sahkoposti;
	}

	public void setSahkoposti(String sahkoposti) {
		this.sahkoposti = sahkoposti;
	}

	public String getRooli() {
		return rooli;
	}

	public void setRooli(String rooli) {
		this.rooli = rooli;
	}

	public String getYritys() {
		return yritys;
	}

	public void setYritys(String yritys) {
		this.yritys = yritys;
	}

	public String getSelite() {
		return selite;
	}

	public void setSelite(String selite) {
		this.selite = selite;
	}

	public List<YhteistyotahoKirjaus> getKirjaukset() {
		return kirjaukset;
	}

	public void setKirjaukset(List<YhteistyotahoKirjaus> kirjaukset) {
		this.kirjaukset = kirjaukset;
	}
}
