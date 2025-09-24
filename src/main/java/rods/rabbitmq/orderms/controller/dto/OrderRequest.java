package rods.rabbitmq.orderms.controller.dto;
import rods.rabbitmq.orderms.listener.dto.OrderItemEvent;
import java.util.List;

public record OrderRequest (Long codigoPedido,
                            Long codigoCliente,
                            List<OrderItemEvent> itens){
}
