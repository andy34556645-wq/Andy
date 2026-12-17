package com.ejemplo.tomate;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;

final class TomateView extends View {
    private final TomateEngine engine = new TomateEngine();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private boolean talking;
    private long started = SystemClock.uptimeMillis();

    TomateView(Context context) {
        super(context);
    }

    void setTalking(boolean value) {
        talking = value;
        invalidate();
    }

    void release() {
        engine.close();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float s = getWidth() / 100f;
        canvas.save();
        canvas.scale(s, s);
        float[] f = engine.frame((SystemClock.uptimeMillis() - started) / 1000f, talking);
        canvas.rotate(f[2], 50, 52);

        paint.setColor(Color.rgb(38, 112, 52));
        Path leaves = new Path();
        leaves.moveTo(50, 21);
        leaves.cubicTo(32, 4, 27, 21, 43, 29);
        leaves.cubicTo(25, 27, 32, 43, 48, 34);
        leaves.cubicTo(55, 17, 69, 13, 61, 29);
        leaves.cubicTo(77, 18, 77, 34, 55, 39);
        leaves.close();
        canvas.drawPath(leaves, paint);

        paint.setColor(Color.rgb(226, 44, 49));
        oval.set(13, 22, 87, 94);
        canvas.drawOval(oval, paint);
        paint.setColor(0x33FFFFFF);
        oval.set(22, 31, 39, 61);
        canvas.drawOval(oval, paint);

        float eye = Math.max(.12f, f[0]);
        for (int x : new int[]{37, 63}) {
            canvas.save();
            canvas.scale(1, eye, x, 54);
            paint.setColor(Color.WHITE);
            oval.set(x - 9, 45, x + 9, 64);
            canvas.drawOval(oval, paint);
            paint.setColor(Color.rgb(38, 25, 24));
            oval.set(x - 3 + f[3], 50, x + 4 + f[3], 59);
            canvas.drawOval(oval, paint);
            canvas.restore();
        }

        paint.setColor(Color.rgb(92, 12, 21));
        if (f[1] > .08f) {
            oval.set(43, 68, 57, 68 + 5 + f[1] * 11);
            canvas.drawOval(oval, paint);
        } else {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.5f);
            canvas.drawArc(42, 66, 58, 80, 15, 150, false, paint);
            paint.setStyle(Paint.Style.FILL);
        }
        canvas.restore();
        postInvalidateDelayed(33);
    }
}
