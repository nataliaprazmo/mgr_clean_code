package tomasz.test.config.interfaces;

public interface JwtConfig {
    String getSecret();

    Long getExpiration();
}
