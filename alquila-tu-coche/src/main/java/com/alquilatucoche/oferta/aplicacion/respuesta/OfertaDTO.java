package com.alquilatucoche.oferta.aplicacion.respuesta;

import java.util.List;

import com.alquilatucoche.oferta.dominio.entidad.EstadoOferta;
import com.alquilatucoche.reserva.dominio.entidad.Reserva;
import com.alquilatucoche.valoracion.aplicacion.respuesta.ValoracionDTO;
import com.alquilatucoche.valoracion.dominio.entidad.Valoracion;
import com.alquilatucoche.vehiculos.aplicacion.respuesta.VehiculoDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OfertaDTO {
	
	private Long id;
	
	private EstadoOferta estado;
	
	private Double precioPorDia;

	private Long idVehiculo;
	
	private VehiculoDTO vehiculo;
	
	private List<Reserva> reservas;
	
	private List<ValoracionDTO> valoraciones;


}
