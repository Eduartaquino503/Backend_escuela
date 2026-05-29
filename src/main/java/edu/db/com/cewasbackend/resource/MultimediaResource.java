package edu.db.com.cewasbackend.resource;

import edu.db.com.cewasbackend.model.Multimedia;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Path("multimedia")
@Produces(MediaType.APPLICATION_JSON)
public class MultimediaResource {

    @PersistenceContext(unitName = "CEWAS_PU")
    private EntityManager em;

    private static final String RUTA = "/opt/cewas/uploads/";

    @GET
    public Response obtenerImagenes() {
        List<Multimedia> lista = em.createQuery("SELECT m FROM Multimedia m", Multimedia.class).getResultList();
        return Response.ok(lista).build();
    }

    @DELETE
    @Path("{id}")
    @Transactional
    public Response eliminar(@PathParam("id") Integer id) {
        Multimedia m = em.find(Multimedia.class, id);
        if (m == null) return Response.status(Response.Status.NOT_FOUND).build();

        try {
            Files.deleteIfExists(Paths.get(RUTA + m.getRuta_archivo()));
        } catch (Exception e) {
            System.err.println("No se pudo borrar el archivo físico: " + e.getMessage());
        }

        em.remove(m);
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("ok", true);
        return Response.ok(respuesta).build();
    }

    @POST
    @Path("upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Transactional
    public Response subirImagen(
            @FormDataParam("file") InputStream fileInputStream,
            @FormDataParam("file") FormDataContentDisposition fileMetaData,
            @FormDataParam("seccion") String seccion
    ) {
        try {
            java.io.File dir = new java.io.File(RUTA);
            if (!dir.exists()) dir.mkdirs();

            String original = (fileMetaData != null && fileMetaData.getFileName() != null) ? fileMetaData.getFileName() : "archivo.jpg";
            String extension = original.contains(".") ? original.substring(original.lastIndexOf(".")) : ".jpg";
            Map<String, Object> jsonResponse = new HashMap<>();

            if (seccion.startsWith("galeria")) {
                List<Multimedia> galeria = em.createQuery("SELECT m FROM Multimedia m WHERE m.seccion LIKE 'galeria%' ORDER BY m.id_imagen ASC", Multimedia.class).getResultList();
                if (galeria.size() >= 8) {
                    Multimedia viejo = galeria.get(0);
                    Files.deleteIfExists(Paths.get(RUTA + viejo.getRuta_archivo()));
                    em.remove(viejo);
                }

                String nombreArchivo = "galeria_" + System.currentTimeMillis() + extension;
                Files.copy(fileInputStream, Paths.get(RUTA + nombreArchivo), StandardCopyOption.REPLACE_EXISTING);

                Multimedia m = new Multimedia();
                m.setSeccion("galeria");
                m.setRuta_archivo(nombreArchivo);
                m.setNombre_original(original);
                m.setIdUsuarioEditor(1);
                em.persist(m);

                jsonResponse.put("ok", true);
                jsonResponse.put("archivo", nombreArchivo);
                return Response.ok(jsonResponse).build();
            }

            List<Multimedia> existentes = em.createQuery("SELECT m FROM Multimedia m WHERE m.seccion = :sec", Multimedia.class)
                    .setParameter("sec", seccion).getResultList();
            Multimedia m = existentes.isEmpty() ? new Multimedia() : existentes.get(0);

            if (!existentes.isEmpty()) {
                Files.deleteIfExists(Paths.get(RUTA + m.getRuta_archivo()));
            } else {
                m.setSeccion(seccion);
            }

            String nombreArchivo = seccion + "_" + System.currentTimeMillis() + extension;
            Files.copy(fileInputStream, Paths.get(RUTA + nombreArchivo), StandardCopyOption.REPLACE_EXISTING);

            m.setRuta_archivo(nombreArchivo);
            m.setNombre_original(original);
            m.setIdUsuarioEditor(1);

            if (existentes.isEmpty()) em.persist(m); else em.merge(m);

            jsonResponse.put("ok", true);
            jsonResponse.put("archivo", nombreArchivo);
            return Response.ok(jsonResponse).build();

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("ok", false);
            return Response.serverError().entity(errorResponse).build();
        }
    }

    @GET
    @Path("archivo/{nombre}")
    public Response obtenerArchivoFisico(@PathParam("nombre") String nombre) {
        java.io.File archivo = new java.io.File(RUTA + nombre);
        if (!archivo.exists()) return Response.status(Response.Status.NOT_FOUND).build();

        String contentType = "image/jpeg";
        try {
            contentType = Files.probeContentType(archivo.toPath());
            if (contentType == null) contentType = "image/jpeg";
        } catch (Exception e) {
            System.err.println("Error decodificando Content-Type: " + e.getMessage());
        }
        return Response.ok(archivo).type(contentType).build();
    }
}