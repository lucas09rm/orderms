package rods.rabbitmq.orderms.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import rods.rabbitmq.orderms.controller.OrderController;
import rods.rabbitmq.orderms.controller.dto.OrderRequest;
import rods.rabbitmq.orderms.entity.OrderEntity;
import rods.rabbitmq.orderms.listener.dto.OrderItemEvent;
import rods.rabbitmq.orderms.repository.OrderRepository;

import static org.awaitility.Awaitility.await;

@SpringBootTest
@ActiveProfiles("test")
public class OrderIntegrationTest {

    @Autowired
    private OrderController orderController;

    @Autowired
    private OrderRepository orderRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        // Limpar dados antigos
        orderRepository.deleteAll();
        mockMvc = MockMvcBuilders.standaloneSetup(orderController).build();
    }

    @Test
    void deveCriarPedidoESalvarNoMongoEPublicarNoRabbit() throws Exception {

        // Criar pedido de teste
        OrderRequest request = new OrderRequest(
                1001L,
                1L,
                List.of(
                        new OrderItemEvent("lápis", 100, BigDecimal.valueOf(1.1)),
                        new OrderItemEvent("borracha", 20, BigDecimal.valueOf(3))
                )
        );

        // Chamar endpoint que publica a mensagem
        mockMvc.perform(
                        post("/orders/publish")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(content().string("Pedido publicado com sucesso!"));

        // Aguarda até 10 segundos até o pedido aparecer no Mongo (listener assíncrono)
        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            var pedidos = orderRepository.findAllByCustomerId(1L, PageRequest.of(0, 10)).getContent();
            assertThat(pedidos).isNotEmpty();
            OrderEntity pedido = pedidos.get(0);
            assertThat(pedido.getOrderId()).isEqualTo(1001L);
            assertThat(pedido.getCustomerId()).isEqualTo(1L);
        });
    }
}
