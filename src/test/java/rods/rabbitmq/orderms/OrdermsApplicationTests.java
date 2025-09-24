package rods.rabbitmq.orderms;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OrdermsApplicationTests {

    @Test
    void contextLoads() {
        assertThat(true).isTrue(); // só garante que a aplicação sobe
    }
}