package com.beyza.otopark.service;

import com.beyza.otopark.dto.PlanForm;
import com.beyza.otopark.entity.SubscriptionPlan;
import com.beyza.otopark.repository.SubscriptionPlanRepository;
import com.beyza.otopark.repository.SubscriptionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SubscriptionPlanService {

    private final SubscriptionPlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionPlanService(SubscriptionPlanRepository planRepository,
                                   SubscriptionRepository subscriptionRepository) {
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPlan> findAll() {
        return planRepository.findAll(Sort.by("price"));
    }

    @Transactional(readOnly = true)
    public PlanForm getForm(Long id) {
        return PlanForm.from(getById(id));
    }

    @Transactional
    public SubscriptionPlan create(PlanForm form) {
        if (planRepository.existsByNameIgnoreCase(form.getName().trim())) {
            throw new IllegalArgumentException("Bu isimde bir paket zaten var");
        }
        SubscriptionPlan plan = new SubscriptionPlan();
        apply(form, plan);
        return planRepository.save(plan);
    }

    @Transactional
    public SubscriptionPlan update(Long id, PlanForm form) {
        SubscriptionPlan plan = getById(id);
        if (planRepository.existsByNameIgnoreCaseAndIdNot(form.getName().trim(), id)) {
            throw new IllegalArgumentException("Bu isimde bir paket zaten var");
        }
        apply(form, plan);
        return plan;   // save() gerekmez: dirty checking
    }

    @Transactional
    public void delete(Long id) {
        SubscriptionPlan plan = getById(id);
        if (subscriptionRepository.existsByPlanId(id)) {
            throw new IllegalStateException(
                    "Bu paketi kullanan abonelikler var. Silmek yerine pasif hale getirin.");
        }
        planRepository.delete(plan);
    }

    private SubscriptionPlan getById(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paket bulunamadı"));
    }

    private void apply(PlanForm form, SubscriptionPlan plan) {
        plan.setName(form.getName().trim());
        plan.setDescription(form.getDescription());
        plan.setDurationDays(form.getDurationDays());
        plan.setPrice(form.getPrice());
        plan.setActive(form.isActive());
    }
}