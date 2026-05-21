package com.alquilatucoche.pagos.infraestructura.peticiones;

import lombok.Getter;

@Getter
public class DatosConfirmarPago {
	
    private String sessionId;
    private Long usuarioId;
    private Long precio; 

}
