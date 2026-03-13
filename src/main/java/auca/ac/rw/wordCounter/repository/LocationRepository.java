package auca.ac.rw.wordCounter.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import auca.ac.rw.wordCounter.domain.Location;

@Repository
public interface LocationRepository extends JpaRepository<Location, UUID> {
    
    Boolean existsByCode(String code);

    Optional<Location> findByCode(String code);

    Optional<Location> findByCodeAndType(String code, String type);

    List<Location> findByType(String type);

    Optional<Location> findByNameAndType(String name, String type);

    @Query("SELECT DISTINCT l FROM Location l WHERE l.type = 'PROVINCE' AND l.code = :provinceCode")
    Optional<Location> findProvinceByCode(@Param("provinceCode") String provinceCode);

    @Query("SELECT DISTINCT l FROM Location l WHERE l.type = 'PROVINCE' AND l.name = :provinceName")
    Optional<Location> findProvinceByName(@Param("provinceName") String provinceName);
}
