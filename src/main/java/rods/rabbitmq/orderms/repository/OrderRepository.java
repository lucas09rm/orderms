package rods.rabbitmq.orderms.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import rods.rabbitmq.orderms.controller.dto.OrderResponse;
import rods.rabbitmq.orderms.entity.OrderEntity;

import java.util.Optional;

public interface OrderRepository extends MongoRepository<OrderEntity,Long> {
    Page<OrderEntity> findAllByCustomerId(Long customerId, PageRequest pageRequest);
}
