package com.alquilatucoche.pagos.aplicacion.servicio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.alquilatucoche.oferta.dominio.servicio.ServicioOferta;
import com.alquilatucoche.pagos.aplicacion.respuesta.ImporteNoAdecuadoException;
import com.alquilatucoche.pagos.aplicacion.respuesta.PagoNoEncontradoExcepcion;
import com.alquilatucoche.pagos.aplicacion.respuesta.StripeSessionDetails;
import com.alquilatucoche.pagos.dominio.entidad.PagoEnviado;
import com.alquilatucoche.pagos.dominio.entidad.PagoRecibido;
import com.alquilatucoche.pagos.dominio.entidad.TipoPago;
import com.alquilatucoche.pagos.dominio.servicio.ServicioPago;
import com.alquilatucoche.pagos.dominio.servicio.ServicioStripe;
import com.alquilatucoche.pagos.infraestructura.peticiones.DatosPagoOferta;
import com.alquilatucoche.pagos.infraestructura.peticiones.PeticionEmisionPago;
import com.alquilatucoche.pagos.infraestructura.peticiones.PeticionRecepcionPago;
import com.alquilatucoche.pagos.infraestructura.repositorio.RepositorioPagosEnviados;
import com.alquilatucoche.pagos.infraestructura.repositorio.RepositorioPagosRecibidos;
import com.alquilatucoche.pagos.aplicacion.respuesta.ConfirmacionPago;
import com.alquilatucoche.usuarios.aplicacion.respuesta.DetallesUsuarioDTO;
import com.alquilatucoche.usuarios.dominio.servicio.ServicioUsuario;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ImplementacionServicioPago implements ServicioPago {

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    private final ServicioStripe servicioStripe;

    private final RepositorioPagosRecibidos repositorioPagosRecibidos;

    private final RepositorioPagosEnviados repositorioPagosEnviados;

    private final ServicioOferta servicioOferta;

    private final ServicioUsuario servicioUsuario;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
    }

    @Override
    public StripeSessionDetails recibirPago(DatosPagoOferta datos) throws StripeException {

        String idStripeCliente =
                servicioStripe.crearCliente(servicioUsuario.miInformacion());

        Double precio =
                servicioOferta.obtenerPrecioPorContratacion(
                        datos.getOfertaId(),
                        datos.getDiasContratados()
                ) * 100;

        PeticionRecepcionPago peticion = PeticionRecepcionPago.builder()
                .idCliente(servicioUsuario.miInformacion().getId().toString())
                .idStripeCliente(idStripeCliente)
                .ofertaId(datos.getOfertaId())
                .precio(precio)

                // URLs reales frontend
                .urlExito("http://192.168.0.15:3000/success.html?session_id={CHECKOUT_SESSION_ID}")
                .urlFallo("http://192.168.0.15:3000/error.html")

                .build();

        Session session = Session.create(
                servicioStripe.crearSesion(peticion)
        );

        return new StripeSessionDetails(
                session.getId(),
                session.getUrl()
        );
    }

    @Override
    @Transactional
    public String enviarPago(PeticionEmisionPago peticion)
            throws StripeException {

        if (!servicioStripe.comprobacionCuentaValida(
                peticion.getPropietarioStripeId())) {

            return "El usuario destino no tiene una cuenta válida para recibir el pago";
        }

        PagoRecibido pagoRecibido =
                repositorioPagosRecibidos
                        .findByPaymentIntentId(peticion.getPaymentIntent())
                        .orElseThrow(PagoNoEncontradoExcepcion::new);

        Long precioAPagar =
                Math.round(pagoRecibido.getImporte() / 1.1);

        String transferId =
                servicioStripe.transfirACuenta(
                        peticion,
                        precioAPagar
                );

        PagoEnviado pagoEnviado = PagoEnviado.builder()
                .tipoPago(TipoPago.ENVIADO)
                .transferId(transferId)
                .paymentIntentId(pagoRecibido.getPaymentIntentId())
                .importe(precioAPagar)
                .build();

        repositorioPagosEnviados.save(pagoEnviado);

        return "Resultado Exitoso";
    }

    @Override
    public ConfirmacionPago confirmarPago(
            String sessionId,
            Long usuarioId,
            Long precio
    ) throws StripeException {

        Session session = Session.retrieve(sessionId);

        if (!"complete".equals(session.getStatus())) {
            throw new RuntimeException("El pago no se ha completado");
        }

        String paymentIntentId = session.getPaymentIntent();

        Long importe = session.getAmountTotal();

        if (!importe.equals(precio * 100)) {
            throw new ImporteNoAdecuadoException();
        }
        
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		
		DetallesUsuarioDTO detallesUsuario = (DetallesUsuarioDTO) auth.getPrincipal();

        PagoRecibido pago = PagoRecibido.builder()
                .usuarioId(detallesUsuario.getId())
                .paymentIntentId(paymentIntentId)
                .sessionId(sessionId)
                .importe(importe)
                .build();

        repositorioPagosRecibidos.save(pago);

        return new ConfirmacionPago(paymentIntentId, pago.getId());
    }
}