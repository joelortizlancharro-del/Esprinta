package com.example.jocpernens;

/**
 * Una prenda del armario de VESTEIX: su foto y la parte del cuerpo donde va.
 * Antes eran dos arrays separados (fotos y zonas) que tenian que ir en el mismo
 * orden, y si se cambiaba uno y el otro no la ropa iba al sitio equivocado.
 * En el UML es la clase Peca.
 */
public class Prenda {

    final int foto;
    final ZonaCuerpo zona;

    // foto de la prenda y zona donde va
    public Prenda(int foto, ZonaCuerpo zona) {
        this.foto = foto;
        this.zona = zona;
    }

    // true si esta prenda se puede poner en esa zona
    public boolean vaEn(ZonaCuerpo z) {
        return zona == z;
    }
}
