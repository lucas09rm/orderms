package rods.rabbitmq.orderms.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import rods.rabbitmq.orderms.entity.OrderEntity;
import rods.rabbitmq.orderms.publisher.dto.Order;
import rods.rabbitmq.orderms.listener.dto.*;
import rods.rabbitmq.orderms.repository.OrderRepository;
import rods.rabbitmq.orderms.controller.dto.*;
import rods.rabbitmq.orderms.service.OrderService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import java.util.concurrent.TimeUnit;

@Testcontainers
@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
public class OrderIntegrationTest {

    @Container
    public static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0");
    @Autowired
    public static MongoTemplate mongoTemplate;

    @Container
    public static GenericContainer<?> rabbitMQContainer =
            new GenericContainer<>("rabbitmq:3.12-management-alpine")
                    .withExposedPorts(5672, 15672);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private BlockingQueue<Order> receivedOrders;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        receivedOrders = new LinkedBlockingQueue<>();
        orderRepository.deleteAll();
    }

    @Test
    void deveCriarPedidoESalvarNoMongoEPublicarNoRabbit() {
        // Cria pedido
        OrderRequest orderRequest = new OrderRequest(
                1001L,
                1L,
                List.of(
                        new OrderItemEvent("lápis", 100, BigDecimal.valueOf(1.1)),
                        new OrderItemEvent("borracha", 20, BigDecimal.valueOf(3))
                )
        );

        // Publica pedido via Rabbit
        rabbitTemplate.convertAndSend("orders.exchange", "orders.routing-key", orderRequest);

        // Espera o RabbitMQ entregar a mensagem
        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() ->
                assertThat(receivedOrders).isNotEmpty()
        );

        // Verifica se foi salvo no MongoDB
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() ->
                assertThat(orderRepository.findAll()).isNotEmpty()
        );

        Order order = receivedOrders.poll();

        assertThat(order.getCodigoPedido()).isEqualTo(1001L);
        assertThat(order.getItens()).hasSize(2);
    }

    // Listener para simular o consumo do RabbitMQ
    @RabbitListener(queues = "orders.queue")
    public void receive(Order order) {
        receivedOrders.add(order);

        orderService = new OrderService(orderRepository, mongoTemplate);

        OrderCreatedEvent orderCreated = new OrderCreatedEvent(
                order.getCodigoPedido(),
                order.getCodigoCliente(),
                order.getItens()
        );

        orderService.save(orderCreated);
    }
}
