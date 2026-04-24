package edu.classproject.support;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SupportRefundTest {

    private ISupportService supportService;
    private IRefundService refundService;

    @BeforeEach
    void setUp() {
        MockUserService userService = new MockUserService();
        MockOrderService orderService = new MockOrderService();
        MockPaymentService paymentService = new MockPaymentService();
        RequestValidator validator = new RequestValidator();
        RefundCalculator calculator = new RefundCalculator();
        StatusManager statusManager = new StatusManager();

        supportService = new DefaultSupportService(userService, validator, statusManager);
        refundService = new DefaultRefundService(userService, orderService, paymentService,
                                                  validator, calculator, statusManager);
    }

    // --- Support Tests ---

    @Test
    void testCreateSupportRequest_success() {
        SupportRequest req = supportService.createSupportRequest("user1", "My order is late");
        assertNotNull(req.getRequestId());
        assertEquals(RequestStatus.PENDING, req.getStatus());
        System.out.println("PASS - createSupportRequest: " + req);
    }

    @Test
    void testResolveSupportRequest_success() {
        SupportRequest req = supportService.createSupportRequest("user1", "Wrong item delivered");
        SupportRequest resolved = supportService.resolveSupportRequest(req.getRequestId());
        assertEquals(RequestStatus.RESOLVED, resolved.getStatus());
        System.out.println("PASS - resolveSupportRequest: " + resolved);
    }

    @Test
    void testCreateSupportRequest_invalidUser() {
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> supportService.createSupportRequest("unknown", "Some issue"));
        System.out.println("PASS - createSupportRequest invalid user: " + ex.getMessage());
    }

    @Test
    void testCreateSupportRequest_nullInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> supportService.createSupportRequest(null, null));
        System.out.println("PASS - createSupportRequest null inputs handled");
    }

    // --- Refund Tests ---

    @Test
    void testRefund_success() {
        RefundRequest req = refundService.requestRefund("order1", "user1", 500.0, "Damaged item");
        RefundRequest processed = refundService.processRefund(req.getRefundId());
        assertEquals(RequestStatus.APPROVED, processed.getStatus());
        System.out.println("PASS - refund success: " + processed);
    }

    @Test
    void testRefund_invalidOrder() {
        RefundRequest req = refundService.requestRefund("invalidOrder", "user1", 200.0, "Not received");
        RefundRequest processed = refundService.processRefund(req.getRefundId());
        assertEquals(RequestStatus.REJECTED, processed.getStatus());
        assertEquals("Order not found", processed.getRejectionReason());
        System.out.println("PASS - refund invalid order: " + processed);
    }

    @Test
    void testRefund_invalidUser() {
        RefundRequest req = refundService.requestRefund("order1", "unknownUser", 200.0, "Wrong item");
        RefundRequest processed = refundService.processRefund(req.getRefundId());
        assertEquals(RequestStatus.REJECTED, processed.getStatus());
        assertEquals("Invalid user", processed.getRejectionReason());
        System.out.println("PASS - refund invalid user: " + processed);
    }

    @Test
    void testRefund_unpaidOrder() {
        // order3 exists but is not paid
        RefundRequest req = refundService.requestRefund("order3", "user1", 100.0, "Cancelled");
        RefundRequest processed = refundService.processRefund(req.getRefundId());
        assertEquals(RequestStatus.REJECTED, processed.getStatus());
        System.out.println("PASS - refund unpaid order: " + processed);
    }

    @Test
    void testRefund_nullInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> refundService.requestRefund(null, null, -1, null));
        System.out.println("PASS - refund null inputs handled");
    }

    @Test
    void testRefund_zeroAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> refundService.requestRefund("order1", "user1", 0, "Test"));
        System.out.println("PASS - refund zero amount rejected");
    }
}
