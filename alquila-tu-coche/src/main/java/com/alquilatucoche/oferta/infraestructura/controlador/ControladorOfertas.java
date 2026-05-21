package com.alquilatucoche.oferta.infraestructura.controlador;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alquilatucoche.oferta.aplicacion.respuesta.OfertaDTO;
import com.alquilatucoche.oferta.aplicacion.respuesta.ResultadoContratacion;
import com.alquilatucoche.oferta.dominio.servicio.ServicioContratacion;
import com.alquilatucoche.oferta.dominio.servicio.ServicioOferta;
import com.alquilatucoche.oferta.infraestructura.peticiones.FiltroBusquedaOfertas;
import com.alquilatucoche.oferta.infraestructura.peticiones.PeticionContratacionOferta;
import com.alquilatucoche.oferta.infraestructura.peticiones.PeticionCreacionOferta;
import com.alquilatucoche.oferta.infraestructura.peticiones.PeticionModificarOferta;
import com.stripe.exception.StripeException;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ofertas")
@RequiredArgsConstructor
public class ControladorOfertas {

    private final ServicioOferta servicioOferta;
    private final ServicioContratacion servicioContratacion;

    @PostMapping("/crear")
	public ResponseEntity<OfertaDTO> crearOferta(@RequestBody PeticionCreacionOferta peticion){
		return ResponseEntity.status(HttpStatus.CREATED).body(servicioOferta.crearOferta(peticion));
	}
	
	
	@PutMapping("/modificar/{id}")
	public ResponseEntity<OfertaDTO> modificarOferta(@RequestBody PeticionModificarOferta peticion, @PathVariable Long id){
		return ResponseEntity.status(HttpStatus.OK).body(servicioOferta.modificarOferta(peticion, id));
	}

	
	@DeleteMapping("/eliminarOferta/{id}")
	public ResponseEntity<String> eliminarOferta(@PathVariable Long id){
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(servicioOferta.eliminarOferta(id));
	}

	
	@PostMapping("/obtenerOfertas")
	public ResponseEntity<List<OfertaDTO>> obtenerOfertas(@RequestBody FiltroBusquedaOfertas filtro){
		return ResponseEntity.status(HttpStatus.CREATED).body(servicioOferta.obtenerOfertas(filtro));
	}
	
	
	@GetMapping("/obtenerOfertas")
	public ResponseEntity<List<OfertaDTO>> obtenerOfertas(){
		return ResponseEntity.status(HttpStatus.CREATED).body(servicioOferta.obtenerOfertas(null));
	}

	
	@PostMapping("/contratarOferta")
	public ResponseEntity<ResultadoContratacion> contratarOferta(@RequestBody PeticionContratacionOferta peticion) throws StripeException{
		return ResponseEntity.status(HttpStatus.OK).body(servicioContratacion.contratarOferta(peticion));
	}

    @GetMapping("/{id}")
    public ResponseEntity<OfertaDTO> getOferta(@PathVariable Long id) {
        return ResponseEntity.ok(servicioOferta.obtenerOferta(id));
    }

    @GetMapping("/mis-ofertas")
    public ResponseEntity<List<OfertaDTO>> misOfertas() {
        return ResponseEntity.ok(servicioOferta.misOfertas());
    }
}
