package com.aniket.TelecomBSSBackend.Repositry;

import com.aniket.TelecomBSSBackend.Entity.Plan;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanStatus;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanRepository extends JpaRepository<Plan, Long> {

    boolean existsByPlanNameIgnoreCaseAndPlanType(String planName, PlanType planType);

    List<Plan> findByPlanType(PlanType planType);

    List<Plan> findByStatus(PlanStatus status);

    List<Plan> findByPlanTypeAndStatus(PlanType planType, PlanStatus status);
}
