package com.alquilatucoche.pagos.aplicacion.respuesta;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ConfirmacionPago {
	
	private String paymentIntent;
	
	private Long pagoId;

}
