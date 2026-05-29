package edu.db.com.cewasbackend.resource;

import edu.db.com.cewasbackend.model.InstitucionConfig;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("institucion")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InstitucionResource {

    @PersistenceContext(unitName = "CEWAS_PU")
    private EntityManager em;

    @GET
    public Response obtenerInfo() {
        InstitucionConfig config = em.find(InstitucionConfig.class, 1);
        if (config == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(config).build();
    }

    @GET
    @Path("contacto")
    public Response obtenerContacto() {
        try {
            InstitucionConfig config = em.find(InstitucionConfig.class, 1);
            Map<String, String> contacto = new HashMap<>();

            if (config == null) {
                contacto.put("telefono", "2229-9067");
                contacto.put("correo", "cewas2000@gmail.com");
            } else {
                contacto.put("telefono", config.getTelefono() != null ? config.getTelefono() : "2229-9067");
                contacto.put("correo", config.getCorreo() != null ? config.getCorreo() : "cewas2000@gmail.com");
            }
            return Response.ok(contacto).build();
        } catch (Exception e) {
            return Response.serverError().entity("Error al obtener contacto").build();
        }
    }

    @POST
    @Path("contacto")
    @Transactional
    public Response actualizarContacto(Map<String, String> datosContacto) {
        try {
            String telefono = datosContacto.get("telefono");
            String correo = datosContacto.get("correo");
            InstitucionConfig actual = em.find(InstitucionConfig.class, 1);

            if (actual == null) {
                actual = new InstitucionConfig();
                actual.setId_config(1);
                actual.setQuienesSomos("Contenido base...");
                actual.setMision("Misión base...");
                actual.setVision("Visión base...");
                actual.setTelefono(telefono);
                actual.setCorreo(correo);
                em.persist(actual);
            } else {
                actual.setTelefono(telefono);
                actual.setCorreo(correo);
                em.merge(actual);
            }

            Map<String, String> response = new HashMap<>();
            response.put("mensaje", "Contacto actualizado correctamente");
            return Response.ok(response).build();
        } catch (Exception e) {
            return Response.serverError().entity("Error al actualizar contacto: " + e.getMessage()).build();
        }
    }

    @POST
    @Path("actualizar")
    @Transactional
    public Response actualizar(InstitucionConfig datos) {
        try {
            InstitucionConfig actual = em.find(InstitucionConfig.class, 1);
            if (actual != null) {
                actual.setQuienesSomos(datos.getQuienesSomos());
                actual.setMision(datos.getMision());
                actual.setVision(datos.getVision());
                em.merge(actual);
                return Response.ok(actual).build();
            }
            return Response.status(Response.Status.NOT_FOUND).build();
        } catch (Exception e) {
            return Response.serverError().entity("Error al actualizar: " + e.getMessage()).build();
        }
    }
}