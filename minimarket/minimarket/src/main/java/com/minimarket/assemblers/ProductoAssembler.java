package com.minimarket.assemblers;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.minimarket.controller.ProductoController;
import com.minimarket.dto.ProductoResponseDTO;

@Component
public class ProductoAssembler implements
        RepresentationModelAssembler<ProductoResponseDTO, EntityModel<ProductoResponseDTO>> {

    @Override
    public EntityModel<ProductoResponseDTO> toModel(
            ProductoResponseDTO dto) {

        return EntityModel.of(
                dto,

                linkTo(methodOn(ProductoController.class)
                        .obtenerProductoPorId(dto.getId()))
                        .withSelfRel(),

                linkTo(methodOn(ProductoController.class)
                        .listarProductos())
                        .withRel("productos"));
    }
}
