package com.aniket.TelecomBSSBackend.Service.implementations;

import com.aniket.TelecomBSSBackend.DTO.PlanDTO;
import com.aniket.TelecomBSSBackend.Entity.Plan;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanStatus;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanType;
import com.aniket.TelecomBSSBackend.Exceptions.DuplicateResourceException;
import com.aniket.TelecomBSSBackend.Exceptions.ResourceNotFoundException;
import com.aniket.TelecomBSSBackend.Repositry.PlanRepository;
import com.aniket.TelecomBSSBackend.ResponseDTO.PlanResponseDTO;
import com.aniket.TelecomBSSBackend.Service.interfaces.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanServiceImpl implements PlanService {

    private final PlanRepository planRepository;

    @Override
    public PlanResponseDTO createPlan(PlanDTO planDTO) {

        if (planRepository.existsByPlanNameIgnoreCaseAndPlanType(planDTO.getPlanName(), planDTO.getPlanType())) {
            throw new DuplicateResourceException("Plan already exists with same name and type");
        }

        Plan plan = Plan.builder()
                .planName(planDTO.getPlanName())
                .planType(planDTO.getPlanType())
                .price(planDTO.getPrice())
                .validityDays(planDTO.getValidityDays())
                .dataLimitMb(planDTO.getDataLimitMb())
                .callLimitMinute(planDTO.getCallLimitMinute())
                .smsLimitTotal(planDTO.getSmsLimitTotal())
                .status(PlanStatus.ACTIVE)
                .build();

        Plan saved = planRepository.save(plan);
        return mapToDTO(saved);
    }

    @Override
    public PlanResponseDTO updatePlan(Long planId, PlanDTO planDTO) {

        Plan existing = planRepository.findById(planId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Plan not found with id: " + planId));

        boolean nameOrTypeChanged =
                !existing.getPlanName().equalsIgnoreCase(planDTO.getPlanName()) ||
                        existing.getPlanType() != planDTO.getPlanType();

        if (nameOrTypeChanged &&
                planRepository.existsByPlanNameIgnoreCaseAndPlanType(planDTO.getPlanName(), planDTO.getPlanType())) {
            throw new DuplicateResourceException("Plan already exists with same name and type");
        }

        existing.setPlanName(planDTO.getPlanName());
        existing.setPlanType(planDTO.getPlanType());
        existing.setPrice(planDTO.getPrice());
        existing.setValidityDays(planDTO.getValidityDays());
        existing.setDataLimitMb(planDTO.getDataLimitMb());
        existing.setCallLimitMinute(planDTO.getCallLimitMinute());
        existing.setSmsLimitTotal(planDTO.getSmsLimitTotal());


        // Do NOT touch: planId, createdAt
        // Status stays as-is (active/inactive) unless you explicitly change it via lifecycle endpoint

        Plan saved = planRepository.save(existing);
        return mapToDTO(saved);
    }

    @Override
    public PlanResponseDTO getPlanById(Long planId) {
        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));
        return mapToDTO(plan);
    }

    @Override
    public List<PlanResponseDTO> getAllPlans() {
        return planRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public List<PlanResponseDTO> getPlansByType(PlanType planType) {
        return planRepository.findByPlanType(planType)
                .stream()
                .map(this::mapToDTO)
                .toList();

    }

    @Override
    public List<PlanResponseDTO> getPlansByStatus(PlanStatus status) {
        return planRepository.findByStatus(status)
                .stream()
                .map(this::mapToDTO)
                .toList();

    }

    @Override
    public List<PlanResponseDTO> getPlansByTypeAndStatus(PlanType planType, PlanStatus status) {
        return planRepository.findByPlanTypeAndStatus(planType, status)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public void updatePlanStatus(Long planId,String status) {

        Plan plan = planRepository.findById(planId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Plan not found with id: " + planId));

       PlanStatus planType = PlanStatus.valueOf(status);

        plan.setStatus(planType);
        planRepository.save(plan);
    }


    private PlanResponseDTO mapToDTO(Plan p) {
        return PlanResponseDTO.builder()
                .planId(p.getPlanId())
                .planName(p.getPlanName())
                .planType(p.getPlanType())
                .price(p.getPrice())
                .validityDays(p.getValidityDays())
                .dataLimitMb(p.getDataLimitMb())
                .callLimit(p.getCallLimitMinute())
                .smsLimit(p.getSmsLimitTotal())
                .status(p.getStatus())
                .build();
    }
}
