package com.minimarket.controller;

import com.minimarket.assemblers.InventarioAssembler;
import com.minimarket.dto.InventarioRequestDTO;
import com.minimarket.dto.InventarioResponseDTO;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.exception.ErrorResponse;
import com.minimarket.mapper.InventarioMapper;
import com.minimarket.service.InventarioService;
import com.minimarket.service.ProductoService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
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

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "Endpoints para la administración de los movimientos de inventario del minimarket.")
@SecurityRequirement(name = "bearerAuth")
public class InventarioController {

        @Autowired
        private InventarioService inventarioService;

        @Autowired
        private ProductoService productoService;

        @Autowired
        private InventarioMapper inventarioMapper;

        @Autowired
        private InventarioAssembler inventarioAssembler;

        @Operation(summary = "Listar movimientos de inventario", description = """
                        Obtiene el listado completo de los movimientos de inventario registrados.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        GERENTE, EMPLEADO o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = InventarioResponseDTO.class)))),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "El usuario no posee permisos para acceder", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @GetMapping
        @PreAuthorize("hasAnyRole('GERENTE', 'EMPLEADO', 'ADMIN')")
        public CollectionModel<EntityModel<InventarioResponseDTO>> listarMovimientosDeInventario() {

                List<EntityModel<InventarioResponseDTO>> movimientos = inventarioService.findAll()
                                .stream()
                                .map(inventarioMapper::toResponseDTO)
                                .map(inventarioAssembler::toModel)
                                .toList();

                CollectionModel<EntityModel<InventarioResponseDTO>> coleccion = CollectionModel.of(movimientos);

                coleccion.add(
                                linkTo(
                                                methodOn(InventarioController.class)
                                                                .listarMovimientosDeInventario())
                                                .withSelfRel());

                return coleccion;
        }

        @Operation(summary = "Buscar movimiento por ID", description = """
                        Obtiene la información de un movimiento de inventario según su identificador.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        GERENTE, EMPLEADO o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Movimiento encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = InventarioResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Movimiento no encontrado"),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @GetMapping("/{id}")
        @PreAuthorize("hasAnyRole('GERENTE', 'EMPLEADO', 'ADMIN')")
        public ResponseEntity<EntityModel<InventarioResponseDTO>> obtenerMovimientoPorId(

                        @Parameter(description = "Identificador del movimiento de inventario", example = "1", required = true) @PathVariable Long id) {

                Inventario inventario = inventarioService.findById(id);

                if (inventario == null) {
                        return ResponseEntity.notFound().build();
                }

                InventarioResponseDTO dto = inventarioMapper.toResponseDTO(inventario);

                return ResponseEntity.ok(
                                inventarioAssembler.toModel(dto));
        }

        @Operation(summary = "Registrar movimiento de inventario", description = """
                        Registra un nuevo movimiento de inventario.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        GERENTE, EMPLEADO o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Movimiento registrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = InventarioResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Producto inexistente o datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @PostMapping
        @PreAuthorize("hasAnyRole('GERENTE', 'EMPLEADO', 'ADMIN')")
        public ResponseEntity<EntityModel<InventarioResponseDTO>> registrarMovimiento(

                        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos necesarios para registrar un movimiento de inventario", required = true) @Valid @RequestBody InventarioRequestDTO dto

        ) {

                Producto producto = productoService.findById(
                                dto.getProductoId());

                if (producto == null) {
                        return ResponseEntity.badRequest().build();
                }

                Inventario inventario = inventarioMapper.toEntity(
                                dto,
                                producto);

                Inventario guardado = inventarioService.save(
                                inventario);

                InventarioResponseDTO respuesta = inventarioMapper.toResponseDTO(guardado);

                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(
                                                inventarioAssembler.toModel(respuesta));
        }

        @Operation(summary = "Actualizar movimiento de inventario", description = """
                        Actualiza la información de un movimiento de inventario existente.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        GERENTE, EMPLEADO o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Movimiento actualizado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = InventarioResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Producto inexistente o datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "404", description = "Movimiento no encontrado"),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @PutMapping("/{id}")
        @PreAuthorize("hasAnyRole('GERENTE', 'EMPLEADO', 'ADMIN')")
        public ResponseEntity<EntityModel<InventarioResponseDTO>> actualizarMovimiento(

                        @Parameter(description = "Identificador del movimiento de inventario que será actualizado", example = "1", required = true) @PathVariable Long id,

                        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos actualizados del movimiento de inventario", required = true) @Valid @RequestBody InventarioRequestDTO dto

        ) {

                Inventario existente = inventarioService.findById(id);

                if (existente == null) {
                        return ResponseEntity.notFound().build();
                }

                Producto producto = productoService.findById(
                                dto.getProductoId());

                if (producto == null) {
                        return ResponseEntity.badRequest().build();
                }

                Inventario inventario = inventarioMapper.toEntity(
                                dto,
                                producto);

                inventario.setId(id);

                Inventario actualizado = inventarioService.save(
                                inventario);

                InventarioResponseDTO respuesta = inventarioMapper.toResponseDTO(actualizado);

                return ResponseEntity.ok(
                                inventarioAssembler.toModel(respuesta));
        }

        @Operation(summary = "Eliminar movimiento de inventario", description = """
                        Elimina un movimiento de inventario registrado.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Movimiento eliminado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Movimiento no encontrado"),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @DeleteMapping("/{id}")
        @PreAuthorize("hasAnyRole('GERENTE', 'ADMIN')")
        public ResponseEntity<Void> eliminarMovimiento(

                        @Parameter(description = "Identificador del movimiento de inventario que será eliminado", example = "1", required = true) @PathVariable Long id) {

                Inventario inventario = inventarioService.findById(id);

                if (inventario == null) {
                        return ResponseEntity.notFound().build();
                }

                inventarioService.deleteById(id);

                return ResponseEntity.noContent().build();
        }
}