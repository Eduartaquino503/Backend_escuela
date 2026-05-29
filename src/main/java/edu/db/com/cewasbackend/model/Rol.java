/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.db.com.cewasbackend.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "roles")
public class Rol implements Serializable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Integer id_rol;
    
    @Column(name = "nombre_rol", nullable = false, unique = true, length = 50)
    private String nombre_rol;
    
    public Rol() {
    }
    
    public Rol(String nombre_rol) {
        this.nombre_rol = nombre_rol;
    }
    
    public Integer getId_rol() {
        return id_rol;
    }
    
    public void setId_rol(Integer id_rol) {
        this.id_rol = id_rol;
    }
    
    public String getNombre_rol() {
        return nombre_rol;
    }
    
    public void setNombre_rol(String nombre_rol) {
        this.nombre_rol = nombre_rol;
    }
}