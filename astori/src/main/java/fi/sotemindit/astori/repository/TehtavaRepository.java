package fi.sotemindit.astori.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import fi.sotemindit.astori.model.Tehtava;

@Repository
public interface TehtavaRepository extends JpaRepository<Tehtava, Long> {
	List<Tehtava> findByAsiakasIdOrderByValmisAscMaarapaivaAscLuontipaivamaaraDesc(Long asiakasId);

	@Query("SELECT t FROM Tehtava t WHERE t.asiakas.kayttaja.kayttajatunnus = :tunnus "
			+ "AND t.valmis = false ORDER BY t.maarapaiva ASC")
	List<Tehtava> findAvoimetKayttajalle(@Param("tunnus") String tunnus);
}
