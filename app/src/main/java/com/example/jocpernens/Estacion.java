package com.example.jocpernens;

/**
 * Las 4 estaciones del juego con todo lo que cambia en cada una.
 * Antes cada pantalla tenia su propio if PRIMAVERA / ESTIU / TARDOR / else,
 * ahora todo esta aqui y las pantallas solo leen los datos.
 * En el UML es el enum TipusEstacio.
 */
public enum Estacion {

    PRIMAVERA(R.color.estacion_primavera, R.color.fondo_primavera, R.drawable.ic_primavera,
            R.string.primavera, R.raw.musica_primavera, "LA PRIMAVERA",
            R.drawable.foto_jardin, R.drawable.foto_flores, R.drawable.foto_paraguas,
            new String[]{"LA PRIMAVERA JA ÉS AQUÍ", "FLORS I PAPALLONES", "PLOU I FA SOL"},
            new int[]{R.raw.cancion_primavera_1, R.raw.cancion_primavera_2, R.raw.cancion_primavera_3}),

    ESTIU(R.color.estacion_verano, R.color.fondo_verano, R.drawable.ic_verano,
            R.string.estiu, R.raw.musica_estiu, "L'ESTIU",
            R.drawable.foto_playa, R.drawable.foto_hojas_verdes, R.drawable.foto_gafas,
            new String[]{"CANÇÓ DEL SOL", "A LA PLATJA", "GELATS I MAR"},
            new int[]{R.raw.cancion_estiu_1, R.raw.cancion_estiu_2, R.raw.cancion_estiu_3}),

    TARDOR(R.color.estacion_otono, R.color.fondo_otono, R.drawable.ic_otono,
            R.string.tardor, R.raw.musica_tardor, "LA TARDOR",
            R.drawable.foto_bosque, R.drawable.foto_hojas_marrones, R.drawable.foto_botas,
            new String[]{"LA CASTANYERA", "FULLES QUE CAUEN", "BOLETS AL BOSC"},
            new int[]{R.raw.cancion_tardor_1, R.raw.cancion_tardor_2, R.raw.cancion_tardor_3}),

    HIVERN(R.color.estacion_invierno, R.color.fondo_invierno, R.drawable.ic_invierno,
            R.string.hivern, R.raw.musica_hivern, "L'HIVERN",
            R.drawable.foto_montana, R.drawable.foto_nieve, R.drawable.foto_guantes,
            new String[]{"NEU, NEU", "FA FRED", "EL NINOT DE NEU"},
            new int[]{R.raw.cancion_hivern_1, R.raw.cancion_hivern_2, R.raw.cancion_hivern_3});

    // colores de la cabecera y del fondo
    final int color, fondo;
    // icono, nombre que se ve y musica de fondo
    final int icono, nombre, musica;
    // "LA PRIMAVERA", "L'ESTIU"... para los titulos y los errores
    final String articulo;
    // fotos del menu: paisaje (relaciona), arbol y motxilla
    final int fotoPaisaje, fotoArbol, fotoMochila;
    // las 3 canciones de la pantalla de cançons
    final String[] titulosCanciones;
    final int[] canciones;

    Estacion(int color, int fondo, int icono, int nombre, int musica, String articulo,
             int fotoPaisaje, int fotoArbol, int fotoMochila,
             String[] titulosCanciones, int[] canciones) {
        this.color = color;
        this.fondo = fondo;
        this.icono = icono;
        this.nombre = nombre;
        this.musica = musica;
        this.articulo = articulo;
        this.fotoPaisaje = fotoPaisaje;
        this.fotoArbol = fotoArbol;
        this.fotoMochila = fotoMochila;
        this.titulosCanciones = titulosCanciones;
        this.canciones = canciones;
    }
}
