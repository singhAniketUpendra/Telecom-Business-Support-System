package com.aniket.TelecomBSSBackend.Service.implementations;

import com.aniket.TelecomBSSBackend.DTO.BillGenerateRequestDTO;
import com.aniket.TelecomBSSBackend.Entity.Bill;
import com.aniket.TelecomBSSBackend.Entity.Customer;
import com.aniket.TelecomBSSBackend.Entity.Subscription;
import com.aniket.TelecomBSSBackend.Entity.UsageRecord;
import com.aniket.TelecomBSSBackend.Enum.CustomerEnum.CustomerType;
import com.aniket.TelecomBSSBackend.Enum.CustomerEnum.PaymentStatus;
import com.aniket.TelecomBSSBackend.Enum.Subscription.SubscriptionStatus;
import com.aniket.TelecomBSSBackend.Enum.Usage.UsageType;
import com.aniket.TelecomBSSBackend.Exceptions.DuplicateResourceException;
import com.aniket.TelecomBSSBackend.Exceptions.InvalidOperationException;
import com.aniket.TelecomBSSBackend.Exceptions.ResourceNotFoundException;
import com.aniket.TelecomBSSBackend.Repositry.BillRepository;
import com.aniket.TelecomBSSBackend.Repositry.CustomerRepositry;
import com.aniket.TelecomBSSBackend.Repositry.SubscriptionRepository;
import com.aniket.TelecomBSSBackend.Repositry.UsageRecordRepository;
import com.aniket.TelecomBSSBackend.ResponseDTO.BillResponseDTO;
import com.aniket.TelecomBSSBackend.Service.interfaces.BillingService;
import com.aniket.TelecomBSSBackend.Service.interfaces.EmailService;
import com.aniket.TelecomBSSBackend.Config.Util.BillPdfGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {

    private final BillRepository billRepository;
    private final CustomerRepositry customerRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final UsageRecordRepository usageRecordRepository;
    private final EmailService emailService;



    private static final double DATA_OVERAGE_RATE_PER_MB = 0.05; // 0.05 per MB
    private static final double CALL_OVERAGE_RATE_PER_MIN = 1.0;         // 1 per minute
    private static final double SMS_OVERAGE_RATE = 0.5;                  // 0.5 per SMS

    @Override
    public BillResponseDTO generateMonthlyBill(BillGenerateRequestDTO dto) {

        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found with id: " + dto.getCustomerId()));

        if (customer.getCustomerType() != CustomerType.POSTPAID) {
            throw new InvalidOperationException("Billing is generated only for POSTPAID customers");
        }

        // Billing cycle
        YearMonth ym = YearMonth.of(dto.getYear(), dto.getMonth());
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        if (billRepository.existsByCustomerCustomerIdAndBillingStartAndBillingEnd(
                customer.getCustomerId(), start, end)) {
            throw new DuplicateResourceException("Bill already generated for this billing cycle");
        }

        Subscription activeSub = subscriptionRepository
                .findByCustomerCustomerIdAndStatus(customer.getCustomerId(), SubscriptionStatus.ACTIVE)
                .orElseThrow(() ->
                        new InvalidOperationException("No ACTIVE subscription found"));

        // Monthly usage aggregation
        int totalDataMb = sumUsage(customer.getCustomerId(), UsageType.DATA, start, end);
        int totalCallMin = sumUsage(customer.getCustomerId(), UsageType.CALL, start, end);
        int totalSms = sumUsage(customer.getCustomerId(), UsageType.SMS, start, end);

        // Base plan price
        double basePrice = activeSub.getPlan().getPrice();

        // DATA BILLING
        double dataOverageCharge = 0.0;
        Integer dataLimitMb = activeSub.getPlan().getDataLimitMb();

        if (dataLimitMb != null && totalDataMb > dataLimitMb) {
            int extraMb = totalDataMb - dataLimitMb;
            dataOverageCharge = extraMb * DATA_OVERAGE_RATE_PER_MB;
        }

        // CALL BILLING
        double callOverageCharge = 0.0;
        Integer callLimitMin = activeSub.getPlan().getCallLimitMinute();

        if (callLimitMin != null && totalCallMin > callLimitMin) {
            int extraMin = totalCallMin - callLimitMin;
            callOverageCharge = extraMin * CALL_OVERAGE_RATE_PER_MIN;
        }

        // SMS BILLING
        double smsOverageCharge = 0.0;
        Integer smsLimit = activeSub.getPlan().getSmsLimitTotal();

        if (smsLimit != null && totalSms > smsLimit) {
            int extraSms = totalSms - smsLimit;
            smsOverageCharge = extraSms * SMS_OVERAGE_RATE;
        }

        // Final bill amount
        double finalAmount =
                basePrice
                        + dataOverageCharge
                        + callOverageCharge
                        + smsOverageCharge;

        Bill bill = Bill.builder()
                .customer(customer)
                .billingStart(start)
                .billingEnd(end)
                .amount(round2(finalAmount))
                .paymentStatus(PaymentStatus.UNPAID)
                .generatedAt(LocalDateTime.now())
                .build();

        Bill saved = billRepository.save(bill);

        sendEmail(customer, saved);

        return mapToDTO(saved);
    }

    private int sumUsage(Long customerId, UsageType type, LocalDate start, LocalDate end) {
        return usageRecordRepository
                .findByCustomerCustomerIdAndUsageTypeAndUsageDateBetween(
                        customerId, type, start, end)
                .stream()
                .mapToInt(UsageRecord::getValue)
                .sum();
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private void sendEmail(Customer customer, Bill bill) {

        String subject = bill.getPaymentStatus() == PaymentStatus.PAID
                ? "Payment Successful – Telecom Bill"
                : "Your Monthly Telecom Bill is Generated";

        String body = "Hi " + customer.getName() + ",\n\n"
                + "Billing Period: "
                + bill.getBillingStart() + " to " + bill.getBillingEnd() + "\n"
                + "Amount: ₹" + bill.getAmount() + "\n"
                + "Payment Status: " + bill.getPaymentStatus() + "\n\n"
                + (bill.getPaymentStatus() == PaymentStatus.PAID
                ? "Thank you for your payment. Your bill has been successfully paid.\n\n"
                : "Please make the payment before the due date to avoid service interruption.\n\n")
                + "Regards,\nTelecom BSS Team";

        try {
            emailService.sendBillGeneratedEmail(
                    customer.getEmail(),
                    subject,
                    body
            );
        } catch (Exception e) {
            System.out.println("Email sending failed: " + e.getMessage());
        }
    }

    @Override
    public List<BillResponseDTO> getBillsByCustomer(Long customerId) {
        return billRepository.findByCustomerCustomerId(customerId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public void markBillPaid(Long billId) {

        Bill bill = billRepository.findById(billId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Bill not found with id: " + billId));

        if (bill.getPaymentStatus() == PaymentStatus.PAID) {
            throw new InvalidOperationException("Bill is already PAID");
        }

        bill.setPaymentStatus(PaymentStatus.PAID);
        Bill saved = billRepository.save(bill);

        sendEmail(saved.getCustomer(), saved);
    }


    @Override
    public byte[] downloadBillPdf(Long billId) {

        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Bill not found with id: " + billId));

        return BillPdfGenerator.generate(bill);
    }

    private BillResponseDTO mapToDTO(Bill b) {
        return BillResponseDTO.builder()
                .billId(b.getBillId())

                .customerId(b.getCustomer().getCustomerId())
                .customerName(b.getCustomer().getName())
                .phoneNumber(b.getCustomer().getPhoneNumber())

                .billingStart(b.getBillingStart())
                .billingEnd(b.getBillingEnd())

                .amount(b.getAmount())
                .paymentStatus(b.getPaymentStatus())
                .generatedAt(b.getGeneratedAt())
                .build();
    }
}
