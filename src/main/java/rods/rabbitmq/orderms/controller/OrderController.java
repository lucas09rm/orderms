package rods.rabbitmq.orderms.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rods.rabbitmq.orderms.controller.dto.ApiResponse;
import rods.rabbitmq.orderms.controller.dto.OrderRequest;
import rods.rabbitmq.orderms.controller.dto.OrderResponse;
import rods.rabbitmq.orderms.controller.dto.PaginationResponse;
import rods.rabbitmq.orderms.listener.dto.OrderItemEvent;
import rods.rabbitmq.orderms.publisher.OrderPublish;
import rods.rabbitmq.orderms.publisher.dto.Order;
import rods.rabbitmq.orderms.service.OrderService;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class OrderController {
    private final OrderService orderService;
    private final OrderPublish orderPublish;

    public OrderController(OrderService orderService, OrderPublish orderPublish){
        this.orderService = orderService;
        this.orderPublish = orderPublish;
    }

    @GetMapping("/customers/{customerId}/orders")
    public ResponseEntity<ApiResponse<OrderResponse>> listOrders(@PathVariable("customerId") Long customerId,
                                                                 @RequestParam(name = "page", defaultValue = "0") Integer page,
                                                                 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize){
        var pageResponse = orderService.findAllByCustomerId(customerId, PageRequest.of(page,pageSize));
        var totalOnOrders = orderService.findTotalOnOrdersByCustomerId(customerId);

        return ResponseEntity.ok(new ApiResponse<>(
                Map.of("totalOnOrders", totalOnOrders),
                pageResponse.getContent(),
                PaginationResponse.fromPage(pageResponse)
        ));
    }
    @PostMapping("/orders/publish")
    public String publishOrder(@RequestBody OrderRequest request) {
        Order order = new Order(
                request.codigoPedido(),
                request.codigoCliente(),
                request.itens().stream()
                        .map(i -> new OrderItemEvent(i.produto(), i.quantidade(), i.preco()))
                        .collect(Collectors.toList())
        );

        orderPublish.publishOrderCreated(order);
        return "Pedido publicado com sucesso!";
    }

}
