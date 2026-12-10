package com.catalogue.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DebeziumConfig {

    @Value("${debezium.connector.database.hostname:localhost}")
    private String dbHostname;

    @Value("${debezium.connector.database.port:3306}")
    private String dbPort;

    @Value("${debezium.connector.database.user:root}")
    private String dbUser;

    @Value("${debezium.connector.database.password:root}")
    private String dbPassword;

    @Value("${debezium.connector.database.server.id:1}")
    private String serverId;

    @Value("${debezium.connector.database.server.name:catalogue_db}")
    private String serverName;

    @Value("${debezium.connector.database.include.list:catalogue_db}")
    private String dbIncludeList;

    @Value("${debezium.connector.table.include.list:}")
    private String tableIncludeList;

    @Value("${debezium.connector.schema.history.internal.file.filename:/tmp/dbhistory.dat}")
    private String schemaHistoryFile;

    @Value("${debezium.connector.offset.storage.file.filename:/tmp/offsets.dat}")
    private String offsetStorageFile;

    @Bean
    public io.debezium.config.Configuration debeziumConfiguration() {
        var builder = io.debezium.config.Configuration.create()
                .with("name", "catalogue-mysql-connector")
                .with("connector.class", "io.debezium.connector.mysql.MySqlConnector")
                .with("database.hostname", dbHostname)
                .with("database.port", dbPort)
                .with("database.user", dbUser)
                .with("database.password", dbPassword)
                .with("database.server.id", serverId)
                .with("database.server.name", serverName)
                .with("database.include.list", dbIncludeList)
                .with("topic.prefix", "catalogue")
                .with("schema.history.internal", "io.debezium.storage.file.history.FileSchemaHistory")
                .with("schema.history.internal.file.filename", schemaHistoryFile)
                .with("offset.storage", "org.apache.kafka.connect.storage.FileOffsetBackingStore")
                .with("offset.storage.file.filename", offsetStorageFile)
                .with("offset.flush.interval.ms", "5000");

        if (tableIncludeList != null && !tableIncludeList.isBlank()) {
            builder = builder.with("table.include.list", tableIncludeList);
        }

        return builder.build();
    }
}
