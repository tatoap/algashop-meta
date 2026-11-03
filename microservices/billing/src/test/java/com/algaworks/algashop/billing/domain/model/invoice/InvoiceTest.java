package com.algaworks.algashop.billing.domain.model.invoice;

import com.algaworks.algashop.billing.domain.model.DomainException;
import com.algaworks.algashop.billing.domain.model.IdGenerator;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@SpringBootTest
class InvoiceTest {

    @Test
    void shouldCreateInvoice() {
        Invoice invoice = InvoiceTestDataBuilder.anInvoice().build();

        Assertions.assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.UNPAID);
    }

    @Test
    void shouldMarkAsPaid() {
        Invoice invoice = InvoiceTestDataBuilder.anInvoice().build();

        invoice.markAsPaid();

        Assertions.assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PAID);
        Assertions.assertThat(invoice.getPaidAt()).isNotNull();
    }

    @Test
    void shouldCancelInvoice() {
        Invoice invoice = InvoiceTestDataBuilder.anInvoice().build();

        invoice.cancel("Test");

        Assertions.assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.CANCELED);
        Assertions.assertThat(invoice.getCanceledAt()).isNotNull();
        Assertions.assertThat(invoice.getCancelReason()).isNotNull();
    }

    @Test
    void shouldChangePaymentSettings() {
        UUID creditCardId = IdGenerator.generateTimeBasedUUID();

        Invoice invoice = InvoiceTestDataBuilder.anInvoice().build();

        invoice.changePaymentSettings(PaymentMethod.CREDIT_CARD, creditCardId);

        Assertions.assertThat(invoice.getPaymentSettings().getMethod()).isEqualTo(PaymentMethod.CREDIT_CARD);
        Assertions.assertThat(invoice.getPaymentSettings().getCreditCardId()).isEqualTo(creditCardId);
    }

    @Test
    void shouldAssignPaymentGatewayCode() {
        UUID creditCardId = IdGenerator.generateTimeBasedUUID();

        Invoice invoice = InvoiceTestDataBuilder.anInvoice().paymentSettings(PaymentMethod.CREDIT_CARD, creditCardId).build();

        invoice.changePaymentSettings(PaymentMethod.GATEWAY_BALANCE, creditCardId);

        invoice.assignPaymentGatewayCode("123");

        Assertions.assertThat(invoice.getPaymentSettings().getGatewayCode()).isEqualTo("123");
    }

    @Test
    void givenNewInvoice_whenCreateWithEmptyItems_shouldAnException() {
        Set<LineItem> emptyItems = new HashSet<>();

        Assertions.assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> InvoiceTestDataBuilder.anInvoice().items(emptyItems).build());
    }

    @Test
    void givenCanceledInvoice_whenMarkAsPaid_shouldAnException() {
        Invoice invoice = InvoiceTestDataBuilder.anInvoice().status(InvoiceStatus.CANCELED).build();

        Assertions.assertThatExceptionOfType(DomainException.class)
                .isThrownBy(() -> invoice.markAsPaid());
    }

    @Test
    void givenCanceledInvoice_whenCancelInvoice_shouldAnException() {
        Invoice invoice = InvoiceTestDataBuilder.anInvoice().status(InvoiceStatus.CANCELED).build();

        Assertions.assertThatExceptionOfType(DomainException.class)
                .isThrownBy(() -> invoice.cancel("Test"));
    }

    @Test
    void givenPaidInvoice_whenChangePaymentSettings_shouldAnException() {
        Invoice invoice = InvoiceTestDataBuilder.anInvoice().status(InvoiceStatus.PAID).build();

        Assertions.assertThatExceptionOfType(DomainException.class)
                .isThrownBy(() -> invoice.changePaymentSettings(PaymentMethod.CREDIT_CARD, IdGenerator.generateTimeBasedUUID()));
    }

    @Test
    void givenPaidInvoice_whenChangeAssignPaymentGateway_shouldAnException() {
        Invoice invoice = InvoiceTestDataBuilder.anInvoice().status(InvoiceStatus.PAID).build();

        Assertions.assertThatExceptionOfType(DomainException.class)
                .isThrownBy(() -> invoice.assignPaymentGatewayCode("123"));
    }

    @Test
    void givenNewInvoice_whenTryToChangeItems_shouldAnException() {
        Invoice invoice = InvoiceTestDataBuilder.anInvoice().build();

        Assertions.assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(() -> invoice.getItems().clear());
    }

}