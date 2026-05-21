package com.alquilatucoche.vehiculos.aplicacion.respuesta;

import java.util.List;

import com.alquilatucoche.oferta.aplicacion.respuesta.OfertaDTO;
import com.alquilatucoche.vehiculos.dominio.entidad.TipoVehiculo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VehiculoDTO {
	
	private Long id;
	
	private TipoVehiculo tipo;
	
	private Long propietarioId;
	
	private String provincia;
	
//	private List<OfertaDTO> ofertas;
	
	private List<String> imagenes;
	
	private String marca;
	
	private String modelo;
	
	private Integer anio;

}
