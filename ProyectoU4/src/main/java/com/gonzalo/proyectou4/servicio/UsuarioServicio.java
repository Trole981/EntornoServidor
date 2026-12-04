package com.gonzalo.proyectou4.servicio;

import com.gonzalo.proyectou4.models.Usuario;
import com.gonzalo.proyectou4.repositorio.ApuestaRepositorio;
import com.gonzalo.proyectou4.repositorio.LogroRepositorio;
import com.gonzalo.proyectou4.repositorio.UsuarioRepositorio;
import jakarta.transaction.Transactional;

public class UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final ApuestaRepositorio apuestaRepositorio;
    private final LogroRepositorio logroRepositorio;

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio, ApuestaRepositorio apuestaRepositorio, LogroRepositorio logroRepositorio){
        this.usuarioRepositorio=usuarioRepositorio;
        this.apuestaRepositorio=apuestaRepositorio;
        this.logroRepositorio=logroRepositorio;
    }

   /* @Transactional
    public Usuario crearUsuario(){

    }*/

}
