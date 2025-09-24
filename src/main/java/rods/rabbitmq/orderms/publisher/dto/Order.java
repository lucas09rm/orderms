package rods.rabbitmq.orderms.publisher.dto;

import rods.rabbitmq.orderms.listener.dto.OrderItemEvent;

import java.io.Serializable;
import java.util.List;

public class Order implements Serializable {

    public Long codigoPedido;
    private Long codigoCliente;
    private List<OrderItemEvent> itens;

    public Order() {}

    public Order(Long codigoPedido, Long codigoCliente, List<OrderItemEvent> itens) {
        this.codigoPedido = codigoPedido;
        this.codigoCliente = codigoCliente;
        this.itens = itens;
    }

    public List<OrderItemEvent> getItens() {
        return itens;
    }

    public void setItens(List<OrderItemEvent> itens) {
        this.itens = itens;
    }

    public Long getCodigoCliente() {
        return codigoCliente;
    }

    public void setCodigoCliente(Long codigoCliente) {
        this.codigoCliente = codigoCliente;
    }

    public Long getCodigoPedido() {
        return codigoPedido;
    }

    public void setCodigoPedido(Long codigoPedido) {
        this.codigoPedido = codigoPedido;
    }

    @Override
    public String toString() {
        return "Order{" +
                "codigoPedido=" + codigoPedido +
                ", codigoCliente=" + codigoCliente +
                ", itens=" + itens +
                '}';
    }
}