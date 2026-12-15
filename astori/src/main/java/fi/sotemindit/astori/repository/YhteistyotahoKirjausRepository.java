package fi.sotemindit.astori.repository;

import fi.sotemindit.astori.model.YhteistyotahoKirjaus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface YhteistyotahoKirjausRepository extends JpaRepository<YhteistyotahoKirjaus, Long> {
	List<YhteistyotahoKirjaus> findByYhteistyotahoIdOrderByLuontiaikaDesc(Long yhteistyotahoId);
}
