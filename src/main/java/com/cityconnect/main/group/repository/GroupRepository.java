package com.cityconnect.main.group.repository;

import com.cityconnect.main.group.model.CityGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface GroupRepository extends JpaRepository<CityGroup, UUID> {

    @Query("SELECT g FROM CityGroup g WHERE LOWER(g.city) = LOWER(:city) ORDER BY g.name ASC")
    List<CityGroup> findAllByCity(@Param("city") String city);

    @Query("SELECT COUNT(g) > 0 FROM CityGroup g WHERE LOWER(g.name) = LOWER(:name) AND LOWER(g.city) = LOWER(:city)")
    boolean existsByNameAndCity(@Param("name") String name, @Param("city") String city);

}
