package com.minimarket.controller;

import com.minimarket.assemblers.ProductoAssembler;
import com.minimarket.dto.ProductoRequestDTO;
import com.minimarket.dto.ProductoResponseDTO;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.exception.ErrorResponse;
import com.minimarket.mapper.ProductoMapper;
import com.minimarket.service.CategoriaService;
import com.minimarket.service.ProductoService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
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

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Endpoints para la administración de productos del minimarket.")
@SecurityRequirement(name = "bearerAuth")
public class ProductoController {

        @Autowired
        private ProductoService productoService;

        @Autowired
        private CategoriaService categoriaService;

        @Autowired
        private ProductoMapper productoMapper;

        @Autowired
        private ProductoAssembler productoAssembler;

        @Operation(summary = "Listar productos", description = """
                        Obtiene el listado completo de productos registrados.
                        Requiere que el usuario esté autenticado.
                        Requiere que el usuario posea alguno de los roles:
                        CLIENTE, EMPLEADO, GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ProductoResponseDTO.class)))),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "El usuario no posee permisos para acceder", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @GetMapping
        @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE', 'ADMIN')")
        public CollectionModel<EntityModel<ProductoResponseDTO>> listarProductos() {
                List<EntityModel<ProductoResponseDTO>> productos = productoService.findAll()
                                .stream()
                                .map(productoMapper::toResponseDTO)
                                .map(productoAssembler::toModel)
                                .toList();

                CollectionModel<EntityModel<ProductoResponseDTO>> coleccion = CollectionModel.of(productos);

                coleccion.add(
                                linkTo(
                                                methodOn(ProductoController.class)
                                                                .listarProductos())
                                                .withSelfRel());
                return coleccion;
        }

        @Operation(summary = "Buscar producto por ID", description = """
                          Obtiene la información de un producto específico según su identificador.
                          Requiere que el usuario esté autenticado.
                          Requiere que el usuario posea alguno de los roles:
                          CLIENTE, EMPLEADO, GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Producto encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductoResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @GetMapping("/{id}")
        @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'GERENTE', 'ADMIN')")
        public ResponseEntity<EntityModel<ProductoResponseDTO>> obtenerProductoPorId(
                        @PathVariable Long id) {

                Producto producto = productoService.findById(id);

                if (producto == null) {
                        return ResponseEntity.notFound().build();
                }

                ProductoResponseDTO dto = productoMapper.toResponseDTO(producto);

                return ResponseEntity.ok(productoAssembler.toModel(dto));
        }

        @Operation(summary = "Crear producto", description = """
                          Registra un nuevo producto en el sistema.
                          Requiere que el usuario esté autenticado.
                          Requiere que el usuario posea alguno de los roles:
                          GERENTE, EMPLEADO o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Producto creado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductoResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Categoría inexistente o datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "No posee permisos para crear productos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @PostMapping
        @PreAuthorize("hasAnyRole('GERENTE', 'EMPLEADO', 'ADMIN')")
        ResponseEntity<EntityModel<ProductoResponseDTO>> guardarProducto(

                        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Información del producto", required = true) @Valid @RequestBody ProductoRequestDTO dto

        ) {

                Categoria categoria = categoriaService.findById(
                                dto.getCategoriaId());

                if (categoria == null) {
                        return ResponseEntity.badRequest().build();
                }

                Producto producto = productoMapper.toEntity(
                                dto,
                                categoria);

                Producto guardado = productoService.save(
                                producto);

                ProductoResponseDTO respuesta = productoMapper.toResponseDTO(guardado);

                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(
                                                productoAssembler.toModel(respuesta));
        }

        @Operation(summary = "Actualizar producto", description = """
                          Actualiza la información de un producto existente.
                          Requiere que el usuario esté autenticado.
                          Requiere que el usuario posea alguno de los roles:
                          GERENTE, EMPLEADOR o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente"),
                        @ApiResponse(responseCode = "400", description = "Datos inválidos o categoría inexistente", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "No posee permisos para actualizar productos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @PutMapping("/{id}")
        @PreAuthorize("hasAnyRole('GERENTE', 'EMPLEADO', 'ADMIN')")
        ResponseEntity<EntityModel<ProductoResponseDTO>> actualizarProducto(
                        @Parameter(description = "ID del producto que será actualizado", example = "10", required = true) @PathVariable Long id,
                        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Información del producto", required = true) @Valid @RequestBody ProductoRequestDTO dto

        ) {

                Producto existente = productoService.findById(id);

                if (existente == null) {
                        return ResponseEntity.notFound().build();
                }

                Categoria categoria = categoriaService.findById(
                                dto.getCategoriaId());

                if (categoria == null) {
                        return ResponseEntity.badRequest().build();
                }

                Producto producto = productoMapper.toEntity(
                                dto,
                                categoria);

                producto.setId(id);

                Producto actualizado = productoService.save(
                                producto);

                ProductoResponseDTO respuesta = productoMapper.toResponseDTO(actualizado);

                return ResponseEntity.ok(
                                productoAssembler.toModel(respuesta));
        }

        @Operation(summary = "Eliminar producto", description = """
                          Elimina un producto registrado en el sistema.
                          Requiere que el usuario esté autenticado.
                          Requiere que el usuario posea alguno de los roles:
                          GERENTE o ADMIN.
                        """)
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Producto eliminado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
                        @ApiResponse(responseCode = "401", description = "Usuario no autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "403", description = "No posee permisos para eliminar productos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
        })
        @DeleteMapping("/{id}")
        @PreAuthorize("hasAnyRole('GERENTE', 'ADMIN')")
        public ResponseEntity<Void> eliminarProducto(
                        @Parameter(description = "ID del producto que será eliminado", example = "15", required = true) @PathVariable Long id) {

                Producto producto = productoService.findById(id);

                if (producto == null) {
                        return ResponseEntity.notFound().build();
                }

                productoService.deleteById(id);

                return ResponseEntity.noContent().build();
        }
}