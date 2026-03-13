package auca.ac.rw.wordCounter.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import auca.ac.rw.wordCounter.domain.User;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    
    Boolean existsByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.location.id IN (SELECT l.id FROM Location l WHERE l.type = 'VILLAGE' AND l.parent IS NOT NULL)")
    List<User> findAllUsersWithVillageLocation();

    @Query("SELECT u FROM User u JOIN Location l ON u.location.id = l.id WHERE l.type = 'VILLAGE' AND (" +
           "SELECT CASE WHEN l.parent.parent.parent.parent.id IS NOT NULL THEN l.parent.parent.parent.parent.id ELSE NULL END) = :provinceId")
    List<User> findUsersByProvinceId(@Param("provinceId") UUID provinceId);

    @Query(nativeQuery = true, value = 
        "WITH RECURSIVE location_hierarchy AS (" +
        "  SELECT id, parent_id FROM locations WHERE id = :provinceId " +
        "  UNION ALL " +
        "  SELECT l.id, l.parent_id FROM locations l " +
        "  INNER JOIN location_hierarchy lh ON l.parent_id = lh.id " +
        ") " +
        "SELECT DISTINCT u.* FROM users u " +
        "WHERE u.location_id IN (SELECT id FROM location_hierarchy)")
    List<User> findUsersByProvinceViaHierarchy(@Param("provinceId") UUID provinceId);
}

