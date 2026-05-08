package com.unicom.iotdatahandleservice.starter.config;

import com.taosdata.jdbc.TSDBDriver;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Properties;
import lombok.extern.slf4j.Slf4j;

/**
 * IoTDB配置
 *
 * @author GuoHuixu
 */
@Slf4j
@Configuration
@Getter
public class TSDBConfig {

    @Value("127.0.0.1")
    private String host;

    @Value("6041")
    private int port;

    @Value("127.0.1.1:6041")
    private List<String> nodeUrls;

    @Value("root")
    private String username;

    @Value("taosdata")
    private String password;

    @Value("demo")
    private String tdDbName;

    @Value("3650")
    private int dataKeepDays;

    @Bean(name = "tsdbConn")
    public Connection getConnection() {
        String url = "jdbc:TAOS-WS://" + this.host + ":" + this.port + "/?user=root&password=taosdata";
        Properties properties = new Properties();
        // Use an efficient writing mode
        properties.setProperty(TSDBDriver.PROPERTY_KEY_ASYNC_WRITE, "stmt");
        // The maximum number of rows to be batched in a single write request
        properties.setProperty(TSDBDriver.PROPERTY_KEY_BATCH_SIZE_BY_ROW, "10000");
        // The maximum number of rows to be cached in the queue (for each backend write
        // thread)
        properties.setProperty(TSDBDriver.PROPERTY_KEY_CACHE_SIZE_BY_ROW, "100000");
        // Number of backend write threads
        properties.setProperty(TSDBDriver.PROPERTY_KEY_BACKEND_WRITE_THREAD_NUM, "5");
        // Enable this option to automatically reconnect when the connection is broken
        properties.setProperty(TSDBDriver.PROPERTY_KEY_ENABLE_AUTO_RECONNECT, "true");
        // The maximum time to wait for a write request to be processed by the server in
        // milliseconds
        properties.setProperty(TSDBDriver.PROPERTY_KEY_MESSAGE_WAIT_TIMEOUT, "5000");
        // Enable this option to copy data when modifying binary data after the
        // `addBatch` method is called
        properties.setProperty(TSDBDriver.PROPERTY_KEY_COPY_DATA, "false");
        // Enable this option to check the length of the sub-table name and the length
        // of variable-length data types
        properties.setProperty(TSDBDriver.PROPERTY_KEY_STRICT_CHECK, "false");

        Connection conn;
        try {
            conn = DriverManager.getConnection(url, properties);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("CREATE DATABASE IF NOT EXISTS " + tdDbName);
                stmt.execute("USE " + tdDbName);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return conn;
    }
}
