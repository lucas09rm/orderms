package rods.rabbitmq.orderms.publisher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import rods.rabbitmq.orderms.controller.dto.OrderRequest;
import rods.rabbitmq.orderms.controller.dto.OrderResponse;
import rods.rabbitmq.orderms.listener.OrderCreatedListener;
import rods.rabbitmq.orderms.listener.dto.OrderItemEvent;
import rods.rabbitmq.orderms.publisher.dto.Order;

import java.util.stream.Collectors;

import static rods.rabbitmq.orderms.config.RabbitMqConfig.ORDER_CREATED_QUEUE;

@Service
public class OrderPublish {
    private final Logger logger = LoggerFactory.getLogger(OrderPublish.class);

    private final RabbitTemplate rabbitTemplate;

    public OrderPublish(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishOrderCreated(Order order) {
        logger.info("Novo pedido criado: " + order);

        rabbitTemplate.convertAndSend(ORDER_CREATED_QUEUE, order);
    }

}