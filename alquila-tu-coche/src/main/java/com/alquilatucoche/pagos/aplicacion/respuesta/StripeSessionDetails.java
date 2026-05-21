package com.alquilatucoche.pagos.aplicacion.respuesta;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StripeSessionDetails {
	
	private String sessionId;
	
	private String url;

}
