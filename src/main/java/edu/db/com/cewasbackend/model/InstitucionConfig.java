package edu.db.com.cewasbackend.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "institucion_config")
public class InstitucionConfig implements Serializable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_config")
    private Integer id_config;

    @Column(name = "quienes_somos", columnDefinition = "TEXT")
    private String quienesSomos;

    @Column(columnDefinition = "TEXT")
    private String mision;

    @Column(columnDefinition = "TEXT")
    private String vision;

    // 🔥 NUEVOS CAMPOS PARA CONTACTO
    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "correo", length = 100)
    private String correo;

    // Constructor vacío
    public InstitucionConfig() {}

    // Getters y Setters existentes
    public Integer getId_config() { return id_config; }
    public void setId_config(Integer id_config) { this.id_config = id_config; }
    
    public String getQuienesSomos() { return quienesSomos; }
    public void setQuienesSomos(String quienesSomos) { this.quienesSomos = quienesSomos; }
    
    public String getMision() { return mision; }
    public void setMision(String mision) { this.mision = mision; }
    
    public String getVision() { return vision; }
    public void setVision(String vision) { this.vision = vision; }

    // 🔥 NUEVOS GETTERS Y SETTERS
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
}