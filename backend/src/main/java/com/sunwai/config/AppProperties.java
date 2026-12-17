package com.sunwai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Typed wrapper for the sunwai.* entries in application.yml.
 * All values come from environment variables — never hardcoded.
 * Registered via @EnableConfigurationProperties in SunwaiApplication.
 */
@ConfigurationProperties(prefix = "sunwai")
public class AppProperties {

    private Cors cors = new Cors();
    private Security security = new Security();
    private Encryption encryption = new Encryption();

    public Cors getCors() { return cors; }
    public void setCors(Cors cors) { this.cors = cors; }

    public Security getSecurity() { return security; }
    public void setSecurity(Security security) { this.security = security; }

    public Encryption getEncryption() { return encryption; }
    public void setEncryption(Encryption encryption) { this.encryption = encryption; }

    public static class Cors {
        private String allowedOrigins = "http://localhost:5173";
        public String getAllowedOrigins() { return allowedOrigins; }
        public void setAllowedOrigins(String allowedOrigins) { this.allowedOrigins = allowedOrigins; }
        public String[] getAllowedOriginsArray() {
            return java.util.Arrays.stream(allowedOrigins.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
        }
    }

    public static class Security {
        private int lockoutMinutes = 15;
        public int getLockoutMinutes() { return lockoutMinutes; }
        public void setLockoutMinutes(int lockoutMinutes) { this.lockoutMinutes = lockoutMinutes; }
    }

    public static class Encryption {
        /** Base64-encoded 32-byte AES key. Must never be logged or stored. */
        private String key = "";
        public String getKey() { return key; }
        public void setKey(String key) { this.key = key; }
    }
}
