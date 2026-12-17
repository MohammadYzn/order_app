package com.example.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderServiceTest {

	    private PaymentGateway gateway;
	    private OrderService service;

	    @BeforeEach
	    void setUp() {
	        gateway = mock(PaymentGateway.class);
	        service = new OrderService(gateway);
	    }
	    
	    @Test
	    void success() {
	        when(gateway.charge("C", 60.0)).thenReturn(true);

	        Order order = service.checkout("C", 2, 30.0);

	        assertEquals("PAID", order.getStatus());
	        assertEquals(60.0, order.getTotal());
	        verify(gateway).charge("C", 60.0);
	    }
	    
	    @Test
	    void FAILED() {
	        when(gateway.charge("C", 60.0)).thenReturn(false);

	        Order order = service.checkout("C", 2, 30.0);

	        assertEquals("FAILED", order.getStatus());
	        verify(gateway).charge("C", 60.0);
	    }
	    
	    @Test
	    void missingCustomerId() {
	        assertThrows(IllegalArgumentException.class,
	                () -> service.checkout(null, 1, 10.0));

	        verifyNoInteractions(gateway);
	    }
	    
	    @Test
	    void quantityZero() {
	    	assertThrows(IllegalArgumentException.class,
	    	        () -> service.checkout("C", 0, 10.0));

	    	verifyNoInteractions(gateway);
	    }
	    
	    @Test
	    void quantitynigative() {
	    	assertThrows(IllegalArgumentException.class,
	    	        () -> service.checkout("C", -10, 10.0));

	    	verifyNoInteractions(gateway);
	    }
	    
	    @Test
	    void unitPriceZero() {
	        assertThrows(IllegalArgumentException.class,
	                () -> service.checkout("C", 1,0));

	        verifyNoInteractions(gateway);
	    }
	    
	    @Test
	    void unitPricenigative() {
	        assertThrows(IllegalArgumentException.class,
	                () -> service.checkout("C", 1,-10));

	        verifyNoInteractions(gateway);
	    }
	    
	    @Test
	    void subtotal100() {
	        when(gateway.charge("C", 100)).thenReturn(true);

	        Order order = service.checkout("C", 2, 50.0);   

	        assertEquals(100, order.getTotal(), 0.0001);
	        verify(gateway).charge("C",100);
	    }

	    @Test
	    void subtotalAbove100_gets10PercentDiscount() {
	        when(gateway.charge("C", 101.0 * 0.9)).thenReturn(true);

	        Order order = service.checkout("C", 1, 101.0);

	        assertEquals(90.9, order.getTotal(), 0.0001);
	        verify(gateway).charge("C", 101.0 * 0.9);
	    }
 }

    
