package com.minimarket.controller;

import com.minimarket.assemblers.CarritoAssembler;
import com.minimarket.dto.CarritoRequestDTO;
import com.minimarket.dto.CarritoResponseDTO;
import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.exception.ErrorResponse;
import com.minimarket.mapper.CarritoMapper;
import com.minimarket.service.CarritoService;
import com.minimarket.service.ProductoService;
import com.minimarket.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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

import java.util.List;

@RestController
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Endpoints para la administración del carrito del minimarket.")
@SecurityRequirement(name = "bearerAuth")
public class CarritoController {

        @Autowired
        private CarritoService carritoService;

        @Autowired
        private UsuarioService usuarioService;

        @Autowired
        private ProductoService productoService;

        @Autowired
        private CarritoMapper carritoMapper;

        @Autowired
        private CarritoAssembler carritoAssembler;

        @Operation(summary = "Listar registros del carrito", description = """
                        Obtiene el listado de los registros del carrito de compras.
                        Requiere autenticación.
                        Requiere que el usuario posea alguno de los roles:
                        EMPLEADO, GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = CarritoResponseDTO.class)))),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "El usuario no posee permisos para acceder", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @GetMapping
        @PreAuthorize("hasAnyRole('EMPLEADO', 'GERENTE', 'ADMIN')")
        public CollectionModel<EntityModel<CarritoResponseDTO>> listarCarrito() {

                List<EntityModel<CarritoResponseDTO>> carrito = carritoService.findAll()
                                .stream()
                                .map(carritoMapper::toResponseDTO)
                                .map(carritoAssembler::toModel)
                                .toList();

                CollectionModel<EntityModel<CarritoResponseDTO>> coleccion = CollectionModel.of(carrito);

                coleccion.add(
                                linkTo(
                                                methodOn(CarritoController.class)
                                                                .listarCarrito())
                                                .withSelfRel());

                return coleccion;

        }

        @Operation(summary = "Buscar registro del carrito por ID", description = """
                        Obtiene la información de un registro específico del carrito
                        según su identificador.
                        Requiere autenticación.
                        Requiere que el usuario posea alguno de los roles:
                        CLIENTE, EMPLEADO, GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Registro encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Registro no encontrado"),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @GetMapping("/{id}")
        @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE', 'ADMIN')")
        public ResponseEntity<EntityModel<CarritoResponseDTO>> obtenerCarritoPorId(
                        @Parameter(description = "ID del registro del carrito", example = "1", required = true) @PathVariable Long id) {

                Carrito carrito = carritoService.findById(id);

                if (carrito == null) {
                        return ResponseEntity.notFound().build();
                }

                CarritoResponseDTO dto = carritoMapper.toResponseDTO(carrito);

                return ResponseEntity.ok(
                                carritoAssembler.toModel(dto));
        }

        @Operation(summary = "Agregar producto al carrito", description = """
                        Agrega un producto al carrito de compras de un usuario.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        CLIENTE, EMPLEADO, GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Producto agregado correctamente al carrito", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Usuario o producto inexistente, o datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @PostMapping
        @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE', 'ADMIN')")
        public ResponseEntity<EntityModel<CarritoResponseDTO>> agregarProductoAlCarrito(

                        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Información necesaria para agregar un producto al carrito", required = true) @Valid @RequestBody CarritoRequestDTO dto

        ) {

                Usuario usuario = usuarioService.findById(dto.getUsuarioId())
                                .orElse(null);

                Producto producto = productoService.findById(dto.getProductoId());

                if (usuario == null || producto == null) {
                        return ResponseEntity.badRequest().build();
                }

                Carrito carrito = carritoMapper.toEntity(
                                dto,
                                usuario,
                                producto);

                Carrito guardado = carritoService.save(carrito);

                CarritoResponseDTO respuesta = carritoMapper.toResponseDTO(guardado);

                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(
                                                carritoAssembler.toModel(respuesta));
        }

        @Operation(summary = "Actualizar registro del carrito", description = """
                        Actualiza la información de un registro existente
                        del carrito de compras.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        CLIENTE, EMPLEADO, GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Registro actualizado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Usuario o producto inexistente, o datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "404", description = "Registro no encontrado"),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @PutMapping("/{id}")
        @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE', 'ADMIN')")
        public ResponseEntity<EntityModel<CarritoResponseDTO>> actualizarCarrito(
                        @Parameter(description = "Identificador del registro del carrito que será actualizado", example = "1", required = true) @PathVariable Long id,
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Información necesaria para agregar un producto al carrito", required = true) @Valid @RequestBody CarritoRequestDTO dto

        ) {

                Carrito existente = carritoService.findById(id);

                if (existente == null) {
                        return ResponseEntity.notFound().build();
                }

                Usuario usuario = usuarioService.findById(dto.getUsuarioId())
                                .orElse(null);

                Producto producto = productoService.findById(dto.getProductoId());

                if (usuario == null || producto == null) {
                        return ResponseEntity.badRequest().build();
                }

                Carrito carrito = carritoMapper.toEntity(
                                dto,
                                usuario,
                                producto);

                carrito.setId(id);

                Carrito actualizado = carritoService.save(carrito);

                CarritoResponseDTO respuesta = carritoMapper.toResponseDTO(actualizado);

                return ResponseEntity.ok(
                                carritoAssembler.toModel(respuesta));
        }

        @Operation(summary = "Eliminar producto del carrito", description = """
                        Elimina un registro del carrito de compras.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        CLIENTE, EMPLEADO, GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Registro eliminado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Registro no encontrado"),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @DeleteMapping("/{id}")
        @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE', 'ADMIN')")
        public ResponseEntity<Void> eliminarProductoDelCarrito(
                        @Parameter(description = "ID del registro del carrito", example = "1", required = true) @PathVariable Long id) {

                Carrito carrito = carritoService.findById(id);

                if (carrito == null) {
                        return ResponseEntity.notFound().build();
                }

                carritoService.deleteById(id);

                return ResponseEntity.noContent().build();
        }
}