package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.VolunteerShift;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VolunteerShiftRepository extends JpaRepository<VolunteerShift, Long> {

    @Query(
            value = "SELECT DISTINCT s FROM VolunteerShift s JOIN s.causeTags t WHERE LOWER(t) = LOWER(:tag)",
            countQuery = "SELECT COUNT(DISTINCT s.id) FROM VolunteerShift s JOIN s.causeTags t WHERE LOWER(t) = LOWER(:tag)"
    )
    Page<VolunteerShift> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    @Query("SELECT s FROM VolunteerShift s WHERE s.owner.id = :ownerId")
    Page<VolunteerShift> findByOwner_Id(@Param("ownerId") Long ownerId, Pageable pageable);
}
