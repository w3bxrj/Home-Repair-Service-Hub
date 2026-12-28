package edu.sst.homerepairservicehub.repository;

import java.util.List;

import org.hibernate.query.Page;
import org.springframework.boot.data.autoconfigure.web.DataWebProperties.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import edu.sst.homerepairservicehub.entity.RepairRequest;

public interface RepairRequestRepository extends JpaRepository<RepairRequest,Long>{

    @Query(value = "SELECT DISTINCT r FROM RepairRequest r JOIN r.tags t WHERE LOWER(t) = LOWER(:tag)", countQuery = "SELECT COUNT(DISTINCT r) FROM RepairRequest r JOIN r.tags t WHERE LOWER(t) = LOWER(:tag)")
    Page<RepairRequest> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    Page<RepairRequest> findByOwner_Id(Long ownerId, Pageable pageable);
}
