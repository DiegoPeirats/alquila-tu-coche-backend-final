package com.alquilatucoche.oferta.aplicacion.servicio;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.alquilatucoche.oferta.aplicacion.respuesta.OfertaDTO;
import com.alquilatucoche.oferta.aplicacion.respuesta.excepcion.OfertaNoEncontradaExcepcion;
import com.alquilatucoche.oferta.aplicacion.utiles.OfertaMapper;
import com.alquilatucoche.oferta.dominio.entidad.EstadoOferta;
import com.alquilatucoche.oferta.dominio.entidad.Oferta;
import com.alquilatucoche.oferta.dominio.servicio.ServicioOferta;
import com.alquilatucoche.oferta.infraestructura.peticiones.FiltroBusquedaOfertas;
import com.alquilatucoche.oferta.infraestructura.peticiones.PeticionCreacionOferta;
import com.alquilatucoche.oferta.infraestructura.peticiones.PeticionModificarOferta;
import com.alquilatucoche.oferta.infraestructura.repositorio.RepositorioOfertas;
import com.alquilatucoche.usuarios.aplicacion.respuesta.DetallesUsuarioDTO;
import com.alquilatucoche.valoracion.aplicacion.respuesta.ValoracionDTO;
import com.alquilatucoche.valoracion.aplicacion.servicio.ImplementacionServicioValoracion;
import com.alquilatucoche.valoracion.infraestructura.repositorio.RepositorioValoracion;
import com.alquilatucoche.vehiculos.aplicacion.respuesta.VehiculoDTO;
import com.alquilatucoche.vehiculos.aplicacion.servicio.ImplementacionServicioVehiculo;
import com.alquilatucoche.vehiculos.dominio.servicio.ServicioVehiculo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ImplementacionServicioOferta implements ServicioOferta{
	
	private final RepositorioOfertas repositorio;
	
	private final OfertaMapper mapper;
	
	private final ImplementacionServicioVehiculo servicioVehiculo;
	
	private final RepositorioValoracion repoValoraciones;

	@Override
	public OfertaDTO crearOferta(PeticionCreacionOferta peticion) {

		Oferta oferta = mapper.crearOfertaDesdePeticion(peticion);
		
		oferta.setEstado(EstadoOferta.DISPONIBLE);
		
		oferta.setVehiculo(servicioVehiculo.getVehiculo(peticion.getIdVehiculo()));
		
		repositorio.save(oferta);
		
		return mapearOferta(oferta);
	}

	@Override
	public String eliminarOferta(Long id) {

		repositorio.deleteById(id);
		
		return "Oferta eliminada con éxito";
	}

	@Override
	public OfertaDTO modificarOferta(PeticionModificarOferta peticion, Long id) {
		
		Oferta oferta = encontrarOferta(id);
		
		mapper.actualizarOfertaDesdePeticion(peticion, oferta);
		
		repositorio.save(oferta);
		
		return mapearOferta(oferta);
	}

	@Override
	public List<OfertaDTO> obtenerOfertas(FiltroBusquedaOfertas filtro) {
		
		return repositorio.findAll().stream()
				.filter(oferta -> {
					
					if (filtro == null) return true;
					
					Long idVehiculo = oferta.getVehiculo().getId();
					
					VehiculoDTO vehiculo = servicioVehiculo.encontrarVehiculo(idVehiculo);
					
					boolean tipoCorrecto = true;
					
					if (filtro.getTipoVehiculo() != null) tipoCorrecto = vehiculo.getTipo().equals(filtro.getTipoVehiculo());
					
					boolean provinciaCorrecta = true;
					
					if (filtro.getProvincia() != null && !filtro.getProvincia().isBlank()) provinciaCorrecta = vehiculo.getProvincia().equalsIgnoreCase(filtro.getProvincia());
					
					boolean precioMinimoCorrecto = true;
					
					if (filtro.getPrecioMinimo() != null) precioMinimoCorrecto = filtro.getPrecioMinimo() >= oferta.getPrecioPorDia();
					
					boolean precioMaximoCorrecto = true;
					
					if (filtro.getPrecioMaximo() != null) precioMinimoCorrecto = filtro.getPrecioMaximo() <= oferta.getPrecioPorDia();
					
					return tipoCorrecto && provinciaCorrecta && precioMaximoCorrecto && precioMinimoCorrecto;
				})
				.filter(of -> of.getEstado() == EstadoOferta.DISPONIBLE)
				.map(oferta -> mapearOferta(oferta))
				.collect(Collectors.toList());
	}
	
	@Override
	public List<OfertaDTO> misOfertas() {
		
		return repositorio.findAll().stream()
				.filter(oferta -> {
					
					Long idPropietario = oferta.getVehiculo().getPropietario().getId();
					
					Authentication auth = SecurityContextHolder.getContext().getAuthentication();
					
					DetallesUsuarioDTO detallesUsuario = (DetallesUsuarioDTO) auth.getPrincipal();
					
					return detallesUsuario.getId() == idPropietario;
				})
				.filter(of -> of.getEstado() == EstadoOferta.DISPONIBLE)
				.map(oferta -> mapearOferta(oferta))
				.collect(Collectors.toList());
	}
	
	@Override
	public OfertaDTO obtenerOferta(Long id) {
		
		return repositorio.findById(id)
				.map(oferta -> mapearOferta(oferta))
				.orElseThrow(() -> new OfertaNoEncontradaExcepcion());
	}

	@Override
	public Double obtenerPrecioPorContratacion(Long idOferta, Integer diasAContratar) {
		
		Oferta oferta = encontrarOferta(idOferta);
		
		return oferta.getPrecioPorDia() * diasAContratar;
	}

	@Override
	public void establecerOfertaContratada(Long idOferta) {
		
		Oferta oferta = encontrarOferta(idOferta);
		
		oferta.setEstado(EstadoOferta.CONTRATADA);
		
		repositorio.save(oferta);
		
	}
	
	private Oferta encontrarOferta(Long id) {
		return repositorio.findById(id)
				.orElseThrow(() -> new OfertaNoEncontradaExcepcion());
	}

	@Override
	public void liberarOfertas(List<Long> ids) {
		repositorio.liberarOfertas(ids);
		
	}

	@Override
	public List<Long> obtenerIdOfertas(Long propietarioId) {
		
		List<Long> idVehiculos = servicioVehiculo.obtenerVehiculosPropietario(propietarioId)
				.stream()
				.map(vehiculo -> vehiculo.getId())
				.collect(Collectors.toList());
		
		return idVehiculos.stream()
		        .map(idVehiculo -> repositorio.findAllByVehiculo_Id(idVehiculo)) 
		        .flatMap(List::stream) 
		        .map(Oferta::getId) 
		        .toList();
	}
	
	private OfertaDTO mapearOferta(Oferta oferta) {
		OfertaDTO dto = mapper.toDto(oferta);
		dto.setIdVehiculo(oferta.getVehiculo().getId());
		dto.setVehiculo(servicioVehiculo.mapearVehiculo(oferta.getVehiculo()));
	    dto.setValoraciones(
	            repoValoraciones.findAllByOferta_Id(oferta.getId())
	                    .stream()
	                    .map(valo -> new ValoracionDTO(
	                    		valo.getId(),
	                    		valo.getUsuario().getId(),
	                    		valo.getOferta().getId(),
	                    		valo.getMensaje(),
	                    		valo.getValoracion(),
	                    		valo.getCreatedAt(),
	                    		valo.getModifiedAt()
	                    ))
	                    .collect(Collectors.toList())
	    );
	    return dto;
	}

}
