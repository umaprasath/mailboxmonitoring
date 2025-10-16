package com.pharmacovigilance.mailworkflow.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Configuration
public class EmailConfig {

    @Value("${email.host}")
    private String host;

    @Value("${email.port}")
    private int port;

    @Value("${email.username}")
    private String username;

    @Value("${email.password}")
    private String password;

    @Value("${email.protocol:imaps}")
    private String protocol;

    @Value("${email.folder:INBOX}")
    private String folder;

    @Value("${email.poll.interval:60000}")
    private long pollInterval;

    @Bean
    public Properties emailProperties() {
        Properties props = new Properties();
        props.setProperty("mail.store.protocol", protocol);
        props.setProperty("mail.imaps.host", host);
        props.setProperty("mail.imaps.port", String.valueOf(port));
        props.setProperty("mail.imaps.ssl.enable", "true");
        props.setProperty("mail.imaps.ssl.trust", "*");
        props.setProperty("mail.imaps.timeout", "30000");
        props.setProperty("mail.imaps.connectiontimeout", "30000");
        return props;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getProtocol() {
        return protocol;
    }

    public String getFolder() {
        return folder;
    }

    public long getPollInterval() {
        return pollInterval;
    }
}

