package com.example.carins.scheduler;

import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.InsurancePolicyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class PolicyExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(PolicyExpirationScheduler.class);

    private final InsurancePolicyRepository policyRepository;

    public PolicyExpirationScheduler(InsurancePolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    @Scheduled(fixedRate = 5 * 60 * 1000) // every 5 minutes
    @Transactional
    public void logExpiredPolicies() {
        LocalDate today = LocalDate.now();

        List<InsurancePolicy> expired = policyRepository
                .findByEndDateBeforeAndExpirationLoggedFalse(today);

        for (InsurancePolicy policy : expired) {
            log.info("Policy {} for car {} expired on {}",
                    policy.getId(),
                    policy.getCar().getId(),
                    policy.getEndDate()
            );

            policy.setExpirationLogged(true);
        }
    }
}
