package com.example.makers_api.domain.port;

import com.example.makers_api.domain.model.User;

public interface TokenProviderPort {
    String generateToken(User user);

    long getExpirationMs();
}
