package com.minitomcat.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.InputStream;

/**
 * server.xml Parser
 * Uses DOM parser to parse server.xml configuration files
 *
 * Interview Knowledge:
 * 1. server.xml contains Tomcat server-level configuration
 * 2. Configuration includes thread pool, connector, and I/O mode settings
 * 3. In Tomcat, server.xml structure includes Server, Service, Connector, and Engine elements
 *
 * Important Notes:
 * - server.xml has different purpose than web.xml
 * - Connector configuration determines I/O mode: BIO, NIO, APR
 * - Thread pool configuration affects concurrency and performance
 *
 * @author Mini Tomcat
 */
public class ServerXmlParser {

    private static final Logger logger = LoggerFactory.getLogger(ServerXmlParser.class);

    /**
     * Parse server.xml file
     *
     * @param serverXmlFile server.xml file
     * @return ServerConfig configuration object
     */
    public static ServerConfig parse(File serverXmlFile) {
        ServerConfig config = new ServerConfig();

        try {
            // 1. Create DocumentBuilder
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            // 2. Parse XML file
            Document document = builder.parse(serverXmlFile);
            document.getDocumentElement().normalize();

            // 3. Parse configuration elements
            parseConnector(document, config);
            parseThreadPool(document, config);

            logger.info("Successfully parsed server.xml: {}", serverXmlFile.getAbsolutePath());
            logger.debug("Configuration content: {}", config);

        } catch (Exception e) {
            logger.error("Failed to parse server.xml: " + serverXmlFile.getAbsolutePath(), e);
        }

        return config;
    }

    /**
     * Parse server.xml from InputStream
     *
     * @param inputStream server.xml input stream
     * @return ServerConfig configuration object
     */
    public static ServerConfig parse(InputStream inputStream) {
        ServerConfig config = new ServerConfig();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(inputStream);
            document.getDocumentElement().normalize();

            parseConnector(document, config);
            parseThreadPool(document, config);

            logger.info("Successfully parsed server.xml from input stream");
            logger.debug("Configuration content: {}", config);

        } catch (Exception e) {
            logger.error("Failed to parse server.xml from input stream", e);
        }

        return config;
    }

    /**
     * Parse Connector element
     * Interview: Connector configuration determines port and I/O mode
     */
    private static void parseConnector(Document document, ServerConfig config) {
        NodeList nodeList = document.getElementsByTagName("Connector");
        if (nodeList.getLength() > 0) {
            Element connector = (Element) nodeList.item(0);

            // Parse port
            String port = connector.getAttribute("port");
            if (port != null && !port.isEmpty()) {
                config.setPort(Integer.parseInt(port));
                logger.debug("Parsed port: {}", port);
            }

            // Parse protocol/I/O mode
            String protocol = connector.getAttribute("protocol");
            if (protocol != null && !protocol.isEmpty()) {
                // HTTP/1.1 can use BIO, NIO, or APR implementation
                if (protocol.contains("NIO")) {
                    config.setIoMode("NIO");
                } else if (protocol.contains("APR")) {
                    config.setIoMode("APR");
                } else {
                    config.setIoMode("BIO");
                }
                logger.debug("Parsed protocol: {} -> ioMode: {}", protocol, config.getIoMode());
            }

            // Parse max connections
            String maxConnections = connector.getAttribute("maxConnections");
            if (maxConnections != null && !maxConnections.isEmpty()) {
                config.setMaxConnections(Integer.parseInt(maxConnections));
            }

            // Parse connection timeout
            String connectionTimeout = connector.getAttribute("connectionTimeout");
            if (connectionTimeout != null && !connectionTimeout.isEmpty()) {
                config.setConnectionTimeout(Integer.parseInt(connectionTimeout));
            }
        }
    }

    /**
     * Parse Executor element (thread pool configuration)
     * Interview: Thread pool configuration for concurrent request handling
     */
    private static void parseThreadPool(Document document, ServerConfig config) {
        NodeList nodeList = document.getElementsByTagName("Executor");
        if (nodeList.getLength() > 0) {
            Element executor = (Element) nodeList.item(0);

            // Parse minimum spare threads (core pool size)
            String minSpareThreads = executor.getAttribute("minSpareThreads");
            if (minSpareThreads != null && !minSpareThreads.isEmpty()) {
                config.setCorePoolSize(Integer.parseInt(minSpareThreads));
                logger.debug("Parsed minSpareThreads: {}", minSpareThreads);
            }

            // Parse maximum threads
            String maxThreads = executor.getAttribute("maxThreads");
            if (maxThreads != null && !maxThreads.isEmpty()) {
                config.setMaxPoolSize(Integer.parseInt(maxThreads));
                logger.debug("Parsed maxThreads: {}", maxThreads);
            }

            // Parse max queue size
            String maxQueueSize = executor.getAttribute("maxQueueSize");
            if (maxQueueSize != null && !maxQueueSize.isEmpty()) {
                config.setQueueCapacity(Integer.parseInt(maxQueueSize));
                logger.debug("Parsed maxQueueSize: {}", maxQueueSize);
            }
        }
    }
}
