package com.adidas.products.jms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import com.adidas.products.model.Product;

@Component
public class ProductTransfer {

    private static final Logger logger = LoggerFactory.getLogger(ProductTransfer.class);

    @Autowired
    private JmsTemplate template;

    @Value("${product.stream.target.queue}")
    private String targetQueue;

    @Value("${product.stream.source.queue}")
    private String sourceQueue;

    /**
     * Method to receive object from inbound JMS queue.
     * @param product Product object to be transferred for persistence.
     */
    @JmsListener(destination = "${product.stream.source.queue}", containerFactory = "productFactory")
    public void receiveMessage(final Product product) {
        logger.info("Received product message from queue '{}': Product ID={}, Name={}", 
                sourceQueue, product.getId(), product.getName());
        try {
            sendMessage(product);
            logger.info("Successfully processed and forwarded product: ID={}, Name={}", 
                    product.getId(), product.getName());
        } catch (Exception e) {
            logger.error("Error processing product message: ID={}, Name={}", 
                    product != null ? product.getId() : "unknown", 
                    product != null ? product.getName() : "unknown", e);
            throw e;
        }
    }

    /**
     * Method to send object to target queue for persistence.
     * @param product Product object to persist.
     */
    public void sendMessage(Product product) {
        logger.info("Sending product to target queue '{}': Product ID={}, Name={}", 
                targetQueue, product.getId(), product.getName());
        try {
            template.convertAndSend(targetQueue, product);
            logger.info("Successfully sent product to queue '{}': Product ID={}, Name={}", 
                    targetQueue, product.getId(), product.getName());
        } catch (Exception e) {
            logger.error("Error sending product to queue '{}': Product ID={}, Name={}", 
                    targetQueue, product.getId(), product.getName(), e);
            throw e;
        }
    }
}
