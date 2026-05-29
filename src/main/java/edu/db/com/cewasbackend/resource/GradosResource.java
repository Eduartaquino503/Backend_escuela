package edu.db.com.cewasbackend.resource;

import edu.db.com.cewasbackend.model.Grado;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("grados")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GradosResource {

    @PersistenceContext(unitName = "CEWAS_PU")
    private EntityManager em;

    @GET
    public Response obtenerGrados() {
        List<Grado> lista = em.createQuery("SELECT g FROM Grado g ORDER BY g.id ASC", Grado.class).getResultList();
        return Response.ok(lista).build();
    }

    @POST
    @Transactional
    public Response crearGrado(Grado data) {
        Grado g = new Grado();
        g.setNombre(data.getNombre());
        g.setDescripcion(data.getDescripcion());
        g.setActivado(true);
        g.setTipo(data.getTipo() != null ? data.getTipo().toUpperCase() : "GRADO");
        g.setIdUsuarioEditor(1);

        em.persist(g);
        return Response.status(Response.Status.CREATED).entity(g).build();
    }

    @PUT
    @Path("{id}")
    @Transactional
    public Response actualizarGrado(@PathParam("id") Integer id, Grado data) {
        Grado g = em.find(Grado.class, id);
        if (g == null) return Response.status(Response.Status.NOT_FOUND).build();

        g.setNombre(data.getNombre());
        g.setDescripcion(data.getDescripcion());
        g.setActivado(data.getActivado());
        g.setTipo(data.getTipo() != null ? data.getTipo().toUpperCase() : "GRADO");

        Grado actualizado = em.merge(g);
        return Response.ok(actualizado).build();
    }

    @DELETE
    @Path("{id}")
    @Transactional
    public Response eliminarGrado(@PathParam("id") Integer id) {
        Grado g = em.find(Grado.class, id);
        if (g == null) return Response.status(Response.Status.NOT_FOUND).build();

        em.remove(g);
        return Response.noContent().build();
    }
}