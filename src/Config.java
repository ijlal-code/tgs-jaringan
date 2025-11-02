import java.util.Collection;

public interface Config {


    Collection<String> getAllowedIps(); //
    Collection<String> getDeniedIps(); //

    Collection<String> getSensitiveKeywords(); // BARU

}