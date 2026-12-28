package edu.sst.homerepairservicehub.repository;

import java.util.List;
import java.util.Optional;

import org.hibernate.query.Page;
import org.springframework.boot.data.autoconfigure.web.DataWebProperties.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import edu.sst.homerepairservicehub.entity.CustomerProfile;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {

    Optional<CustomerProfile> findByEmailIgnoreCase(String email);

    @Query(value = "SELECT DISTINCT p FROM CustomerProfile p JOIN p.tags t WHERE LOWER(t) = LOWER(:tag)", countQuery = "SELECT COUNT(DISTINCT p) FROM CustomerProfile p JOIN p.tags t WHERE LOWER(t) = LOWER(:tag)")
    Page<CustomerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

}