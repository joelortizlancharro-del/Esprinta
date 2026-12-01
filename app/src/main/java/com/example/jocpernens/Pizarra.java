package com.example.jocpernens;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;

// zona donde se dibuja con el dedo
public class Pizarra extends View {

    ArrayList<Path> trazos = new ArrayList<>();
    ArrayList<Integer> colores = new ArrayList<>();
    int colorActual = Color.parseColor("#1E2A3A");
    Paint pincel = new Paint();

    public Pizarra(Context context) {
        super(context);
        pincel.setStyle(Paint.Style.STROKE);
        pincel.setStrokeWidth(14);
        pincel.setStrokeCap(Paint.Cap.ROUND);
        pincel.setStrokeJoin(Paint.Join.ROUND);
        pincel.setAntiAlias(true);
    }

    public void setColor(int color) {
        colorActual = color;
    }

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
            trazos.add(trazo);
            colores.add(colorActual);
        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
            trazos.get(trazos.size() - 1).lineTo(x, y);
        }
        invalidate();
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (int i = 0; i < trazos.size(); i++) {
            pincel.setColor(colores.get(i));
            canvas.drawPath(trazos.get(i), pincel);
        }
    }
}
