package com.aniket.TelecomBSSBackend.Controller;

import com.aniket.TelecomBSSBackend.DTO.PlanDTO;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanStatus;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanType;
import com.aniket.TelecomBSSBackend.ResponseDTO.PlanResponseDTO;
import com.aniket.TelecomBSSBackend.Service.interfaces.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;


import java.util.List;

@Tag(
        name = "Plans",
        description = "Plan catalogue APIs (create/update/deactivate, fetch plans by type/status)"
)
@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<PlanResponseDTO> createPlan(@Valid @RequestBody PlanDTO planDTO) {
        return new ResponseEntity<>(planService.createPlan(planDTO), HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<PlanResponseDTO> updatePlan(@PathVariable Long id, @Valid @RequestBody PlanDTO planDTO) {
        return ResponseEntity.ok(planService.updatePlan(id, planDTO));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<PlanResponseDTO> getPlanById(@PathVariable Long id) {
        return ResponseEntity.ok(planService.getPlanById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<PlanResponseDTO>> getPlans(
            @RequestParam(required = false) PlanType type,
            @RequestParam(required = false) PlanStatus status
    ) {
        if (type != null && status != null) {
            return ResponseEntity.ok(planService.getPlansByTypeAndStatus(type, status));
        }
        if (type != null) {
            return ResponseEntity.ok(planService.getPlansByType(type));
        }
        if (status != null) {
            return ResponseEntity.ok(planService.getPlansByStatus(status));
        }
        return ResponseEntity.ok(planService.getAllPlans());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    public ResponseEntity<Void> updatePlanStatus(@PathVariable Long id,
                                               @RequestParam(defaultValue = "ACTIVE") String status) {
        planService.updatePlanStatus(id,status);
        return ResponseEntity.noContent().build();
    }

}
