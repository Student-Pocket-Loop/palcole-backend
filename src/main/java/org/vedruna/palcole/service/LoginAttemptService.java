package org.vedruna.palcole.service;

import java.util.Locale;
import lombok.AllArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

/** Servicio para contabilizar en caché los intentos fallidos de inicio de sesión. */
@Service
@AllArgsConstructor
public class LoginAttemptService {

  /** Nombre de la caché que guarda los intentos fallidos. */
  public static final String LOGIN_ATTEMPTS_CACHE = "loginAttempts";

  /** Umbral de intentos fallidos antes de aplicar el bloqueo. */
  public static final int MAX_ATTEMPTS = 3;

  /** Gestor que proporciona la caché del contador de intentos fallidos. */
  private final CacheManager cacheManager;

  /**
   * Incrementa el contador de intentos fallidos y devuelve su nuevo valor.
   *
   * @param key nombre de usuario que identifica el contador
   * @return contador actualizado, o cero si no hay una clave válida o caché disponible
   */
  public synchronized int loginFailed(String key) {
    String normalizedKey = normalizeKey(key);
    if (normalizedKey == null) {
      return 0;
    }
    Cache cache = cacheManager.getCache(LOGIN_ATTEMPTS_CACHE);
    if (cache == null) {
      return 0;
    }
    Integer attempts = cache.get(normalizedKey, Integer.class);
    int currentAttempts = (attempts == null ? 0 : attempts) + 1;
    cache.put(normalizedKey, currentAttempts);
    return currentAttempts;
  }

  /**
   * Reinicia el contador tras iniciar sesión o guardar el bloqueo de cuenta.
   *
   * @param key nombre de usuario que identifica el contador
   */
  public synchronized void loginSucceeded(String key) {
    String normalizedKey = normalizeKey(key);
    if (normalizedKey == null) {
      return;
    }
    Cache cache = cacheManager.getCache(LOGIN_ATTEMPTS_CACHE);
    if (cache != null) {
      cache.evict(normalizedKey);
    }
  }

  /**
   * Indica si el contador en caché ha alcanzado el límite temporal de intentos.
   *
   * @param key nombre de usuario que identifica el contador
   * @return {@code true} si el contador ha alcanzado el umbral
   */
  public boolean isBlocked(String key) {
    String normalizedKey = normalizeKey(key);
    if (normalizedKey == null) {
      return false;
    }
    Cache cache = cacheManager.getCache(LOGIN_ATTEMPTS_CACHE);
    if (cache == null) {
      return false;
    }
    Integer attempts = cache.get(normalizedKey, Integer.class);
    return attempts != null && attempts >= MAX_ATTEMPTS;
  }

  /**
   * Normaliza el nombre de usuario para agrupar sus intentos en una sola entrada.
   *
   * @param key nombre de usuario introducido
   * @return clave normalizada o nulo si está vacía
   */
  private String normalizeKey(String key) {
    if (key == null || key.isBlank()) {
      return null;
    }
    return key.trim().toLowerCase(Locale.ROOT);
  }
}
