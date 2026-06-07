package edu.orderprocessor.graduation.mapper;
import edu.orderprocessor.graduation.dto.response.OrderResponseDTO;
import edu.orderprocessor.graduation.model.Order;
import edu.orderprocessor.graduation.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface OrderMapper {
    // take an Order entity, return an OrderResponseDTO
    OrderResponseDTO orderToResponseDTO(Order order);

    //Takes one OrderItem entity, returns one OrderItemResponseDTO
    @Mapping(source = "product.id",   target = "productId")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "lineTotal",    target = "lineTotal") //itis a method

    OrderResponseDTO.OrderItemResponseDTO itemToItemDTO(OrderItem item);
}
