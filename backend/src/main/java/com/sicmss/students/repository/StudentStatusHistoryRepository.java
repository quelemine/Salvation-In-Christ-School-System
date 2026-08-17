package com.sicmss.students.repository;

import com.sicmss.students.entity.StudentStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for StudentStatusHistory entity.
 */
@Repository
public interface StudentStatusHistoryRepository extends JpaRepository<StudentStatusHistory, UUID> {

    @Query("SELECT ssh FROM StudentStatusHistory ssh JOIN ssh.student s WHERE s.id = :studentId ORDER BY ssh.statusChangeDate DESC")
    List<StudentStatusHistory> findByStudentIdOrderByStatusChangeDateDesc(@Param("studentId") UUID studentId);
}
