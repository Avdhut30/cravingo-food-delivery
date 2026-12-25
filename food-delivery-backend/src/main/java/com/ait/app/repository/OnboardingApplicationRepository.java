package com.ait.app.repository;

import com.ait.app.entity.OnboardingApplication;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface OnboardingApplicationRepository extends JpaRepository<OnboardingApplication, String> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByMobile(String mobile);
    List<OnboardingApplication> findAllByOrderByCreatedAtDesc();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from OnboardingApplication a where a.id = :id")
    Optional<OnboardingApplication> findForReview(@Param("id") String id);
}
