package com.minimarket.assemblers;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.minimarket.controller.InventarioController;
import com.minimarket.controller.ProductoController;
import com.minimarket.dto.InventarioResponseDTO;

@Component
public class InventarioAssembler implements
        RepresentationModelAssembler<
                InventarioResponseDTO,
                EntityModel<InventarioResponseDTO>> {

    @Override
    public EntityModel<InventarioResponseDTO> toModel(
            InventarioResponseDTO dto) {

        return EntityModel.of(
                dto,

                linkTo(methodOn(InventarioController.class)
                        .obtenerMovimientoPorId(dto.getId()))
                        .withSelfRel(),

                linkTo(methodOn(InventarioController.class)
                        .listarMovimientosDeInventario())
                        .withRel("inventario"),

                linkTo(methodOn(ProductoController.class)
                        .obtenerProductoPorId(dto.getProductoId()))
                        .withRel("producto")
        );
    }
}
