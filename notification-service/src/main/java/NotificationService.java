import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NotificationService {

    private static final String EXCHANGE_NAME = "orders";
    private static final String EXCHANGE_TYPE = "fanout";
    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args) throws Exception {

        // --- Крок А: підключення ---
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        factory.setPort(5672);
        factory.setUsername("guest");
        factory.setPassword("guest");

        System.out.println("NotificationService: підключення до RabbitMQ...");

        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();

        System.out.println("NotificationService: підключено успішно.");

        // --- Крок В: оголошення Exchange (того ж самого) ---
        channel.exchangeDeclare(EXCHANGE_NAME, EXCHANGE_TYPE);

        // --- Крок В: створення тимчасової черги ---
        String queueName = channel.queueDeclare().getQueue();
        System.out.println("Створено чергу: " + queueName);

        // --- Крок В: прив'язка черги до Exchange ---
        channel.queueBind(queueName, EXCHANGE_NAME, "");
        System.out.println("Чергу прив'язано до exchange '" + EXCHANGE_NAME + "'.");
        System.out.println("========================================================");
        System.out.println("NotificationService запущено. Очікування повідомлень...");
        System.out.println("========================================================");

        // --- Крок В: реалізація DeliverCallback ---
        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
            String time = LocalDateTime.now().format(FORMATTER);

            System.out.println("[" + time + "] Отримано нове замовлення:");
            System.out.println("  " + message);
            System.out.println("  --> Надсилаємо email-підтвердження клієнту...");
            System.out.println("  --> Оновлюємо статус замовлення в базі даних...");
            System.out.println("--------------------------------------------------------");
        };

        // autoAck=true: повідомлення підтверджується автоматично після отримання
        channel.basicConsume(queueName, true, deliverCallback, consumerTag ->
            System.out.println("Підписку скасовано: " + consumerTag)
        );

        // Утримуємо процес живим (підписник має працювати безперервно)
        Object lock = new Object();
        synchronized (lock) {
            lock.wait();
        }
    }
}
