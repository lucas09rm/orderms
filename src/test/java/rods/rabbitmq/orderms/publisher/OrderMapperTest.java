package rods.rabbitmq.orderms.publisher;

import org.junit.jupiter.api.Test;
import rods.rabbitmq.orderms.controller.dto.OrderRequest;
import rods.rabbitmq.orderms.entity.OrderItem;
import rods.rabbitmq.orderms.listener.dto.OrderCreatedEvent;
import rods.rabbitmq.orderms.listener.dto.OrderItemEvent;
import rods.rabbitmq.orderms.publisher.dto.*;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderMapperTest {

    @Test
    void shouldConvertOrderRequestToOrder() {
        // Arrange
        OrderRequest request = new OrderRequest(
                1001L,
                1L,
                List.of(new OrderItemEvent("lápis", 100,  BigDecimal.valueOf(1.1)))
        );

        // Act
        Order order = new Order(
                request.codigoPedido(),
                request.codigoCliente(),
                request.itens().stream()
                        .map(i -> new OrderItemEvent(i.produto(), i.quantidade(), i.preco()))
                        .toList()
        );

        // Assert
        assertThat(order.getCodigoPedido()).isEqualTo(1001L);
        assertThat(order.getCodigoCliente()).isEqualTo(1L);
        assertThat(order.getItens()).hasSize(1);
        assertThat(order.getItens().get(0).produto()).isEqualTo("lápis");
    }
}
