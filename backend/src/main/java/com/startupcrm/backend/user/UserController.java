package com.startupcrm.backend.user;

import com.startupcrm.backend.auth.UserPrincipal;
import com.startupcrm.backend.common.PageResponse;
import com.startupcrm.backend.user.dto.CreateUserRequest;
import com.startupcrm.backend.user.dto.UpdateUserRequest;
import com.startupcrm.backend.user.dto.UserDirectoryResponse;
import com.startupcrm.backend.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lista usuarios de la empresa")
    public PageResponse<UserResponse> list(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search) {
        return userService.list(principal.companyId(), search, page, size);
    }

    @GetMapping("/directory")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Directorio de usuarios de la empresa (para asignar responsable en tareas)")
    public List<UserDirectoryResponse> directory(
            @AuthenticationPrincipal UserPrincipal principal) {
        return userService.directory(principal.companyId());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un usuario en la empresa")
    public UserResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateUserRequest request) {
        return userService.create(principal.companyId(), request);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza nombre, rol o estado de un usuario")
    public UserResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        return userService.update(principal.companyId(), id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Desactiva un usuario (no lo borra)")
    public void deactivate(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        userService.deactivate(principal.companyId(), id);
    }
}
