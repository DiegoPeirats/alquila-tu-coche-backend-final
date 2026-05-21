package com.alquilatucoche.usuarios.aplicacion.respuesta;

import java.util.List;

import com.alquilatucoche.reserva.aplicacion.respuesta.ReservaDTO;
import com.alquilatucoche.valoracion.aplicacion.respuesta.ValoracionDTO;
import com.alquilatucoche.vehiculos.aplicacion.respuesta.VehiculoDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class PropietarioDTO extends UsuarioDTO {
	
	private Long id;
	
	private String nombre;
	
	private String apellidos;
	
	private String genero;
	
	private String direccion;
	
	private String provincia;
	
	private String email;
	
	private String numeroTelefono;

	private byte[] imagenPerfil;
    private List<VehiculoDTO> vehiculos;
    private String cuenta;
    private List<ValoracionDTO> valoracionesRecibidas;
    private List<ReservaDTO> reservas;
}
