package com.minimarket.controller;

import com.minimarket.assemblers.UsuarioAssembler;
import com.minimarket.dto.UsuarioRequestDTO;
import com.minimarket.dto.UsuarioResponseDTO;
import com.minimarket.entity.Usuario;
import com.minimarket.exception.ErrorResponse;
import com.minimarket.mapper.UsuarioMapper;
import com.minimarket.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Endpoints para la administración de usuarios del minimarket.")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

        @Autowired
        private UsuarioService usuarioService;

        @Autowired
        private UsuarioMapper usuarioMapper;

        @Autowired
        private UsuarioAssembler usuarioAssembler;

        @Operation(summary = "Listar usuarios", description = """
                        Obtiene el listado completo de usuarios registrados.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = UsuarioResponseDTO.class)))),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @GetMapping
        @PreAuthorize("hasAuthority('ROLE_GERENTE') or hasAuthority('ROLE_ADMIN')")
        public CollectionModel<EntityModel<UsuarioResponseDTO>> listarUsuarios() {

                List<EntityModel<UsuarioResponseDTO>> usuarios = usuarioService.findAll()
                                .stream()
                                .map(usuarioMapper::toResponseDTO)
                                .map(usuarioAssembler::toModel)
                                .toList();

                CollectionModel<EntityModel<UsuarioResponseDTO>> coleccion = CollectionModel.of(usuarios);

                coleccion.add(
                                linkTo(
                                                methodOn(UsuarioController.class)
                                                                .listarUsuarios())
                                                .withSelfRel());

                return coleccion;
        }

        @Operation(summary = "Buscar usuario por ID", description = """
                        Obtiene la información de un usuario según su identificador.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Usuario encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @GetMapping("/{id}")
        @PreAuthorize("hasAuthority('ROLE_GERENTE') or hasAuthority('ROLE_ADMIN')")
        public ResponseEntity<EntityModel<UsuarioResponseDTO>> obtenerUsuarioPorId(

                        @Parameter(description = "Identificador del usuario", example = "1", required = true) @PathVariable Long id) {

                return usuarioService.findById(id)
                                .map(usuarioMapper::toResponseDTO)
                                .map(usuarioAssembler::toModel)
                                .map(ResponseEntity::ok)
                                .orElseGet(() -> ResponseEntity.notFound().build());
        }

        @Operation(summary = "Registrar usuario", description = """
                        Registra un nuevo usuario en el sistema.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Usuario registrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @PostMapping
        @PreAuthorize("hasAuthority('ROLE_GERENTE') or hasAuthority('ROLE_ADMIN')")
        public ResponseEntity<EntityModel<UsuarioResponseDTO>> guardarUsuario(

                        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos necesarios para registrar un nuevo usuario", required = true) @Valid @RequestBody UsuarioRequestDTO dto) {

                Usuario usuario = usuarioMapper.toEntity(dto);
                Usuario guardado = usuarioService.save(usuario);

                UsuarioResponseDTO respuesta = usuarioMapper.toResponseDTO(guardado);

                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(
                                                usuarioAssembler.toModel(respuesta));
        }

        @Operation(summary = "Actualizar usuario", description = """
                        Actualiza la información de un usuario existente.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @PutMapping("/{id}")
        @PreAuthorize("hasAuthority('ROLE_GERENTE') or hasAuthority('ROLE_ADMIN')")
        public ResponseEntity<EntityModel<UsuarioResponseDTO>> actualizarUsuario(

                        @Parameter(description = "Identificador del usuario que será actualizado", example = "1", required = true) @PathVariable Long id,

                        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos actualizados del usuario", required = true) @Valid @RequestBody UsuarioRequestDTO dto) {

                Optional<Usuario> usuarioExistente = usuarioService.findById(id);

                if (usuarioExistente.isPresent()) {
                        Usuario usuario = usuarioMapper.toEntity(dto);
                        usuario.setId(id);
                        Usuario actualizado = usuarioService.save(usuario);

                        UsuarioResponseDTO respuesta = usuarioMapper.toResponseDTO(actualizado);

                        return ResponseEntity.ok(
                                        usuarioAssembler.toModel(respuesta));
                }

                return ResponseEntity.notFound().build();
        }

        @Operation(summary = "Eliminar usuario", description = """
                        Elimina un usuario registrado en el sistema.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @DeleteMapping("/{id}")
        @PreAuthorize("hasAuthority('ROLE_GERENTE') or hasAuthority('ROLE_ADMIN')")
        public ResponseEntity<Void> eliminarUsuario(

                        @Parameter(description = "Identificador del usuario que será eliminado", example = "1", required = true) @PathVariable Long id) {

                Optional<Usuario> usuario = usuarioService.findById(id);

                if (usuario.isPresent()) {
                        usuarioService.deleteById(id);
                        return ResponseEntity.noContent().build();
                }

                return ResponseEntity.notFound().build();
        }
}
