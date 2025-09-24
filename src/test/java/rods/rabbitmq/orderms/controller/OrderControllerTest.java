package rods.rabbitmq.orderms.controller;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import rods.rabbitmq.orderms.publisher.OrderPublish;
import rods.rabbitmq.orderms.service.OrderService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private OrderPublish orderPublish;

    @Test
    void shouldPublishOrder() throws Exception {
        String payload = """
            {
               "codigoPedido": 1001,
               "codigoCliente": 1,
               "itens": [
                   {"produto": "lápis", "quantidade": 100, "preco": 1.10}
               ]
            }   
            """;

        mockMvc.perform(post("/orders/publish")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk());
    }
}
