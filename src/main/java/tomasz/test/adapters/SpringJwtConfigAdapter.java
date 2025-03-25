package tomasz.test.adapters;

import tomasz.test.config.SpringJwtConfig;
import tomasz.test.config.interfaces.JwtConfig;

//start l2 adapter

public class SpringJwtConfigAdapter implements JwtConfig {
    SpringJwtConfig springJwtConfig;

    public SpringJwtConfigAdapter(SpringJwtConfig springJwtConfig) {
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
