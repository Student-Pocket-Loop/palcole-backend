package org.vedruna.palcole.config;

import lombok.AllArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.vedruna.palcole.application.User.AdminUpdateUserUseCaseImpl;
import org.vedruna.palcole.application.User.ChangePasswordUseCaseImpl;
import org.vedruna.palcole.application.User.DeleteUserUseCaseImpl;
import org.vedruna.palcole.application.User.NewUserUseCaseImpl;
import org.vedruna.palcole.application.User.SelectAllUsersUseCaseImpl;
import org.vedruna.palcole.application.User.SelectPublicUserProfileUseCaseImpl;
import org.vedruna.palcole.application.User.SelectUserByIdUseCaseImpl;
import org.vedruna.palcole.application.User.UpdateUserUseCaseImpl;
import org.vedruna.palcole.application.academicItemImages.DeleteAcademicItemImageUseCaseImpl;
import org.vedruna.palcole.application.academicItemImages.DeleteAcademicItemWithImagesUseCaseImpl;
import org.vedruna.palcole.application.academicItemImages.NewAcademicItemImageUseCaseImpl;
import org.vedruna.palcole.application.academicItemImages.NewAcademicItemWithImagesUseCaseImpl;
import org.vedruna.palcole.application.academicItemImages.SelectAcademicItemImageByIdUseCaseImpl;
import org.vedruna.palcole.application.academicItemImages.SelectAllAcademicItemImagesUseCaseImpl;
import org.vedruna.palcole.application.academicItemImages.UpdateAcademicItemImageUseCaseImpl;
import org.vedruna.palcole.application.academicItems.DeleteAcademicItemUseCaseImpl;
import org.vedruna.palcole.application.academicItems.NewAcademicItemUseCaseImpl;
import org.vedruna.palcole.application.academicItems.SelectAcademicItemByIdUseCaseImpl;
import org.vedruna.palcole.application.academicItems.SelectAllAcademicItemsUseCaseImpl;
import org.vedruna.palcole.application.academicItems.SelectAvailableAcademicItemsUseCaseImpl;
import org.vedruna.palcole.application.academicItems.UpdateAcademicItemUseCaseImpl;
import org.vedruna.palcole.application.categories.DeleteCategoryUseCaseImpl;
import org.vedruna.palcole.application.categories.NewCategoryUseCaseImpl;
import org.vedruna.palcole.application.categories.SelectAllCategoriesUseCaseImpl;
import org.vedruna.palcole.application.categories.SelectCategoryByIdUseCaseImpl;
import org.vedruna.palcole.application.categories.UpdateCategoryUseCaseImpl;
import org.vedruna.palcole.application.conversations.DeleteConversationUseCaseImpl;
import org.vedruna.palcole.application.conversations.NewConversationUseCaseImpl;
import org.vedruna.palcole.application.conversations.SelectAllConversationsUseCaseImpl;
import org.vedruna.palcole.application.conversations.SelectConversationByIdUseCaseImpl;
import org.vedruna.palcole.application.conversations.SelectMyConversationsUseCaseImpl;
import org.vedruna.palcole.application.conversations.UpdateConversationUseCaseImpl;
import org.vedruna.palcole.application.favoritePromotions.DeleteFavoritePromotionUseCaseImpl;
import org.vedruna.palcole.application.favoritePromotions.NewFavoritePromotionUseCaseImpl;
import org.vedruna.palcole.application.favoritePromotions.SelectAllFavoritePromotionsUseCaseImpl;
import org.vedruna.palcole.application.favoritePromotions.SelectFavoritePromotionByIdUseCaseImpl;
import org.vedruna.palcole.application.favoritePromotions.UpdateFavoritePromotionUseCaseImpl;
import org.vedruna.palcole.application.favouriteitems.DeleteFavoriteItemUseCaseImpl;
import org.vedruna.palcole.application.favouriteitems.NewFavoriteItemUseCaseImpl;
import org.vedruna.palcole.application.favouriteitems.SelectAllFavoriteItemsUseCaseImpl;
import org.vedruna.palcole.application.favouriteitems.SelectFavoriteItemByIdUseCaseImpl;
import org.vedruna.palcole.application.favouriteitems.UpdateFavoriteItemUseCaseImpl;
import org.vedruna.palcole.application.marketplace.MarketplaceTransactionUseCaseImpl;
import org.vedruna.palcole.application.messages.DeleteMessageUseCaseImpl;
import org.vedruna.palcole.application.messages.NewMessageUseCaseImpl;
import org.vedruna.palcole.application.messages.SelectAllMessagesUseCaseImpl;
import org.vedruna.palcole.application.messages.SelectConversationMessagesUseCaseImpl;
import org.vedruna.palcole.application.messages.SelectMessageByIdUseCaseImpl;
import org.vedruna.palcole.application.messages.UpdateMessageUseCaseImpl;
import org.vedruna.palcole.application.promotions.DeletePromotionUseCaseImpl;
import org.vedruna.palcole.application.promotions.NewPromotionUseCaseImpl;
import org.vedruna.palcole.application.promotions.SelectAllPromotionsUseCaseImpl;
import org.vedruna.palcole.application.promotions.SelectPromotionByIdUseCaseImpl;
import org.vedruna.palcole.application.promotions.UpdatePromotionUseCaseImpl;
import org.vedruna.palcole.application.reviews.ReviewUseCaseImpl;
import org.vedruna.palcole.application.role.DeleteRoleUseCaseImpl;
import org.vedruna.palcole.application.role.NewRoleUseCaseImpl;
import org.vedruna.palcole.application.role.SelectAllRolesUseCaseImpl;
import org.vedruna.palcole.application.role.SelectRoleByIdUseCaseImpl;
import org.vedruna.palcole.application.role.UpdateRoleUseCaseImpl;
import org.vedruna.palcole.domain.exception.users.AuthenticationUserNotFoundException;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.DeleteAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.DeleteAcademicItemWithImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemWithImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAcademicItemImageByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAllAcademicItemImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.UpdateAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.DeleteAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.NewAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.SelectAcademicItemByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.SelectAllAcademicItemsUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.SelectAvailableAcademicItemsUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.UpdateAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.categories.DeleteCategoryUseCase;
import org.vedruna.palcole.domain.ports.inbound.categories.NewCategoryUseCase;
import org.vedruna.palcole.domain.ports.inbound.categories.SelectAllCategoriesUseCase;
import org.vedruna.palcole.domain.ports.inbound.categories.SelectCategoryByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.categories.UpdateCategoryUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.DeleteConversationUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.NewConversationUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectAllConversationsUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectConversationByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectMyConversationsUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.UpdateConversationUseCase;
import org.vedruna.palcole.domain.ports.inbound.favoritePromotions.DeleteFavoritePromotionUseCase;
import org.vedruna.palcole.domain.ports.inbound.favoritePromotions.NewFavoritePromotionUseCase;
import org.vedruna.palcole.domain.ports.inbound.favoritePromotions.SelectAllFavoritePromotionsUseCase;
import org.vedruna.palcole.domain.ports.inbound.favoritePromotions.SelectFavoritePromotionByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.favoritePromotions.UpdateFavoritePromotionUseCase;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.DeleteFavoriteItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.NewFavoriteItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.SelectAllFavoriteItemsUseCase;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.SelectFavoriteItemByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.UpdateFavoriteItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.marketplace.MarketplaceTransactionUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.DeleteMessageUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.NewMessageUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.SelectAllMessagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.SelectConversationMessagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.SelectMessageByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.UpdateMessageUseCase;
import org.vedruna.palcole.domain.ports.inbound.promotions.DeletePromotionUseCase;
import org.vedruna.palcole.domain.ports.inbound.promotions.NewPromotionUseCase;
import org.vedruna.palcole.domain.ports.inbound.promotions.SelectAllPromotionsUseCase;
import org.vedruna.palcole.domain.ports.inbound.promotions.SelectPromotionByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.promotions.UpdatePromotionUseCase;
import org.vedruna.palcole.domain.ports.inbound.reviews.ReviewUseCase;
import org.vedruna.palcole.domain.ports.inbound.role.DeleteRoleUseCase;
import org.vedruna.palcole.domain.ports.inbound.role.NewRoleUseCase;
import org.vedruna.palcole.domain.ports.inbound.role.SelectAllRolesUseCase;
import org.vedruna.palcole.domain.ports.inbound.role.SelectRoleByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.role.UpdateRoleUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.AdminUpdateUserUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.ChangePasswordUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.DeleteUserUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.NewUserUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.SelectAllUsersUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.SelectPublicUserProfileUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.SelectUserByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.UpdateUserUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;
import org.vedruna.palcole.domain.ports.outbound.CategoryStorage;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;
import org.vedruna.palcole.domain.ports.outbound.FavoriteItemStorage;
import org.vedruna.palcole.domain.ports.outbound.FavoritePromotionStorage;
import org.vedruna.palcole.domain.ports.outbound.MarketplaceTransactionStorage;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;
import org.vedruna.palcole.domain.ports.outbound.PromotionStorage;
import org.vedruna.palcole.domain.ports.outbound.PublicUserProfileStorage;
import org.vedruna.palcole.domain.ports.outbound.ReviewStorage;
import org.vedruna.palcole.domain.ports.outbound.RoleStorage;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;
import org.vedruna.palcole.persistance.repository.UserRepository;

/**
 * Clase de configuración principal para definir los Beans relacionados con la seguridad de la
 * aplicación (Spring Security) y con los casos de uso de la arquitectura hexagonal.
 *
 * <p>Es responsable de configurar el gestor de autenticación, el proveedor de autenticación, el
 * servicio de detalles de usuario y el codificador de contraseñas. Además, actúa como punto de
 * ensamblaje entre los puertos de entrada (casos de uso) y sus implementaciones, inyectando los
 * puertos de salida (storages) correspondientes.
 */
@Configuration
@ConfigurationPropertiesScan
@AllArgsConstructor
public class ApplicationConfig {

  /** Repositorio utilizado para acceder a los datos de los usuarios. */
  private final UserRepository userRepo;

  /**
   * Define el Bean de AuthenticationManager.
   *
   * <p>AuthenticationManager es el componente principal de Spring Security que delega la
   * autenticación a los AuthenticationProviders.
   *
   * @param config La configuración de autenticación proporcionada por Spring Security.
   * @return El gestor de autenticación configurado.
   * @throws Exception Si ocurre un error al obtener el gestor de autenticación.
   */
  @Bean
  AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
    return config.getAuthenticationManager();
  }

  /**
   * Define el Bean de AuthenticationProvider.
   *
   * <p>Configura un DaoAuthenticationProvider, que es el encargado de buscar los detalles del
   * usuario a través del UserDetailsService y de verificar la contraseña usando el PasswordEncoder.
   *
   * @param config La configuración de autenticación (aunque no se utiliza directamente en este
   *     método, se mantiene para consistencia si se requiere en el futuro).
   * @return El proveedor de autenticación configurado.
   */
  @Bean
  AuthenticationProvider authenticationProvider(AuthenticationConfiguration config) {
    // Crea un proveedor que usa nuestro UserDetailsService personalizado
    DaoAuthenticationProvider authenticationProvider =
        new DaoAuthenticationProvider(userDetailService());

    // Asigna el codificador de contraseñas
    authenticationProvider.setPasswordEncoder(passwordEncoder());

    return authenticationProvider;
  }

  /**
   * Define el Bean de UserDetailsService.
   *
   * <p>Este es un contrato de Spring Security que define cómo se carga la información del usuario
   * (incluyendo roles y contraseña codificada) a partir de un nombre de usuario.
   *
   * <p>Aquí se implementa buscando al usuario por nombre de usuario en el UserRepository.
   *
   * @return Una implementación de UserDetailsService.
   * @throws AuthenticationUserNotFoundException Si el usuario no es encontrado.
   */
  // TODO: Excepcion personalizada
  @Bean
  UserDetailsService userDetailService() {
    return username ->
        userRepo
            .findByUsername(username)
            .orElseThrow(() -> new AuthenticationUserNotFoundException("User not found"));
  }

  /**
   * Define el Bean de PasswordEncoder.
   *
   * <p>Especifica qué algoritmo se utilizará para codificar y verificar las contraseñas.
   * BCryptPasswordEncoder es el estándar recomendado por Spring Security.
   *
   * @return Una instancia de BCryptPasswordEncoder.
   */
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * Define el bean del caso de uso {@link NewRoleUseCase}, encargado de crear nuevos roles.
   *
   * @param roleStorage almacén de persistencia de roles utilizado por el caso de uso.
   * @return implementación de {@link NewRoleUseCase}.
   */
  @Bean
  NewRoleUseCase getNewRoleUseCase(RoleStorage roleStorage) {
    return new NewRoleUseCaseImpl(roleStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAllRolesUseCase}, encargado de listar los roles.
   *
   * @param roleStorage almacén de persistencia de roles utilizado por el caso de uso.
   * @return implementación de {@link SelectAllRolesUseCase}.
   */
  @Bean
  SelectAllRolesUseCase getSelectAllRolesUseCase(RoleStorage roleStorage) {
    return new SelectAllRolesUseCaseImpl(roleStorage);
  }

  /**
   * Define el bean del caso de uso {@link DeleteRoleUseCase}, encargado de eliminar roles.
   *
   * @param roleStorage almacén de persistencia de roles utilizado por el caso de uso.
   * @return implementación de {@link DeleteRoleUseCase}.
   */
  @Bean
  DeleteRoleUseCase getDeleteRoleUseCase(RoleStorage roleStorage) {
    return new DeleteRoleUseCaseImpl(roleStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectRoleByIdUseCase}, encargado de buscar un rol.
   *
   * @param roleStorage almacén de persistencia de roles utilizado por el caso de uso.
   * @return implementación de {@link SelectRoleByIdUseCase}.
   */
  @Bean
  SelectRoleByIdUseCase getSelectRoleByIdUseCase(RoleStorage roleStorage) {
    return new SelectRoleByIdUseCaseImpl(roleStorage);
  }

  /**
   * Define el bean del caso de uso {@link UpdateRoleUseCase}, encargado de actualizar roles.
   *
   * @param roleStorage almacén de persistencia de roles utilizado por el caso de uso.
   * @return implementación de {@link UpdateRoleUseCase}.
   */
  @Bean
  UpdateRoleUseCase getUpdateRoleUseCase(RoleStorage roleStorage) {
    return new UpdateRoleUseCaseImpl(roleStorage);
  }

  /**
   * Define el bean del caso de uso {@link NewUserUseCase}, encargado de crear usuarios.
   *
   * @param userStorage almacén de persistencia de usuarios utilizado por el caso de uso.
   * @return implementación de {@link NewUserUseCase}.
   */
  @Bean
  NewUserUseCase getNewUserUseCase(UserStorage userStorage) {
    return new NewUserUseCaseImpl(userStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAllUsersUseCase}, encargado de listar usuarios.
   *
   * @param userStorage almacén de persistencia de usuarios utilizado por el caso de uso.
   * @return implementación de {@link SelectAllUsersUseCase}.
   */
  @Bean
  SelectAllUsersUseCase getSelectAllUsersUseCase(UserStorage userStorage) {
    return new SelectAllUsersUseCaseImpl(userStorage);
  }

  /**
   * Define el bean del caso de uso {@link DeleteUserUseCase}, encargado de eliminar usuarios.
   *
   * @param userStorage almacén de persistencia de usuarios utilizado por el caso de uso.
   * @return implementación de {@link DeleteUserUseCase}.
   */
  @Bean
  DeleteUserUseCase getDeleteUserUseCase(UserStorage userStorage) {
    return new DeleteUserUseCaseImpl(userStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectUserByIdUseCase}, encargado de buscar un usuario.
   *
   * @param userStorage almacén de persistencia de usuarios utilizado por el caso de uso.
   * @return implementación de {@link SelectUserByIdUseCase}.
   */
  @Bean
  SelectUserByIdUseCase getSelectUserByIdUseCase(UserStorage userStorage) {
    return new SelectUserByIdUseCaseImpl(userStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectPublicUserProfileUseCase}, encargado de consultar
   * el perfil público de un usuario.
   *
   * @param publicUserProfileStorage almacén de perfiles públicos utilizado por el caso de uso.
   * @return implementación de {@link SelectPublicUserProfileUseCase}.
   */
  @Bean
  SelectPublicUserProfileUseCase getSelectPublicUserProfileUseCase(
      PublicUserProfileStorage publicUserProfileStorage) {
    return new SelectPublicUserProfileUseCaseImpl(publicUserProfileStorage);
  }

  /**
   * Define el bean del caso de uso {@link UpdateUserUseCase}, encargado de que un usuario actualice
   * su propio perfil.
   *
   * @param userStorage almacén de persistencia de usuarios utilizado por el caso de uso.
   * @return implementación de {@link UpdateUserUseCase}.
   */
  @Bean
  UpdateUserUseCase getUpdateUserUseCase(UserStorage userStorage) {
    return new UpdateUserUseCaseImpl(userStorage);
  }

  /**
   * Define el bean del caso de uso {@link AdminUpdateUserUseCase}, encargado de la actualización
   * administrativa de usuarios (rol, estado de la cuenta, etc.).
   *
   * @param userStorage almacén de persistencia de usuarios utilizado por el caso de uso.
   * @return implementación de {@link AdminUpdateUserUseCase}.
   */
  @Bean
  AdminUpdateUserUseCase getAdminUpdateUserUseCase(UserStorage userStorage) {
    return new AdminUpdateUserUseCaseImpl(userStorage);
  }

  /**
   * Define el bean del caso de uso {@link ChangePasswordUseCase}, encargado de cambiar la
   * contraseña de un usuario.
   *
   * @param userStorage almacén de persistencia de usuarios utilizado por el caso de uso.
   * @return implementación de {@link ChangePasswordUseCase}.
   */
  @Bean
  ChangePasswordUseCase getChangePasswordUseCase(UserStorage userStorage) {
    return new ChangePasswordUseCaseImpl(userStorage);
  }

  /**
   * Define el bean del caso de uso {@link NewCategoryUseCase}, encargado de crear categorías.
   *
   * @param categoryStorage almacén de persistencia de categorías utilizado por el caso de uso.
   * @return implementación de {@link NewCategoryUseCase}.
   */
  @Bean
  NewCategoryUseCase getNewCategoryUseCase(CategoryStorage categoryStorage) {
    return new NewCategoryUseCaseImpl(categoryStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAllCategoriesUseCase}, encargado de listar
   * categorías.
   *
   * @param categoryStorage almacén de persistencia de categorías utilizado por el caso de uso.
   * @return implementación de {@link SelectAllCategoriesUseCase}.
   */
  @Bean
  SelectAllCategoriesUseCase getSelectAllCategoriesUseCase(CategoryStorage categoryStorage) {
    return new SelectAllCategoriesUseCaseImpl(categoryStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectCategoryByIdUseCase}, encargado de buscar una
   * categoría por identificador.
   *
   * @param categoryStorage almacén de persistencia de categorías utilizado por el caso de uso.
   * @return implementación de {@link SelectCategoryByIdUseCase}.
   */
  @Bean
  SelectCategoryByIdUseCase getSelectCategoryByIdUseCase(CategoryStorage categoryStorage) {
    return new SelectCategoryByIdUseCaseImpl(categoryStorage);
  }

  /**
   * Define el bean del caso de uso {@link UpdateCategoryUseCase}, encargado de actualizar
   * categorías.
   *
   * @param categoryStorage almacén de persistencia de categorías utilizado por el caso de uso.
   * @return implementación de {@link UpdateCategoryUseCase}.
   */
  @Bean
  UpdateCategoryUseCase getUpdateCategoryUseCase(CategoryStorage categoryStorage) {
    return new UpdateCategoryUseCaseImpl(categoryStorage);
  }

  /**
   * Define el bean del caso de uso {@link DeleteCategoryUseCase}, encargado de eliminar categorías.
   *
   * @param categoryStorage almacén de persistencia de categorías utilizado por el caso de uso.
   * @return implementación de {@link DeleteCategoryUseCase}.
   */
  @Bean
  DeleteCategoryUseCase getDeleteCategoryUseCase(CategoryStorage categoryStorage) {
    return new DeleteCategoryUseCaseImpl(categoryStorage);
  }

  /**
   * Define el bean del caso de uso {@link NewPromotionUseCase}, encargado de crear promociones.
   *
   * @param promotionStorage almacén de persistencia de promociones utilizado por el caso de uso.
   * @return implementación de {@link NewPromotionUseCase}.
   */
  @Bean
  NewPromotionUseCase getNewPromotionUseCase(PromotionStorage promotionStorage) {
    return new NewPromotionUseCaseImpl(promotionStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAllPromotionsUseCase}, encargado de listar
   * promociones.
   *
   * @param promotionStorage almacén de persistencia de promociones utilizado por el caso de uso.
   * @return implementación de {@link SelectAllPromotionsUseCase}.
   */
  @Bean
  SelectAllPromotionsUseCase getSelectAllPromotionsUseCase(PromotionStorage promotionStorage) {
    return new SelectAllPromotionsUseCaseImpl(promotionStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectPromotionByIdUseCase}, encargado de buscar una
   * promoción por identificador.
   *
   * @param promotionStorage almacén de persistencia de promociones utilizado por el caso de uso.
   * @return implementación de {@link SelectPromotionByIdUseCase}.
   */
  @Bean
  SelectPromotionByIdUseCase getSelectPromotionByIdUseCase(PromotionStorage promotionStorage) {
    return new SelectPromotionByIdUseCaseImpl(promotionStorage);
  }

  /**
   * Define el bean del caso de uso {@link UpdatePromotionUseCase}, encargado de actualizar
   * promociones.
   *
   * @param promotionStorage almacén de persistencia de promociones utilizado por el caso de uso.
   * @return implementación de {@link UpdatePromotionUseCase}.
   */
  @Bean
  UpdatePromotionUseCase getUpdatePromotionUseCase(PromotionStorage promotionStorage) {
    return new UpdatePromotionUseCaseImpl(promotionStorage);
  }

  /**
   * Define el bean del caso de uso {@link DeletePromotionUseCase}, encargado de eliminar
   * promociones.
   *
   * @param promotionStorage almacén de persistencia de promociones utilizado por el caso de uso.
   * @return implementación de {@link DeletePromotionUseCase}.
   */
  @Bean
  DeletePromotionUseCase getDeletePromotionUseCase(PromotionStorage promotionStorage) {
    return new DeletePromotionUseCaseImpl(promotionStorage);
  }

  /**
   * Define el bean del caso de uso {@link NewAcademicItemUseCase}, encargado de crear artículos
   * académicos.
   *
   * @param academicItemStorage almacén de persistencia de artículos utilizado por el caso de uso.
   * @return implementación de {@link NewAcademicItemUseCase}.
   */
  @Bean
  NewAcademicItemUseCase getNewAcademicItemUseCase(AcademicItemStorage academicItemStorage) {
    return new NewAcademicItemUseCaseImpl(academicItemStorage);
  }

  /**
   * Define el bean del caso de uso {@link NewAcademicItemWithImagesUseCase}, que orquesta la
   * creación de un artículo junto con sus imágenes, deshaciendo la operación si falla algún paso.
   *
   * @param newAcademicItemUseCase caso de uso para crear el artículo.
   * @param newAcademicItemImageUseCase caso de uso para crear cada imagen.
   * @param deleteAcademicItemUseCase caso de uso utilizado para compensar un fallo parcial.
   * @return implementación de {@link NewAcademicItemWithImagesUseCase}.
   */
  @Bean
  NewAcademicItemWithImagesUseCase getNewAcademicItemWithImagesUseCase(
      NewAcademicItemUseCase newAcademicItemUseCase,
      NewAcademicItemImageUseCase newAcademicItemImageUseCase,
      DeleteAcademicItemUseCase deleteAcademicItemUseCase) {
    return new NewAcademicItemWithImagesUseCaseImpl(
        newAcademicItemUseCase, newAcademicItemImageUseCase, deleteAcademicItemUseCase);
  }

  /**
   * Define el bean del caso de uso {@link NewAcademicItemImageUseCase}, encargado de añadir
   * imágenes a un artículo académico.
   *
   * @param academicItemImageStorage almacén de persistencia de imágenes utilizado por el caso de
   *     uso.
   * @return implementación de {@link NewAcademicItemImageUseCase}.
   */
  @Bean
  NewAcademicItemImageUseCase getNewAcademicItemImageUseCase(
      AcademicItemImageStorage academicItemImageStorage) {
    return new NewAcademicItemImageUseCaseImpl(academicItemImageStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAllAcademicItemImagesUseCase}, encargado de listar
   * las imágenes de artículos.
   *
   * @param academicItemImageStorage almacén de persistencia de imágenes utilizado por el caso de
   *     uso.
   * @return implementación de {@link SelectAllAcademicItemImagesUseCase}.
   */
  @Bean
  SelectAllAcademicItemImagesUseCase getSelectAllAcademicItemImagesUseCase(
      AcademicItemImageStorage academicItemImageStorage) {
    return new SelectAllAcademicItemImagesUseCaseImpl(academicItemImageStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAcademicItemImageByIdUseCase}, encargado de buscar
   * una imagen por identificador.
   *
   * @param academicItemImageStorage almacén de persistencia de imágenes utilizado por el caso de
   *     uso.
   * @return implementación de {@link SelectAcademicItemImageByIdUseCase}.
   */
  @Bean
  SelectAcademicItemImageByIdUseCase getSelectAcademicItemImageByIdUseCase(
      AcademicItemImageStorage academicItemImageStorage) {
    return new SelectAcademicItemImageByIdUseCaseImpl(academicItemImageStorage);
  }

  /**
   * Define el bean del caso de uso {@link UpdateAcademicItemImageUseCase}, encargado de actualizar
   * imágenes de artículos.
   *
   * @param academicItemImageStorage almacén de persistencia de imágenes utilizado por el caso de
   *     uso.
   * @return implementación de {@link UpdateAcademicItemImageUseCase}.
   */
  @Bean
  UpdateAcademicItemImageUseCase getUpdateAcademicItemImageUseCase(
      AcademicItemImageStorage academicItemImageStorage) {
    return new UpdateAcademicItemImageUseCaseImpl(academicItemImageStorage);
  }

  /**
   * Define el bean del caso de uso {@link DeleteAcademicItemImageUseCase}, encargado de eliminar
   * imágenes de artículos.
   *
   * @param academicItemImageStorage almacén de persistencia de imágenes utilizado por el caso de
   *     uso.
   * @return implementación de {@link DeleteAcademicItemImageUseCase}.
   */
  @Bean
  DeleteAcademicItemImageUseCase getDeleteAcademicItemImageUseCase(
      AcademicItemImageStorage academicItemImageStorage) {
    return new DeleteAcademicItemImageUseCaseImpl(academicItemImageStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAllAcademicItemsUseCase}, encargado de listar todos
   * los artículos académicos.
   *
   * @param academicItemStorage almacén de persistencia de artículos utilizado por el caso de uso.
   * @return implementación de {@link SelectAllAcademicItemsUseCase}.
   */
  @Bean
  SelectAllAcademicItemsUseCase getSelectAllAcademicItemsUseCase(
      AcademicItemStorage academicItemStorage) {
    return new SelectAllAcademicItemsUseCaseImpl(academicItemStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAvailableAcademicItemsUseCase}, encargado de listar
   * los artículos disponibles para su compra o intercambio.
   *
   * @param academicItemStorage almacén de persistencia de artículos utilizado por el caso de uso.
   * @return implementación de {@link SelectAvailableAcademicItemsUseCase}.
   */
  @Bean
  SelectAvailableAcademicItemsUseCase getSelectAvailableAcademicItemsUseCase(
      AcademicItemStorage academicItemStorage) {
    return new SelectAvailableAcademicItemsUseCaseImpl(academicItemStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAcademicItemByIdUseCase}, encargado de buscar un
   * artículo académico por identificador.
   *
   * @param academicItemStorage almacén de persistencia de artículos utilizado por el caso de uso.
   * @return implementación de {@link SelectAcademicItemByIdUseCase}.
   */
  @Bean
  SelectAcademicItemByIdUseCase getSelectAcademicItemByIdUseCase(
      AcademicItemStorage academicItemStorage) {
    return new SelectAcademicItemByIdUseCaseImpl(academicItemStorage);
  }

  /**
   * Define el bean del caso de uso {@link UpdateAcademicItemUseCase}, encargado de actualizar
   * artículos académicos.
   *
   * @param academicItemStorage almacén de persistencia de artículos utilizado por el caso de uso.
   * @return implementación de {@link UpdateAcademicItemUseCase}.
   */
  @Bean
  UpdateAcademicItemUseCase getUpdateAcademicItemUseCase(AcademicItemStorage academicItemStorage) {
    return new UpdateAcademicItemUseCaseImpl(academicItemStorage);
  }

  /**
   * Define el bean del caso de uso {@link DeleteAcademicItemUseCase}, encargado de eliminar
   * artículos académicos.
   *
   * @param academicItemStorage almacén de persistencia de artículos utilizado por el caso de uso.
   * @return implementación de {@link DeleteAcademicItemUseCase}.
   */
  @Bean
  DeleteAcademicItemUseCase getDeleteAcademicItemUseCase(AcademicItemStorage academicItemStorage) {
    return new DeleteAcademicItemUseCaseImpl(academicItemStorage);
  }

  /**
   * Define el bean del caso de uso {@link DeleteAcademicItemWithImagesUseCase}, que orquesta el
   * borrado de un artículo junto con todas sus imágenes asociadas.
   *
   * @param selectAllAcademicItemImagesUseCase caso de uso para recuperar las imágenes del artículo.
   * @param deleteAcademicItemUseCase caso de uso para eliminar el artículo.
   * @param academicItemImageStorage almacén utilizado para borrar las imágenes.
   * @return implementación de {@link DeleteAcademicItemWithImagesUseCase}.
   */
  @Bean
  DeleteAcademicItemWithImagesUseCase getDeleteAcademicItemWithImagesUseCase(
      SelectAllAcademicItemImagesUseCase selectAllAcademicItemImagesUseCase,
      DeleteAcademicItemUseCase deleteAcademicItemUseCase,
      AcademicItemImageStorage academicItemImageStorage) {
    return new DeleteAcademicItemWithImagesUseCaseImpl(
        selectAllAcademicItemImagesUseCase, deleteAcademicItemUseCase, academicItemImageStorage);
  }

  /**
   * Define el bean del caso de uso {@link MarketplaceTransactionUseCase}, encargado de gestionar
   * las transacciones del marketplace.
   *
   * @param marketplaceTransactionStorage almacén de transacciones utilizado por el caso de uso.
   * @return implementación de {@link MarketplaceTransactionUseCase}.
   */
  @Bean
  MarketplaceTransactionUseCase getMarketplaceTransactionUseCase(
      MarketplaceTransactionStorage marketplaceTransactionStorage) {
    return new MarketplaceTransactionUseCaseImpl(marketplaceTransactionStorage);
  }

  /**
   * Define el bean del caso de uso {@link ReviewUseCase}, encargado de gestionar las reseñas entre
   * usuarios.
   *
   * @param reviewStorage almacén de reseñas utilizado por el caso de uso.
   * @return implementación de {@link ReviewUseCase}.
   */
  @Bean
  ReviewUseCase getReviewUseCase(ReviewStorage reviewStorage) {
    return new ReviewUseCaseImpl(reviewStorage);
  }

  /**
   * Define el bean del caso de uso {@link NewFavoritePromotionUseCase}, encargado de marcar una
   * promoción como favorita.
   *
   * @param favoritePromotionStorage almacén de promociones favoritas utilizado por el caso de uso.
   * @return implementación de {@link NewFavoritePromotionUseCase}.
   */
  @Bean
  NewFavoritePromotionUseCase getNewFavoritePromotionUseCase(
      FavoritePromotionStorage favoritePromotionStorage) {
    return new NewFavoritePromotionUseCaseImpl(favoritePromotionStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAllFavoritePromotionsUseCase}, encargado de listar
   * las promociones favoritas.
   *
   * @param favoritePromotionStorage almacén de promociones favoritas utilizado por el caso de uso.
   * @return implementación de {@link SelectAllFavoritePromotionsUseCase}.
   */
  @Bean
  SelectAllFavoritePromotionsUseCase getSelectAllFavoritePromotionsUseCase(
      FavoritePromotionStorage favoritePromotionStorage) {
    return new SelectAllFavoritePromotionsUseCaseImpl(favoritePromotionStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectFavoritePromotionByIdUseCase}, encargado de buscar
   * una promoción favorita por identificador.
   *
   * @param favoritePromotionStorage almacén de promociones favoritas utilizado por el caso de uso.
   * @return implementación de {@link SelectFavoritePromotionByIdUseCase}.
   */
  @Bean
  SelectFavoritePromotionByIdUseCase getSelectFavoritePromotionByIdUseCase(
      FavoritePromotionStorage favoritePromotionStorage) {
    return new SelectFavoritePromotionByIdUseCaseImpl(favoritePromotionStorage);
  }

  /**
   * Registra el caso de uso de edición de promociones favoritas.
   *
   * @param favoritePromotionStorage puerto de persistencia del caso de uso
   * @return implementación de {@link UpdateFavoritePromotionUseCase}
   */
  @Bean
  UpdateFavoritePromotionUseCase getUpdateFavoritePromotionUseCase(
      FavoritePromotionStorage favoritePromotionStorage) {
    return new UpdateFavoritePromotionUseCaseImpl(favoritePromotionStorage);
  }

  /**
   * Define el bean del caso de uso {@link DeleteFavoritePromotionUseCase}, encargado de quitar una
   * promoción de favoritos.
   *
   * @param favoritePromotionStorage almacén de promociones favoritas utilizado por el caso de uso.
   * @return implementación de {@link DeleteFavoritePromotionUseCase}.
   */
  @Bean
  DeleteFavoritePromotionUseCase getDeleteFavoritePromotionUseCase(
      FavoritePromotionStorage favoritePromotionStorage) {
    return new DeleteFavoritePromotionUseCaseImpl(favoritePromotionStorage);
  }

  /**
   * Define el bean del caso de uso {@link NewConversationUseCase}, encargado de iniciar
   * conversaciones entre usuarios.
   *
   * @param conversationStorage almacén de conversaciones utilizado por el caso de uso.
   * @return implementación de {@link NewConversationUseCase}.
   */
  @Bean
  NewConversationUseCase getNewConversationUseCase(ConversationStorage conversationStorage) {
    return new NewConversationUseCaseImpl(conversationStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAllConversationsUseCase}, encargado de listar las
   * conversaciones.
   *
   * @param conversationStorage almacén de conversaciones utilizado por el caso de uso.
   * @return implementación de {@link SelectAllConversationsUseCase}.
   */
  @Bean
  SelectAllConversationsUseCase getSelectAllConversationsUseCase(
      ConversationStorage conversationStorage) {
    return new SelectAllConversationsUseCaseImpl(conversationStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectConversationByIdUseCase}, encargado de buscar una
   * conversación por identificador.
   *
   * @param conversationStorage almacén de conversaciones utilizado por el caso de uso.
   * @return implementación de {@link SelectConversationByIdUseCase}.
   */
  @Bean
  SelectConversationByIdUseCase getSelectConversationByIdUseCase(
      ConversationStorage conversationStorage) {
    return new SelectConversationByIdUseCaseImpl(conversationStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectMyConversationsUseCase}, encargado de listar las
   * conversaciones del usuario autenticado.
   *
   * @param conversationStorage almacén de conversaciones utilizado por el caso de uso.
   * @return implementación de {@link SelectMyConversationsUseCase}.
   */
  @Bean
  SelectMyConversationsUseCase getSelectMyConversationsUseCase(
      ConversationStorage conversationStorage) {
    return new SelectMyConversationsUseCaseImpl(conversationStorage);
  }

  /**
   * Registra el caso de uso de edición de conversaciones.
   *
   * @param conversationStorage puerto de persistencia del caso de uso
   * @return implementación de {@link UpdateConversationUseCase}
   */
  @Bean
  UpdateConversationUseCase getUpdateConversationUseCase(ConversationStorage conversationStorage) {
    return new UpdateConversationUseCaseImpl(conversationStorage);
  }

  /**
   * Define el bean del caso de uso {@link DeleteConversationUseCase}, encargado de eliminar
   * conversaciones.
   *
   * @param conversationStorage almacén de conversaciones utilizado por el caso de uso.
   * @return implementación de {@link DeleteConversationUseCase}.
   */
  @Bean
  DeleteConversationUseCase getDeleteConversationUseCase(ConversationStorage conversationStorage) {
    return new DeleteConversationUseCaseImpl(conversationStorage);
  }

  /**
   * Define el bean del caso de uso {@link NewMessageUseCase}, encargado de enviar mensajes dentro
   * de una conversación.
   *
   * @param messageStorage almacén de mensajes utilizado por el caso de uso.
   * @return implementación de {@link NewMessageUseCase}.
   */
  @Bean
  NewMessageUseCase getNewMessageUseCase(MessageStorage messageStorage) {
    return new NewMessageUseCaseImpl(messageStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAllMessagesUseCase}, encargado de listar mensajes.
   *
   * @param messageStorage almacén de mensajes utilizado por el caso de uso.
   * @return implementación de {@link SelectAllMessagesUseCase}.
   */
  @Bean
  SelectAllMessagesUseCase getSelectAllMessagesUseCase(MessageStorage messageStorage) {
    return new SelectAllMessagesUseCaseImpl(messageStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectConversationMessagesUseCase}, encargado de listar
   * los mensajes de una conversación.
   *
   * @param messageStorage almacén de mensajes utilizado por el caso de uso.
   * @return implementación de {@link SelectConversationMessagesUseCase}.
   */
  @Bean
  SelectConversationMessagesUseCase getSelectConversationMessagesUseCase(
      MessageStorage messageStorage) {
    return new SelectConversationMessagesUseCaseImpl(messageStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectMessageByIdUseCase}, encargado de buscar un mensaje
   * por identificador.
   *
   * @param messageStorage almacén de mensajes utilizado por el caso de uso.
   * @return implementación de {@link SelectMessageByIdUseCase}.
   */
  @Bean
  SelectMessageByIdUseCase getSelectMessageByIdUseCase(MessageStorage messageStorage) {
    return new SelectMessageByIdUseCaseImpl(messageStorage);
  }

  /**
   * Define el bean del caso de uso {@link UpdateMessageUseCase}, encargado de actualizar el
   * contenido de un mensaje.
   *
   * @param messageStorage almacén de mensajes utilizado por el caso de uso.
   * @return implementación de {@link UpdateMessageUseCase}.
   */
  @Bean
  UpdateMessageUseCase getUpdateMessageUseCase(MessageStorage messageStorage) {
    return new UpdateMessageUseCaseImpl(messageStorage);
  }

  /**
   * Define el bean del caso de uso {@link DeleteMessageUseCase}, encargado de eliminar mensajes.
   *
   * @param messageStorage almacén de mensajes utilizado por el caso de uso.
   * @return implementación de {@link DeleteMessageUseCase}.
   */
  @Bean
  DeleteMessageUseCase getDeleteMessageUseCase(MessageStorage messageStorage) {
    return new DeleteMessageUseCaseImpl(messageStorage);
  }

  /**
   * Define el bean del caso de uso {@link NewFavoriteItemUseCase}, encargado de marcar un artículo
   * como favorito.
   *
   * @param favoriteItemStorage almacén de artículos favoritos utilizado por el caso de uso.
   * @return implementación de {@link NewFavoriteItemUseCase}.
   */
  @Bean
  NewFavoriteItemUseCase getNewFavoriteItemUseCase(FavoriteItemStorage favoriteItemStorage) {
    return new NewFavoriteItemUseCaseImpl(favoriteItemStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectAllFavoriteItemsUseCase}, encargado de listar los
   * artículos favoritos.
   *
   * @param favoriteItemStorage almacén de artículos favoritos utilizado por el caso de uso.
   * @return implementación de {@link SelectAllFavoriteItemsUseCase}.
   */
  @Bean
  SelectAllFavoriteItemsUseCase getSelectAllFavoriteItemsUseCase(
      FavoriteItemStorage favoriteItemStorage) {
    return new SelectAllFavoriteItemsUseCaseImpl(favoriteItemStorage);
  }

  /**
   * Define el bean del caso de uso {@link SelectFavoriteItemByIdUseCase}, encargado de buscar un
   * artículo favorito por identificador.
   *
   * @param favoriteItemStorage almacén de artículos favoritos utilizado por el caso de uso.
   * @return implementación de {@link SelectFavoriteItemByIdUseCase}.
   */
  @Bean
  SelectFavoriteItemByIdUseCase getSelectFavoriteItemByIdUseCase(
      FavoriteItemStorage favoriteItemStorage) {
    return new SelectFavoriteItemByIdUseCaseImpl(favoriteItemStorage);
  }

  /**
   * Registra el caso de uso de edición de artículos favoritos.
   *
   * @param favoriteItemStorage puerto de persistencia del caso de uso
   * @return implementación de {@link UpdateFavoriteItemUseCase}
   */
  @Bean
  UpdateFavoriteItemUseCase getUpdateFavoriteItemUseCase(FavoriteItemStorage favoriteItemStorage) {
    return new UpdateFavoriteItemUseCaseImpl(favoriteItemStorage);
  }

  /**
   * Define el bean del caso de uso {@link DeleteFavoriteItemUseCase}, encargado de quitar un
   * artículo de favoritos.
   *
   * @param favoriteItemStorage almacén de artículos favoritos utilizado por el caso de uso.
   * @return implementación de {@link DeleteFavoriteItemUseCase}.
   */
  @Bean
  DeleteFavoriteItemUseCase getDeleteFavoriteItemUseCase(FavoriteItemStorage favoriteItemStorage) {
    return new DeleteFavoriteItemUseCaseImpl(favoriteItemStorage);
  }
}
