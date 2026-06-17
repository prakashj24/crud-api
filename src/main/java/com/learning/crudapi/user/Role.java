package com.learning.crudapi.user;

/**
 * Application roles. Spring Security expects authorities prefixed with {@code ROLE_};
 * we store the bare name here and add the prefix when building authorities.
 */
public enum Role {
    USER,
    ADMIN
}
