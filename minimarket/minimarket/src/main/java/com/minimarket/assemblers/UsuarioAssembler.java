package com.minimarket.assemblers;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.minimarket.controller.UsuarioController;
import com.minimarket.dto.UsuarioResponseDTO;

@Component
public class UsuarioAssembler implements
        RepresentationModelAssembler<
                UsuarioResponseDTO,
                EntityModel<UsuarioResponseDTO>> {

    @Override
    public EntityModel<UsuarioResponseDTO> toModel(
            UsuarioResponseDTO dto) {

        return EntityModel.of(
                dto,

                linkTo(methodOn(UsuarioController.class)
                        .obtenerUsuarioPorId(dto.getId()))
                        .withSelfRel(),

                linkTo(methodOn(UsuarioController.class)
                        .listarUsuarios())
                        .withRel("usuarios")
        );
    }
}