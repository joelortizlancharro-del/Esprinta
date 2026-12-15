package com.example.jocpernens;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;

// zona donde se dibuja con el dedo, como un paint sencillo
public class Pizarra extends View {

    // de cada trazo guardamos el camino, el color y el grosor
    ArrayList<Path> trazos = new ArrayList<>();
    ArrayList<Integer> colores = new ArrayList<>();
    ArrayList<Float> grosores = new ArrayList<>();
    int colorActual = Color.parseColor("#1E2A3A");
    float grosorActual = 14;
    boolean goma = false;
    // que se dibuja: PINCEL, LINEA, CIRCULO o CUADRADO
    String forma = "PINCEL";
    float inicioX, inicioY;
    Paint pincel = new Paint();

    // constructor para crearla desde codigo
    public Pizarra(Context context) {
        super(context);
        pincel.setStyle(Paint.Style.STROKE);
        pincel.setStrokeCap(Paint.Cap.ROUND);
        pincel.setStrokeJoin(Paint.Join.ROUND);
        pincel.setAntiAlias(true);
    }

    // color del pincel, tambien quita la goma
    public void setColor(int color) {
        colorActual = color;
        goma = false;
    }

    // grueso de la linea
    public void setGrosor(float grosor) {
        grosorActual = grosor;
    }

    // PINCEL, LINEA, CIRCULO o CUADRADO
    public void setForma(String f) {
        forma = f;
    }

    // la goma pinta de blanco, que es el fondo
    public void setGoma() {
        goma = true;
    }

    // quita el ultimo trazo
    public void deshacer() {
        if (!trazos.isEmpty()) {
            int ultimo = trazos.size() - 1;
            trazos.remove(ultimo);
            colores.remove(ultimo);
            grosores.remove(ultimo);
            invalidate();
        }
    }

    // deja la pizarra en blanco
    public void borrarTodo() {
        trazos.clear();
        colores.clear();
        grosores.clear();
        invalidate();
    }

    // para no guardar un dibujo vacio
    public boolean estaVacia() {
        return trazos.isEmpty();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            // cada vez que se pone el dedo empieza un trazo nuevo
            Path trazo = new Path();
            trazo.moveTo(x, y);
            trazo.lineTo(x + 0.1f, y); // asi un toque tambien deja un punto
            inicioX = x;
            inicioY = y;
            trazos.add(trazo);
            if (goma) {
                colores.add(Color.WHITE);
                grosores.add(grosorActual * 2);
            } else {
                colores.add(colorActual);
                grosores.add(grosorActual);
            }
        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
            Path trazo = trazos.get(trazos.size() - 1);
            if (forma.equals("PINCEL") || goma) {
                trazo.lineTo(x, y);
            } else {
                // las formas se vuelven a hacer desde el punto inicial hasta el dedo
                trazo.reset();
                if (forma.equals("LINEA")) {
                    trazo.moveTo(inicioX, inicioY);
                    trazo.lineTo(x, y);
                } else if (forma.equals("CIRCULO")) {
                    float radio = (float) Math.hypot(x - inicioX, y - inicioY);
                    trazo.addCircle(inicioX, inicioY, radio, Path.Direction.CW);
                } else {
                    trazo.addRect(Math.min(inicioX, x), Math.min(inicioY, y),
                            Math.max(inicioX, x), Math.max(inicioY, y), Path.Direction.CW);
                }
            }
        }
        invalidate();
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (int i = 0; i < trazos.size(); i++) {
            pincel.setColor(colores.get(i));
            pincel.setStrokeWidth(grosores.get(i));
            canvas.drawPath(trazos.get(i), pincel);
        }
    }
}
