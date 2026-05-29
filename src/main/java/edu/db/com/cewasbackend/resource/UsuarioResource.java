package edu.db.com.cewasbackend.resource;

import edu.db.com.cewasbackend.dto.LoginRequest;
import edu.db.com.cewasbackend.model.Usuario;
import edu.db.com.cewasbackend.model.Rol;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional; // 🔥 IMPORTANTE: Necesario para la transacción
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("auth")
@Produces(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @PersistenceContext(unitName = "CEWAS_PU")
    private EntityManager em;

    // 💡 NOTA: Las cabeceras CORS y el método OPTIONS ahora los maneja de forma
    // centralizada el CorsFilter.java. Se eliminó el bloque @OPTIONS redundante de aquí.

    @POST
    @Path("login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional // 🔥 LA PALABRA MÁGICA: Abre la transacción para que em.merge() funcione sin tirar Error 500
    public Response login(LoginRequest request) {
        try {
            System.out.println("=== LOGIN REQUEST ===");
            System.out.println("Email: " + request.getEmail());

            // Buscar usuario por correo
            List<Usuario> usuarios = em.createQuery(
                            "SELECT u FROM Usuario u WHERE u.correo = :correo",
                            Usuario.class)
                    .setParameter("correo", request.getEmail())
                    .getResultList();

            if (usuarios.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Usuario no encontrado");
                return Response.status(401).entity(error).build();
            }

            Usuario usuario = usuarios.get(0);

            // Validar contraseña (Comparación directa de texto plano)
            if (!usuario.getPassword_hash().equals(request.getPassword())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Contraseña incorrecta");
                return Response.status(401).entity(error).build();
            }

            // Validar si está activo
            if (usuario.getActivo() == null || usuario.getActivo() != 1) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Usuario inactivo");
                return Response.status(401).entity(error).build();
            }

            // Obtener el nombre del rol desde la tabla roles
            String rolNombre = obtenerNombreRol(usuario.getId_rol());
            usuario.setRolNombre(rolNombre);

            System.out.println("Usuario: " + usuario.getCorreo() + " - Rol: " + rolNombre);

            // Construir respuesta estructurada para Angular
            Map<String, Object> response = new HashMap<>();
            response.put("id", usuario.getId_usuario());
            response.put("correo", usuario.getCorreo());
            response.put("nombre", usuario.getNombre_completo());
            response.put("rol", rolNombre);        // ← Campo clave para la sesión de Angular
            response.put("id_rol", usuario.getId_rol());
            response.put("activo", usuario.getActivo() == 1);
            response.put("token", generarToken(usuario.getId_usuario()));

            // Actualizar último login de forma segura bajo la transacción activa
            usuario.setUltimo_login(new java.util.Date());
            em.merge(usuario);

            return Response.ok(response).build();

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error interno del servidor");
            return Response.status(500).entity(error).build();
        }
    }

    private String obtenerNombreRol(Integer idRol) {
        if (idRol == null) return "usuario";

        try {
            String rolNombre = em.createQuery(
                            "SELECT r.nombre_rol FROM Rol r WHERE r.id_rol = :idRol",
                            String.class)
                    .setParameter("idRol", idRol)
                    .getSingleResult();
            return rolNombre != null ? rolNombre.toLowerCase() : "usuario";
        } catch (Exception e) {
            System.err.println("Error obteniendo rol: " + e.getMessage());
            switch (idRol) {
                case 1: return "administrador";
                case 2: return "director";
                default: return "usuario";
            }
        }
    }

    private String generarToken(Integer userId) {
        return "token_" + userId + "_" + System.currentTimeMillis();
    }
}