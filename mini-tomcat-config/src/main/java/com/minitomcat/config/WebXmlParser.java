package com.minitomcat.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * web.xml Parser
 * Uses DOM parser to parse web.xml configuration files
 *
 * Interview Knowledge:
 * 1. XML parsing methods: DOM, SAX, StAX
 * 2. DOM parser is suitable for small to medium-sized XML files (loads entire tree into memory)
 * 3. web.xml structure and configuration elements
 *
 * Important Notes:
 * - DOM vs SAX trade-offs (memory vs speed)
 * - web.xml element order matters
 * - Servlet 3.0+ supports annotations, web.xml becomes optional
 *
 * @author Mini Tomcat
 */
public class WebXmlParser {

    private static final Logger logger = LoggerFactory.getLogger(WebXmlParser.class);

    /**
     * Parse web.xml file
     *
     * @param webXmlFile web.xml file
     * @return WebAppConfig configuration object
     */
    public static WebAppConfig parse(File webXmlFile) {
        WebAppConfig config = new WebAppConfig();

        try {
            // 1. Create DocumentBuilder
            // Interview: DOM parser factory pattern
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            // 2. Parse XML file
            Document document = builder.parse(webXmlFile);

            // 3. Normalize document (removes empty text nodes, merges adjacent text)
            document.getDocumentElement().normalize();

            // 4. Parse configuration elements
            parseDisplayName(document, config);
            parseWelcomeFiles(document, config);
            parseSessionConfig(document, config);
            parseListeners(document, config);
            parseFilters(document, config);
            parseServlets(document, config);

            logger.info("Successfully parsed web.xml: {}", webXmlFile.getAbsolutePath());
            logger.debug("Configuration content: {}", config);

        } catch (Exception e) {
            logger.error("Failed to parse web.xml: " + webXmlFile.getAbsolutePath(), e);
        }

        return config;
    }

    /**
     * Parse web.xml from InputStream
     *
     * @param inputStream web.xml input stream
     * @return WebAppConfig configuration object
     */
    public static WebAppConfig parse(InputStream inputStream) {
        WebAppConfig config = new WebAppConfig();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(inputStream);
            document.getDocumentElement().normalize();

            parseDisplayName(document, config);
            parseWelcomeFiles(document, config);
            parseSessionConfig(document, config);
            parseListeners(document, config);
            parseFilters(document, config);
            parseServlets(document, config);

            logger.info("Successfully parsed web.xml from input stream");
            logger.debug("Configuration content: {}", config);

        } catch (Exception e) {
            logger.error("Failed to parse web.xml from input stream", e);
        }

        return config;
    }

    /**
     * Parse display-name element
     */
    private static void parseDisplayName(Document document, WebAppConfig config) {
        NodeList nodeList = document.getElementsByTagName("display-name");
        if (nodeList.getLength() > 0) {
            String displayName = nodeList.item(0).getTextContent().trim();
            config.setDisplayName(displayName);
            logger.debug("Parsed display-name: {}", displayName);
        }
    }

    /**
     * Parse welcome-file-list element
     * Interview: Default page list, accessed in order when requesting root path
     */
    private static void parseWelcomeFiles(Document document, WebAppConfig config) {
        NodeList nodeList = document.getElementsByTagName("welcome-file-list");
        if (nodeList.getLength() > 0) {
            Element welcomeFileList = (Element) nodeList.item(0);
            NodeList welcomeFiles = welcomeFileList.getElementsByTagName("welcome-file");

            List<String> files = new ArrayList<>();
            for (int i = 0; i < welcomeFiles.getLength(); i++) {
                String file = welcomeFiles.item(i).getTextContent().trim();
                files.add(file);
            }

            if (!files.isEmpty()) {
                config.setWelcomeFiles(files);
                logger.debug("Parsed welcome-file-list: {}", files);
            }
        }
    }

    /**
     * Parse session-config element
     * Interview: Session timeout configuration, default is 30 minutes
     */
    private static void parseSessionConfig(Document document, WebAppConfig config) {
        NodeList nodeList = document.getElementsByTagName("session-config");
        if (nodeList.getLength() > 0) {
            Element sessionConfig = (Element) nodeList.item(0);
            NodeList timeoutList = sessionConfig.getElementsByTagName("session-timeout");

            if (timeoutList.getLength() > 0) {
                String timeout = timeoutList.item(0).getTextContent().trim();
                config.setSessionTimeout(Integer.parseInt(timeout));
                logger.debug("Parsed session-timeout: {} minutes", timeout);
            }
        }
    }

    /**
     * Parse listener elements
     * Interview: Listener pattern, listens to lifecycle events
     */
    private static void parseListeners(Document document, WebAppConfig config) {
        NodeList nodeList = document.getElementsByTagName("listener");

        for (int i = 0; i < nodeList.getLength(); i++) {
            Element listenerElement = (Element) nodeList.item(i);

            String listenerClass = getElementText(listenerElement, "listener-class");

            ListenerDef listenerDef = new ListenerDef(listenerClass);
            config.addListener(listenerDef);

            logger.debug("Parsed listener: {}", listenerDef);
        }
    }

    /**
     * Parse filter elements
     * Interview: Filter configuration and URL pattern mapping
     */
    private static void parseFilters(Document document, WebAppConfig config) {
        // 1. Parse filter definitions
        NodeList filterList = document.getElementsByTagName("filter");
        Map<String, FilterDef> filterDefMap = new HashMap<>();

        for (int i = 0; i < filterList.getLength(); i++) {
            Element filterElement = (Element) filterList.item(i);

            String filterName = getElementText(filterElement, "filter-name");
            String filterClass = getElementText(filterElement, "filter-class");

            FilterDef filterDef = new FilterDef(filterName, filterClass, new String[0]);

            // Parse init-param
            parseInitParams(filterElement, filterDef.getInitParams());

            filterDefMap.put(filterName, filterDef);
        }

        // 2. Parse filter-mapping
        NodeList mappingList = document.getElementsByTagName("filter-mapping");

        for (int i = 0; i < mappingList.getLength(); i++) {
            Element mappingElement = (Element) mappingList.item(i);

            String filterName = getElementText(mappingElement, "filter-name");
            FilterDef filterDef = filterDefMap.get(filterName);

            if (filterDef != null) {
                // Parse url-pattern
                List<String> urlPatterns = getElementTextList(mappingElement, "url-pattern");
                filterDef.setUrlPatterns(urlPatterns.toArray(new String[0]));

                config.addFilter(filterDef);
                logger.debug("Parsed filter: {}", filterDef);
            }
        }
    }

    /**
     * Parse servlet elements
     * Interview: Servlet configuration, URL mapping, and load-on-startup order
     */
    private static void parseServlets(Document document, WebAppConfig config) {
        // 1. Parse servlet definitions
        NodeList servletList = document.getElementsByTagName("servlet");
        Map<String, ServletDef> servletDefMap = new HashMap<>();

        for (int i = 0; i < servletList.getLength(); i++) {
            Element servletElement = (Element) servletList.item(i);

            String servletName = getElementText(servletElement, "servlet-name");
            String servletClass = getElementText(servletElement, "servlet-class");

            ServletDef servletDef = new ServletDef(servletName, servletClass, new String[0]);

            // Parse init-param
            parseInitParams(servletElement, servletDef.getInitParams());

            // Parse load-on-startup
            String loadOnStartup = getElementText(servletElement, "load-on-startup");
            if (loadOnStartup != null && !loadOnStartup.isEmpty()) {
                servletDef.setLoadOnStartup(Integer.parseInt(loadOnStartup));
            }

            servletDefMap.put(servletName, servletDef);
        }

        // 2. Parse servlet-mapping
        NodeList mappingList = document.getElementsByTagName("servlet-mapping");

        for (int i = 0; i < mappingList.getLength(); i++) {
            Element mappingElement = (Element) mappingList.item(i);

            String servletName = getElementText(mappingElement, "servlet-name");
            ServletDef servletDef = servletDefMap.get(servletName);

            if (servletDef != null) {
                // Parse url-pattern
                List<String> urlPatterns = getElementTextList(mappingElement, "url-pattern");
                servletDef.setUrlPatterns(urlPatterns.toArray(new String[0]));

                config.addServlet(servletDef);
                logger.debug("Parsed servlet: {}", servletDef);
            }
        }
    }

    /**
     * Parse init-param elements
     */
    private static void parseInitParams(Element parentElement, Map<String, String> initParams) {
        NodeList paramList = parentElement.getElementsByTagName("init-param");

        for (int i = 0; i < paramList.getLength(); i++) {
            Element paramElement = (Element) paramList.item(i);

            String paramName = getElementText(paramElement, "param-name");
            String paramValue = getElementText(paramElement, "param-value");

            if (paramName != null && paramValue != null) {
                initParams.put(paramName, paramValue);
            }
        }
    }

    /**
     * Get element text content (single element)
     */
    private static String getElementText(Element parent, String tagName) {
        NodeList nodeList = parent.getElementsByTagName(tagName);
        if (nodeList.getLength() > 0) {
            return nodeList.item(0).getTextContent().trim();
        }
        return null;
    }

    /**
     * Get element text content (multiple elements)
     */
    private static List<String> getElementTextList(Element parent, String tagName) {
        List<String> result = new ArrayList<>();
        NodeList nodeList = parent.getElementsByTagName(tagName);

        for (int i = 0; i < nodeList.getLength(); i++) {
            String text = nodeList.item(i).getTextContent().trim();
            result.add(text);
        }

        return result;
    }
}
