package com.taller.arbitro.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * Entidad Arbitro simplificada para el taller
 * Contiene solo los atributos básicos necesarios
 */
@Entity
@Table(name = "arbitros")
public class Arbitro {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;
    
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;
    
    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(regexp = "^[0-9]{10}$", message = "El teléfono debe contener exactamente 10 dígitos")
    @Column(name = "telefono", nullable = false, length = 10)
    private String telefono;
    
    @NotBlank(message = "El escalafón es obligatorio")
    @Column(name = "escalafon", nullable = false, length = 50)
    private String escalafon;
    
    @NotBlank(message = "La especialidad es obligatoria")
    @Column(name = "especialidad", nullable = false, length = 50)
    private String especialidad;
    
    /**
     * Constructor por defecto
     */
    public Arbitro() {
    }
    
    /**
     * Constructor con parámetros
     */
    public Arbitro(String nombre, String email, String telefono, String escalafon, String especialidad) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.escalafon = escalafon;
        this.especialidad = especialidad;
    }
    
    // Getters y Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getTelefono() {
        return telefono;
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    
    public String getEscalafon() {
        return escalafon;
    }
    
    public void setEscalafon(String escalafon) {
        this.escalafon = escalafon;
    }
    
    public String getEspecialidad() {
        return especialidad;
    }
    
    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }
    
    // Métodos equals, hashCode y toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Arbitro arbitro = (Arbitro) o;
        return id != null && id.equals(arbitro.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
    
    @Override
    public String toString() {
        return "Arbitro{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", email='" + email + '\'' +
                ", telefono='" + telefono + '\'' +
                ", escalafon='" + escalafon + '\'' +
                ", especialidad='" + especialidad + '\'' +
                '}';
    }
}