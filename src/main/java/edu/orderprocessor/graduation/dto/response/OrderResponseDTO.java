package edu.orderprocessor.graduation.dto.response;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


// This is what we send BACK to the client after creating or fetching an order.

@Data
public class OrderResponseDTO {

    private Long          id;
    private String        status;
    private BigDecimal    totalPrice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<OrderItemResponseDTO> items;


    @Data
    public static class OrderItemResponseDTO {

        private Long       id;
        private Long       productId;
        private String     productName;
        private Integer    quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;
    }
}
