package com.sicmss.finance.repository;

import com.sicmss.finance.entity.PaymentMethod;
import com.sicmss.finance.entity.PaymentMethodConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentMethodConfigurationRepository extends JpaRepository<PaymentMethodConfiguration, UUID> {
    
    Optional<PaymentMethodConfiguration> findByPaymentMethod(PaymentMethod paymentMethod);
    
    List<PaymentMethodConfiguration> findByIsEnabled(Boolean isEnabled);
    
    List<PaymentMethodConfiguration> findAllByOrderByPaymentMethodAsc();
}
