package com.alquilatucoche.oferta.aplicacion.utiles;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.alquilatucoche.oferta.aplicacion.respuesta.OfertaDTO;
import com.alquilatucoche.oferta.dominio.entidad.Oferta;
import com.alquilatucoche.oferta.infraestructura.peticiones.PeticionCreacionOferta;
import com.alquilatucoche.oferta.infraestructura.peticiones.PeticionModificarOferta;
import com.alquilatucoche.vehiculos.aplicacion.utiles.VehiculoMapper;

@Mapper(
	    componentModel = "spring",
	    uses = VehiculoMapper.class
	)
	public interface OfertaMapper {

	    @Mapping(source = "vehiculo", target = "vehiculo")
	    OfertaDTO toDto(Oferta oferta);

	    @BeanMapping(
	        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
	    )
	    void actualizarOfertaDesdePeticion(
	        PeticionModificarOferta peticion,
	        @MappingTarget Oferta oferta
	    );

	    Oferta crearOfertaDesdePeticion(
	        PeticionCreacionOferta peticion
	    );
	}