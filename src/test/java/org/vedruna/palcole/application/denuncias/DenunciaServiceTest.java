package org.vedruna.palcole.application.denuncias;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.vedruna.palcole.domain.model.Denuncia;
import org.vedruna.palcole.domain.model.enums.MotivoDenuncia;
import org.vedruna.palcole.domain.ports.outbound.DenunciaStorage;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.denuncias.CrearDenunciaDTO;
import org.vedruna.palcole.persistance.model.UserEntity;

@ExtendWith(MockitoExtension.class)
class DenunciaServiceTest {

  @Mock private DenunciaStorage denunciaStorage;

  @InjectMocks private DenunciaService denunciaService;

  @AfterEach
  void limpiarContextoDeSeguridad() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void crearDenunciaUsaElIdDelUsuarioAutenticado() {
    UserEntity usuario = new UserEntity();
    usuario.setUserId(12);
    SecurityContextHolder.getContext()
        .setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated(
                usuario, "token", List.of(new SimpleGrantedAuthority("ROLE_USER"))));
    CrearDenunciaDTO request =
        new CrearDenunciaDTO(34, MotivoDenuncia.SPAM, "Contenido no deseado");
    Denuncia esperada =
        new Denuncia(
            1,
            12,
            "denunciante",
            "denunciante@example.com",
            34,
            "Artículo",
            null,
            8,
            MotivoDenuncia.SPAM,
            "Contenido no deseado",
            null,
            null,
            null,
            null);
    when(denunciaStorage.crearDenuncia(MotivoDenuncia.SPAM, "Contenido no deseado", 12, 34))
        .thenReturn(esperada);

    assertSame(esperada, denunciaService.crearDenuncia(request));
    verify(denunciaStorage).crearDenuncia(MotivoDenuncia.SPAM, "Contenido no deseado", 12, 34);
  }

  @Test
  void crearDenunciaRechazaLaFaltaDeUsuarioAutenticado() {
    SecurityContextHolder.clearContext();

    assertThrows(
        AccessDeniedException.class,
        () -> denunciaService.crearDenuncia(new CrearDenunciaDTO(34, MotivoDenuncia.OTRO, null)));
  }
}
