package com.alquilatucoche.pagos.infraestructura.peticiones;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DatosPagoOferta {
	
	private Long ofertaId;
	
	private Integer diasContratados;
	
	private Long usuarioId;

}
