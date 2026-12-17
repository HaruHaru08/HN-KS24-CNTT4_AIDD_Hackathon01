package com.pawcare.repository;

import com.pawcare.model.Stay;
import com.pawcare.model.StayStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StayRepository extends JpaRepository<Stay, Long> {
    List<Stay> findAllByOrderByIdAsc();

    @Query("""
            select s from Stay s
            where (:petName is null or lower(s.petName) like lower(concat('%', :petName, '%')))
              and (:status is null or s.status = :status)
            order by s.id asc
            """)
    List<Stay> search(@Param("petName") String petName, @Param("status") StayStatus status);

    long countByCheckInDateAndKennelTypeAndStatus(LocalDate checkInDate, String kennelType,
            StayStatus status);
}
