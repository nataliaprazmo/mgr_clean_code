package tomasz.test.adapters;

import org.springframework.stereotype.Component;
import tomasz.test.config.SpringJwtConfig;
import tomasz.test.config.interfaces.JwtConfig;

@Component
public class SpringJwtConfigAdapter implements JwtConfig {
    SpringJwtConfig springJwtConfig;
    public SpringJwtConfigAdapter(SpringJwtConfig springJwtConfig){
        this.springJwtConfig = springJwtConfig;
    }
    @Override
    public String getSecret() {
        return springJwtConfig.getSecret();
    }

    @Override
    public Long getExpiration() {
        return springJwtConfig.getExpiration();
    }
}
