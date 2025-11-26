package com.ccencho.cursos.model;

public class Curso {

    private String id;
    private String titulo;
    private String descripcion;
    private String userId;

    //  para Firebase
    public Curso() {
    }

    // Constructor
    public Curso(String id, String titulo, String descripcion, String userId) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.userId = userId;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(
            String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(
            String descripcion) {
        this.descripcion = descripcion;
    }

    public String getUserId() {
        return userId;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }
}
