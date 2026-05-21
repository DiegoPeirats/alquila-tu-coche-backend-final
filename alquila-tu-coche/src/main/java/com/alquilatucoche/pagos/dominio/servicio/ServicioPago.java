package com.alquilatucoche.pagos.dominio.servicio;

import com.alquilatucoche.pagos.aplicacion.respuesta.StripeSessionDetails;
import com.alquilatucoche.pagos.infraestructura.peticiones.DatosPagoOferta;
import com.alquilatucoche.pagos.infraestructura.peticiones.PeticionEmisionPago;
import com.alquilatucoche.pagos.aplicacion.respuesta.ConfirmacionPago;
import com.stripe.exception.StripeException;

public interface ServicioPago {
	
	StripeSessionDetails recibirPago(DatosPagoOferta datos) throws StripeException;
	
	String enviarPago(PeticionEmisionPago peticion) throws StripeException;
	
	ConfirmacionPago confirmarPago(String sessionId, Long transaccionId, Long precio) throws StripeException;

}
