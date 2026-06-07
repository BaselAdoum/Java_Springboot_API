package edu.orderprocessor.graduation.service;

import edu.orderprocessor.graduation.dto.request.OrderRequestDTO;
import edu.orderprocessor.graduation.dto.response.OrderResponseDTO;
import edu.orderprocessor.graduation.exception.InvalidOrderException;
import edu.orderprocessor.graduation.exception.ResourceNotFoundException;
import edu.orderprocessor.graduation.mapper.OrderMapper;
import edu.orderprocessor.graduation.model.Order;
import edu.orderprocessor.graduation.model.OrderItem;
import edu.orderprocessor.graduation.model.Product;
import edu.orderprocessor.graduation.repository.OrderRepository;
import edu.orderprocessor.graduation.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;


@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository  orderRepository;
    private final ProductRepository productRepository;
    private final OrderMapper       orderMapper;

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO requestDTO) {
        if (requestDTO.getItems() == null || requestDTO.getItems().isEmpty()) {
            throw new InvalidOrderException("Order must contain at least one item");
        }

        // Create a new Order entity (status = PENDING by default)
        Order order = new Order();

        BigDecimal total = BigDecimal.ZERO;

        // Process each line item from the request
        for (OrderRequestDTO.OrderItemRequestDTO itemDTO : requestDTO.getItems()) {

            Product product = productRepository.findById(itemDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", itemDTO.getProductId()));

            // Build the OrderItem entity
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(product.getPrice());

            // Accumulate the running total
            total = total.add(item.getLineTotal());

            order.addItem(item);
        }

        order.setTotalPrice(total);

        Order savedOrder = orderRepository.save(order);

        return orderMapper.orderToResponseDTO(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAllWithItems()
            .stream()
            .map(orderMapper::orderToResponseDTO)
            .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long id) {
        Order order = orderRepository.findByIdWithItems(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        return orderMapper.orderToResponseDTO(order);
    }


    @Transactional //No need to trans because it is one step methos not need to lock unlock
    public OrderResponseDTO updateOrderStatus(Long id, String newStatus) {
        Order order = orderRepository.findByIdWithItems(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        List<String> valid = List.of("PENDING", "CONFIRMED", "CANCELLED");
        if (!valid.contains(newStatus.toUpperCase())) {
            throw new InvalidOrderException(
                "Invalid status. Allowed values: " + valid
            );
        }

        order.setStatus(newStatus.toUpperCase());
    //orderrepository.persist
        return orderMapper.orderToResponseDTO(order);
    }

    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        orderRepository.delete(order);
    }
}
