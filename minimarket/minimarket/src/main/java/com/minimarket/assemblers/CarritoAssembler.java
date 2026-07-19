package com.minimarket.assemblers;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.minimarket.controller.CarritoController;
import com.minimarket.controller.ProductoController;
import com.minimarket.dto.CarritoResponseDTO;

@Component
public class CarritoAssembler implements
                RepresentationModelAssembler<CarritoResponseDTO, EntityModel<CarritoResponseDTO>> {

        @Override
        public EntityModel<CarritoResponseDTO> toModel(
                        CarritoResponseDTO dto) {

                return EntityModel.of(
                                dto,

                                linkTo(methodOn(CarritoController.class)
                                                .obtenerCarritoPorId(dto.getId()))
                                                .withSelfRel(),

                                linkTo(methodOn(CarritoController.class)
                                                .listarCarrito())
                                                .withRel("carrito"),

                                linkTo(methodOn(ProductoController.class)
                                                .obtenerProductoPorId(dto.getProductoId()))
                                                .withRel("producto"));
        }
}
