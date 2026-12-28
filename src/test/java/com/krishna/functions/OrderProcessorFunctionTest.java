package com.krishna.functions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.azure.functions.ExecutionContext;
import org.junit.jupiter.api.Test;

import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderProcessorFunctionTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void marksOrderProcessedAndPreservesOrderDetails() throws Exception {
        ExecutionContext context = context();
        String message = "{\"orderId\":\"demo-order\",\"customerName\":\"Test Customer\","
                + "\"customerEmail\":\"test@example.com\",\"status\":\"PENDING\","
                + "\"items\":[{\"productName\":\"Notebook\",\"quantity\":2,\"price\":5}],"
                + "\"totalAmount\":10}";

        JsonNode processed = mapper.readTree(new OrderProcessorFunction().run(message, context));

        assertEquals("PROCESSED", processed.get("status").asText());
        assertEquals("demo-order", processed.get("orderId").asText());
        assertEquals(10.0, processed.get("totalAmount").asDouble(), 0.001);
        assertEquals("Notebook", processed.get("items").get(0).get("productName").asText());
    }

    @Test
    void malformedMessagePropagatesErrorInsteadOfReturningABlob() {
        assertThrows(Exception.class, () ->
                new OrderProcessorFunction().run("{invalid", context()));
    }

    private ExecutionContext context() {
        ExecutionContext context = mock(ExecutionContext.class);
        when(context.getLogger()).thenReturn(Logger.getLogger("order-processor-test"));
        return context;
    }
}
