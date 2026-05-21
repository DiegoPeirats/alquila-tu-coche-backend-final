package com.alquilatucoche.reserva.aplicacion.servicio;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alquilatucoche.oferta.aplicacion.respuesta.excepcion.OfertaNoEncontradaExcepcion;
import com.alquilatucoche.oferta.dominio.entidad.Oferta;
import com.alquilatucoche.oferta.infraestructura.repositorio.RepositorioOfertas;
import com.alquilatucoche.pagos.aplicacion.respuesta.PagoNoEncontradoExcepcion;
import com.alquilatucoche.pagos.aplicacion.servicio.ImplementacionServicioPago;
import com.alquilatucoche.pagos.dominio.entidad.PagoRecibido;
import com.alquilatucoche.pagos.infraestructura.repositorio.RepositorioPagosRecibidos;
import com.alquilatucoche.reserva.aplicacion.respuesta.ReservaDTO;
import com.alquilatucoche.reserva.aplicacion.respuesta.ReservaNoEncontradaException;
import com.alquilatucoche.reserva.aplicacion.utiles.ReservaMapper;
import com.alquilatucoche.reserva.dominio.entidad.EstadoReserva;
import com.alquilatucoche.reserva.dominio.entidad.Reserva;
import com.alquilatucoche.reserva.dominio.servicio.ServicioReserva;
import com.alquilatucoche.reserva.infraestructura.peticiones.PeticionCrearReserva;
import com.alquilatucoche.reserva.infraestructura.peticiones.PeticionModificarReserva;
import com.alquilatucoche.reserva.infraestructura.repositorio.RepositorioReserva;
import com.alquilatucoche.usuarios.aplicacion.respuesta.DetallesUsuarioDTO;
import com.alquilatucoche.usuarios.aplicacion.respuesta.excepciones.UsuarioNoEncontradoExcepcion;
import com.alquilatucoche.usuarios.dominio.entidad.Propietario;
import com.alquilatucoche.usuarios.dominio.entidad.Usuario;
import com.alquilatucoche.usuarios.infrastructura.repositorio.RepositorioUsuario;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ImplementacionServicioReserva implements ServicioReserva{
	
	private final RepositorioReserva repositorio;

	private final ReservaMapper mapper;
	
	private final RepositorioPagosRecibidos repoPago;
	
	private final RepositorioOfertas repoOfertas;
	
	private final RepositorioUsuario repoUsuario;
	
	@Override
	public ReservaDTO crearReserva(PeticionCrearReserva peticion) {
		
		Reserva reserva = mapper.crearReservaDesdePeticion(peticion);
		
		reserva.setEstado(EstadoReserva.PENDIENTE);
		
		Oferta oferta = repoOfertas.findById(peticion.getOfertaId())
				.orElseThrow(() -> new OfertaNoEncontradaExcepcion());
		
		reserva.setOferta(oferta);
		
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		
		DetallesUsuarioDTO detallesUsuario = (DetallesUsuarioDTO) auth.getPrincipal();
		
		Usuario user = repoUsuario.findById(detallesUsuario.getId()).orElseThrow(() -> new UsuarioNoEncontradoExcepcion());
		
		reserva.setUsuario(user);
		
		repositorio.save(reserva);
		
		return mapearReserva(reserva);
	}

	@Override
	public String eliminarReserva(Long id) {
		repositorio.deleteById(id);
		return "Reserva eliminada con éxito";
	}

	@Override
	public ReservaDTO modificarReserva(PeticionModificarReserva peticion) {
		
		Reserva reserva = getReserva(peticion.getId());
		
		mapper.actualizarReservaDesdePeticion(peticion, reserva);
		
		repositorio.save(reserva);
		
		return mapearReserva(reserva);
	}

	@Override
	public ReservaDTO obtenerReserva(Long id) {
		Reserva reserva = getReserva(id);
		return mapper.toDto(reserva);
		
	}
	
	private Reserva getReserva(Long id) {
		return repositorio.findById(id)
				.orElseThrow(() -> new ReservaNoEncontradaException());
	}

	@Override
	public List<ReservaDTO> obtenerReservas(Long usuarioId) {

	    if (usuarioId == null || usuarioId == 0L) {

	        Authentication auth = SecurityContextHolder
	                .getContext()
	                .getAuthentication();

	        DetallesUsuarioDTO detallesUsuario =
	                (DetallesUsuarioDTO) auth.getPrincipal();

	        usuarioId = detallesUsuario.getId();
	    }

	    Long finalUsuarioId = usuarioId;

	    return repositorio.findAll()
	            .stream()
	            .filter(res -> {

	                Long pagoId = res.getPagoId();

	                PagoRecibido pago = repoPago.findById(pagoId)
	                        .orElseThrow(ReservaNoEncontradaException::new);

	                Long userId = pago.getUsuarioId();

	                return userId.equals(finalUsuarioId);
	            })
	            .map(this::mapearReserva)
	            .collect(Collectors.toList());
	}
	
	@Override
	public List<LocalDate> encontrarFechasYaReservadas(Long vehiculoId) {

	    return repositorio.findAllByEstado(EstadoReserva.PENDIENTE)
	            .stream()
	            .filter(reserva -> reserva.getOferta().getVehiculo().getId() == vehiculoId)
	            .flatMap(reserva ->
	                    reserva.getFechaInicio()
	                            .datesUntil(reserva.getFechaFin().plusDays(1))
	            )
	            .toList();
	}
	
    @Scheduled(cron = "0 0 0 * * *") // todos los días a las 00:00
    @Transactional
    public void actualizarReservasPendientes() {

        LocalDate hoy = LocalDate.now();

        List<Reserva> reservas = repositorio.findAllByEstado(EstadoReserva.PENDIENTE);

        reservas.stream()
                .filter(reserva ->
                        !reserva.getFechaInicio().isAfter(hoy)
                )
                .forEach(reserva -> {
                    reserva.setEstado(EstadoReserva.EJECUTANDO);
                    repositorio.save(reserva);
                });
    }
    
    @Scheduled(cron = "0 0 0 * * *") // todos los días a las 00:00
    @Transactional
    public void terminarReservas() {

        LocalDate hoy = LocalDate.now();

        List<Reserva> reservas = repositorio.findAllByEstado(EstadoReserva.EJECUTANDO);

        reservas.stream()
                .filter(reserva ->
                        !reserva.getFechaFin().isAfter(hoy)
                )
                .forEach(reserva -> {
                    reserva.setEstado(EstadoReserva.ACABADA);
                    repositorio.save(reserva);
                });
    }


	@Override
	public ReservaDTO cambiarEstado(EstadoReserva estado, Long idReserva) {
		Reserva res = getReserva(idReserva);
		res.setEstado(estado);
		repositorio.save(res);
		
		return mapearReserva(res);
	}

	@Override
	public List<Long> obtenerIdOfertasCaducadas() {
		return repositorio.findAllByEstado(EstadoReserva.ACABADA).stream()
				.map(res -> res.getOferta().getId())
				.collect(Collectors.toList());
	}
	
	private ReservaDTO mapearReserva(Reserva reserva) {
		ReservaDTO dto = mapper.toDto(reserva);
		dto.setOfertaId(reserva.getOferta().getId());
		dto.setPago(repoPago.findById(reserva.getPagoId()).orElseThrow(()-> new PagoNoEncontradoExcepcion()));
		return dto;
	}


}
