package com.f4ken0name.github.petservice.rabbitmq;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {
    public static final String PET_SAVE_QUEUE = "rpc.pet.save";
    public static final String PET_UPDATE_QUEUE = "rpc.pet.update";
    public static final String PET_GET_QUEUE = "rpc.pet.get";
    public static final String PET_LIST_QUEUE = "rpc.pet.list";
    public static final String PET_DELETE_QUEUE = "rpc.pet.delete";
    public static final String PET_FRIEND_ADD_QUEUE = "rpc.pet.friend.add";
    public static final String PET_FRIEND_REMOVE_QUEUE = "rpc.pet.friend.remove";
    public static final String PET_OWNERSHIP_CHECK_QUEUE = "rpc.pet.ownership.check";
    @Bean
    Queue petSaveQueue() {
        return new Queue(PET_SAVE_QUEUE, true);
    }
    @Bean
    Queue petUpdateQueue() {
        return new Queue(PET_UPDATE_QUEUE, true);
    }
    @Bean
    Queue petGetQueue() {
        return new Queue(PET_GET_QUEUE, true);
    }
    @Bean
    Queue petListQueue() {
        return new Queue(PET_LIST_QUEUE, true);
    }
    @Bean
    Queue petDeleteQueue() {
        return new Queue(PET_DELETE_QUEUE, true);
    }
    @Bean
    Queue petFriendAddQueue() {
        return new Queue(PET_FRIEND_ADD_QUEUE, true);
    }
    @Bean
    Queue petFriendRemoveQueue() {
        return new Queue(PET_FRIEND_REMOVE_QUEUE, true);
    }
    @Bean
    Queue petOwnershipCheckQueue() {
        return new Queue(PET_OWNERSHIP_CHECK_QUEUE, true);
    }
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter jsonConverter
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonConverter);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}