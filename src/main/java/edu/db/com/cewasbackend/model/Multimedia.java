package edu.db.com.cewasbackend.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "multimedia")
public class Multimedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_imagen") // <-- Forzamos explícitamente el nombre de la columna física en MySQL
    private Integer id_imagen;

    @Column(name = "seccion")
    private String seccion;

    @Column(name = "ruta_archivo")
    private String ruta_archivo;

    @Column(name = "nombre_original")
    private String nombre_original;

    @Column(name = "id_usuario_editor")
    private Integer idUsuarioEditor;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_subida", insertable = false, updatable = false)
    private Date fechaSubida;
    
    
    // Constructor vacío explícito para buenas prácticas de JPA
    public Multimedia() {}

    
    public Integer getIdUsuarioEditor() {
        return idUsuarioEditor;
    }

    public void setIdUsuarioEditor(Integer idUsuarioEditor) {
        this.idUsuarioEditor = idUsuarioEditor;
    }

    public Date getFechaSubida() {
        return fechaSubida;
    }

    public void setFechaSubida(Date fechaSubida) {
        this.fechaSubida = fechaSubida;
    }

    // --- MANTÉN TUS GETTERS Y SETTERS VIEJOS ABAJO ---
    public Integer getId_imagen() { return id_imagen; }
    public void setId_imagen(Integer id_imagen) { this.id_imagen = id_imagen; }
    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }
    public String getRuta_archivo() { return ruta_archivo; }
    public void setRuta_archivo(String ruta_archivo) { this.ruta_archivo = ruta_archivo; }
    public String getNombre_original() { return nombre_original; }
    public void setNombre_original(String nombre_original) { this.nombre_original = nombre_original; }
  
}