package net.lax1dude.eaglercraft.sp.relay;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration loader for EaglerSPRelay
 * Reads settings from relayConfig.ini
 */
public class RelayConfig {
    
    private static final String CONFIG_FILE = "relayConfig.ini";
    private Map<String, String> config = new HashMap<>();

    public RelayConfig() {
        loadConfig();
    }

    private void loadConfig() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CONFIG_FILE))) {
            String line;
            String currentSection = null;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                
                // Skip comments and empty lines
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                
                // Handle sections [SectionName]
                if (line.startsWith("[") && line.endsWith("]")) {
                    currentSection = line.substring(1, line.length() - 1);
                    continue;
                }
                
                // Handle key-value pairs
                if (line.contains(":")) {
                    String[] parts = line.split(":", 2);
                    String key = (currentSection != null ? currentSection + "." : "") + parts[0].trim();
                    String value = parts.length > 1 ? parts[1].trim() : "";
                    config.put(key, value);
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load config file " + CONFIG_FILE + ": " + e.getMessage());
        }
    }

    public String getString(String key, String defaultValue) {
        return config.getOrDefault(key, defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        try {
            String value = config.get(key);
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = config.get(key);
        if (value == null) return defaultValue;
        return value.equalsIgnoreCase("true") || value.equalsIgnoreCase("yes") || value.equals("1");
    }
}
