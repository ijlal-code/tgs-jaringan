import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Properties;

public class ConfigReader {


    final Collection<String> allowedIps; //
    final Collection<String> deniedIps; //
    final Collection<String> sensitiveKeywords; // BARU

    public ConfigReader() {
        final Properties filterProperties = new Properties(); //
        try {
            filterProperties.load(getClass().getClassLoader().getResourceAsStream("filter.properties")); //
        } catch (IOException ignored) {
        } finally {
            final String allowedIpsCSV = filterProperties.getProperty("allowed"); //
            final String deniedIpsCSV = filterProperties.getProperty("denied"); //
            final String sensitiveKeywordsCSV = filterProperties.getProperty("sensitive_keywords"); // BARU

            allowedIps = allowedIpsCSV != null ? Arrays.asList(allowedIpsCSV.split(",")) : Collections.emptyList(); //
            deniedIps = Arrays.asList(deniedIpsCSV.split(",")); //
            sensitiveKeywords = sensitiveKeywordsCSV != null ? Arrays.asList(sensitiveKeywordsCSV.split(",")) : Collections.emptyList(); // BARU
        }
    }

    public Config getConfig() {
        return new Config() {
            @Override
            public Collection<String> getAllowedIps() {
                return allowedIps; //
            }

            @Override
            public Collection<String> getDeniedIps() {
                return deniedIps; //
            }

            @Override
            public Collection<String> getSensitiveKeywords() {
                return sensitiveKeywords; // BARU
            }
        };
    }
}