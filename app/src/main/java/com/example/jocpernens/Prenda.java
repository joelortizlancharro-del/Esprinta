package com.example.jocpernens;

/**
 * Una prenda del armario de VESTEIX: su foto, su nombre, la parte del cuerpo
 * donde va y las estaciones en las que se lleva.
 * Antes eran arrays separados (fotos, nombres, zonas, estaciones) que tenian que ir
 * en el mismo orden, y si se cambiaba uno y los otros no la ropa iba al sitio equivocado.
 * En el UML es la clase Peca.
 */
public class Prenda {

    final int foto;
    final int nombre;
    final ZonaCuerpo zona;
    // ej: "PRIMAVERA TARDOR"
    final String estaciones;

    // foto, nombre (string), zona donde va y estaciones en las que se lleva
    public Prenda(int foto, int nombre, ZonaCuerpo zona, String estaciones) {
        this.foto = foto;
        this.nombre = nombre;
        this.zona = zona;
        this.estaciones = estaciones;
    }

    // true si esta prenda se puede poner en esa zona
    public boolean vaEn(ZonaCuerpo z) {
        return zona == z;
    }

    // true si esta prenda es de esa estacion
    public boolean esDe(Estacion e) {
        return estaciones.contains(e.name());
    }
}
