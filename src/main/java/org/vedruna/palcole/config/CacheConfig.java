package org.vedruna.palcole.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.cache.autoconfigure.CacheManagerCustomizer;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración personalizada de cachés Caffeine para casos con TTL específico.
 *
 * <p>Registra la caché de intentos de login con una expiración de escritura de 15 minutos, de modo
 * que el bloqueo temporal de una cuenta se libere automáticamente pasado ese periodo.
 */
@Configuration
public class CacheConfig {

  /** Nombre de la caché utilizada para contabilizar los intentos de login fallidos por usuario. */
  public static final String LOGIN_ATTEMPTS_CACHE = "loginAttempts";

  /**
   * Personaliza el gestor de cachés de Caffeine registrando la caché {@link #LOGIN_ATTEMPTS_CACHE}.
   *
   * <p>Cada entrada expira 15 minutos después de su última escritura y la caché admite un máximo de
   * 500 claves, limitando el consumo de memoria.
   *
   * @return personalizador que registra la caché de intentos de login en el gestor de Caffeine.
   */
  @Bean
  CacheManagerCustomizer<CaffeineCacheManager> loginAttemptsCacheCustomizer() {
    return cacheManager ->
        cacheManager.registerCustomCache(
            LOGIN_ATTEMPTS_CACHE,
            Caffeine.newBuilder().expireAfterWrite(15, TimeUnit.MINUTES).maximumSize(500).build());
  }
}
