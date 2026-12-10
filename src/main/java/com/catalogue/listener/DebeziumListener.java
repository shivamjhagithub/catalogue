package com.catalogue.listener;

import com.catalogue.entity.Product;
import com.catalogue.repository.ProductRepository;
import com.catalogue.search.ProductSearchRepository;
import com.catalogue.service.ProductService;
import io.debezium.config.Configuration;
import io.debezium.engine.ChangeEvent;
import io.debezium.engine.DebeziumEngine;
import io.debezium.engine.format.Json;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
@Slf4j
public class DebeziumListener {

    private final DebeziumEngine<ChangeEvent<String, String>> engine;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductSearchRepository productSearchRepository;

    public DebeziumListener(Configuration debeziumConfig) {
        this.engine = DebeziumEngine.create(Json.class)
                .using(debeziumConfig.asProperties())
                .notifying(this::handleChangeEvent)
                .build();
    }

    @PostConstruct
    private void start() {
        executor.execute(engine);
        log.info("Debezium CDC engine started");
    }

    @PreDestroy
    private void stop() throws IOException {
        if (engine != null) {
            engine.close();
        }
        executor.shutdown();
        log.info("Debezium CDC engine stopped");
    }

    private void handleChangeEvent(ChangeEvent<String, String> event) {
        if (event.value() == null) return;

        try {
            JsonNode payload = objectMapper.readTree(event.value());
            JsonNode source = payload.path("payload").path("source");
            String table = source.path("table").asText();
            String operation = payload.path("payload").path("op").asText();

            log.debug("CDC event: table={}, op={}", table, operation);

            switch (table) {
                case "product" -> handleProductChange(payload.path("payload"), operation);
                case "product_attribute" -> handleProductAttributeChange(payload.path("payload"), operation);
                case "product_price" -> handleProductPriceChange(payload.path("payload"), operation);
            }
        } catch (Exception e) {
            log.error("Error processing CDC event: {}", e.getMessage(), e);
        }
    }

    private void handleProductChange(JsonNode payload, String operation) {
        if ("d".equals(operation)) {
            JsonNode before = payload.path("before");
            String productId = String.valueOf(before.path("id").asLong());
            productSearchRepository.deleteById(productId);
            log.info("CDC: Deleted product {} from Elasticsearch", productId);
            return;
        }

        JsonNode after = payload.path("after");
        Long productId = after.path("id").asLong();
        productRepository.findById(productId).ifPresent(product -> {
            productService.indexProduct(product);
            log.info("CDC: Indexed product {} in Elasticsearch", productId);
        });
    }

    private void handleProductAttributeChange(JsonNode payload, String operation) {
        JsonNode data = "d".equals(operation) ? payload.path("before") : payload.path("after");
        Long productId = data.path("product_id").asLong();
        productRepository.findById(productId).ifPresent(product -> {
            productService.indexProduct(product);
            log.info("CDC: Re-indexed product {} after attribute change", productId);
        });
    }

    private void handleProductPriceChange(JsonNode payload, String operation) {
        JsonNode data = "d".equals(operation) ? payload.path("before") : payload.path("after");
        Long productId = data.path("product_id").asLong();
        productRepository.findById(productId).ifPresent(product -> {
            productService.indexProduct(product);
            log.info("CDC: Re-indexed product {} after price change", productId);
        });
    }
}
