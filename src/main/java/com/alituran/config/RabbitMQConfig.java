package com.alituran.config;


import com.alituran.utils.RabbitMQConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {


    @Bean
    public TopicExchange topicExchangeProduct() {return new TopicExchange(RabbitMQConstants.PRODUCT_EXCHANGE_NAME);}

    @Bean
    public Queue queueProduct() {return new Queue(RabbitMQConstants.PRODUCT_QUEUE_NAME);}


    @Bean
    public Binding bindingProduct(TopicExchange topicExchangeProduct, Queue queueProduct) {
        return BindingBuilder.bind(queueProduct).to(topicExchangeProduct).
                with(RabbitMQConstants.ROUTING_KEY_PRODUCT);
    }


    @Bean
    public MessageConverter getMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

}
