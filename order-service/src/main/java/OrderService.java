import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import model.Order;

public class OrderService {

    private static final String EXCHANGE_NAME = "orders";
    private static final String EXCHANGE_TYPE = "fanout";

    public static void main(String[] args) throws Exception {

        // --- Крок А: підключення ---
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        factory.setPort(5672);
        factory.setUsername("guest");
        factory.setPassword("guest");

        System.out.println("OrderService: підключення до RabbitMQ...");

        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {

            System.out.println("OrderService: підключено успішно.");

            // --- Крок Б: оголошення Exchange ---
            channel.exchangeDeclare(EXCHANGE_NAME, EXCHANGE_TYPE);
            System.out.println("Exchange '" + EXCHANGE_NAME + "' (тип: " + EXCHANGE_TYPE + ") оголошено.");
            System.out.println("--------------------------------------------------------");

            // Тестові замовлення
            Order[] orders = {
                new Order("Laptop Dell XPS", 1, 45999.00),
                new Order("Mechanical Keyboard", 2, 3200.50),
                new Order("USB-C Hub", 3, 899.99),
                new Order("4K Monitor", 1, 18500.00),
                new Order("Wireless Mouse", 2, 1250.00)
            };

            for (Order order : orders) {
                String message = order.toJson();

                // --- Крок Б: відправка повідомлення ---
                channel.basicPublish(
                    EXCHANGE_NAME,  // Exchange
                    "",             // routing key (порожній для fanout)
                    null,
                    message.getBytes("UTF-8")
                );

                System.out.println("Відправлено: " + message);
                Thread.sleep(500);
            }

            System.out.println("--------------------------------------------------------");
            System.out.println("OrderService: усі замовлення відправлено.");
        }
    }
}
