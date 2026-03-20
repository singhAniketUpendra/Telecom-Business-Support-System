package com.aniket.TelecomBSSBackend.Service.interfaces;

import com.aniket.TelecomBSSBackend.DTO.PlanDTO;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanStatus;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanType;
import com.aniket.TelecomBSSBackend.ResponseDTO.PlanResponseDTO;

import java.util.List;

public interface PlanService {

    PlanResponseDTO createPlan(PlanDTO planDTO);

    PlanResponseDTO updatePlan(Long planId, PlanDTO planDTO);

    PlanResponseDTO getPlanById(Long planId);

    List<PlanResponseDTO> getAllPlans();

    List<PlanResponseDTO> getPlansByType(PlanType planType);

    List<PlanResponseDTO> getPlansByStatus(PlanStatus status);

    List<PlanResponseDTO> getPlansByTypeAndStatus(PlanType planType, PlanStatus status);

    void updatePlanStatus(Long planId,String status);

}

