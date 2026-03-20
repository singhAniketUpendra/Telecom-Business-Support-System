package com.aniket.TelecomBSSBackend.Entity;

import com.aniket.TelecomBSSBackend.Enum.CustomerEnum.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "bills",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_bill_customer_cycle",
                        columnNames = {"customer_id", "billing_start", "billing_end"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long billId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "billing_start", nullable = false)
    private LocalDate billingStart;

    @Column(name = "billing_end", nullable = false)
    private LocalDate billingEnd;

    @Column(nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus;

    @Column(nullable = false)
    private LocalDateTime generatedAt;
}
