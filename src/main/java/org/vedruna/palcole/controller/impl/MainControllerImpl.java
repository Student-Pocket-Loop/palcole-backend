package org.vedruna.palcole.controller.impl;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.palcole.controller.MainController;
import org.vedruna.palcole.controller.dto.MainDto;

@CrossOrigin(origins = "http://localhost:4321")
@RestController
public class MainControllerImpl implements MainController {

  public ResponseEntity<MainDto> index() {
    return ResponseEntity.ok(new MainDto("Hello world desde endpoint publico"));
  }

  public ResponseEntity<MainDto> privateIndex() {
    return ResponseEntity.ok(new MainDto("Hello world desde endpoint private"));
  }

  public ResponseEntity<MainDto> adminIndex() {
    return ResponseEntity.ok(new MainDto("Hello world desde endpoint protegido para admin"));
  }
}
