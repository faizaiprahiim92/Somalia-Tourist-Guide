package com.somalia.touristguide.ui.gallery;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.ViewParent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;

public class ZoomableImageView extends AppCompatImageView {

    private static final float MIN_SCALE = 1f;
    private static final float MAX_SCALE = 4f;
    private static final float DOUBLE_TAP_SCALE = 2.5f;

    private final Matrix matrix = new Matrix();
    private final float[] values = new float[9];

    private ScaleGestureDetector scaleDetector;
    private GestureDetector gestureDetector;

    private float currentScale = MIN_SCALE;
    private float lastX;
    private float lastY;
    private int activePointerId = MotionEvent.INVALID_POINTER_ID;

    public ZoomableImageView(@NonNull Context context) {
        super(context);
        init();
    }

    public ZoomableImageView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ZoomableImageView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setScaleType(ScaleType.MATRIX);
        scaleDetector = new ScaleGestureDetector(getContext(),
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(@NonNull ScaleGestureDetector detector) {
                        float factor = detector.getScaleFactor();
                        float target = clamp(currentScale * factor);
                        factor = target / currentScale;
                        currentScale = target;
                        matrix.postScale(factor, factor,
                                detector.getFocusX(), detector.getFocusY());
                        constrain();
                        setImageMatrix(matrix);
                        return true;
                    }
                });
        gestureDetector = new GestureDetector(getContext(),
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDown(@NonNull MotionEvent event) {
                        return true;
                    }

                    @Override
                    public boolean onDoubleTap(@NonNull MotionEvent event) {
                        if (currentScale > MIN_SCALE + 0.01f) {
                            resetZoom();
                        } else {
                            zoomTo(DOUBLE_TAP_SCALE, event.getX(), event.getY());
                        }
                        return true;
                    }
                });
    }

    @Override
    public void setImageDrawable(@Nullable Drawable drawable) {
        super.setImageDrawable(drawable);
        post(this::updateBaseMatrix);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        updateBaseMatrix();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                lastX = event.getX();
                lastY = event.getY();
                activePointerId = event.getPointerId(0);
                setDisallowIntercept(currentScale > MIN_SCALE + 0.01f);
                return true;
            case MotionEvent.ACTION_POINTER_DOWN: {
                int index = event.getActionIndex();
                activePointerId = event.getPointerId(index);
                lastX = event.getX(index);
                lastY = event.getY(index);
                setDisallowIntercept(true);
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                int index = event.findPointerIndex(activePointerId);
                if (index < 0) return true;
                float x = event.getX(index);
                float y = event.getY(index);
                if (!scaleDetector.isInProgress()
                        && currentScale > MIN_SCALE + 0.01f) {
                    matrix.postTranslate(x - lastX, y - lastY);
                    constrain();
                    setImageMatrix(matrix);
                    setDisallowIntercept(true);
                }
                lastX = x;
                lastY = y;
                return true;
            }
            case MotionEvent.ACTION_POINTER_UP: {
                int index = event.getActionIndex();
                int pointerId = event.getPointerId(index);
                if (pointerId == activePointerId) {
                    int newIndex = index == 0 ? 1 : 0;
                    activePointerId = event.getPointerId(newIndex);
                    lastX = event.getX(newIndex);
                    lastY = event.getY(newIndex);
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                activePointerId = MotionEvent.INVALID_POINTER_ID;
                setDisallowIntercept(false);
                return true;
            default:
                return true;
        }
    }

    public void resetZoom() {
        updateBaseMatrix();
    }

    private void zoomTo(float targetScale, float focusX, float focusY) {
        float target = clamp(targetScale);
        float factor = target / currentScale;
        currentScale = target;
        matrix.postScale(factor, factor, focusX, focusY);
        constrain();
        setImageMatrix(matrix);
        setDisallowIntercept(true);
    }

    private void updateBaseMatrix() {
        Drawable drawable = getDrawable();
        int width = getWidth();
        int height = getHeight();
        if (drawable == null || width <= 0 || height <= 0) return;

        float drawableWidth = drawable.getIntrinsicWidth();
        float drawableHeight = drawable.getIntrinsicHeight();
        if (drawableWidth <= 0 || drawableHeight <= 0) return;

        float paddingLeft = getPaddingLeft();
        float paddingTop = getPaddingTop();
        float contentWidth = width - paddingLeft - getPaddingRight();
        float contentHeight = height - paddingTop - getPaddingBottom();
        if (contentWidth <= 0 || contentHeight <= 0) return;

        float scale = Math.min(contentWidth / drawableWidth,
                contentHeight / drawableHeight);
        float dx = paddingLeft + (contentWidth - drawableWidth * scale) / 2f;
        float dy = paddingTop + (contentHeight - drawableHeight * scale) / 2f;

        matrix.reset();
        matrix.postScale(scale, scale);
        matrix.postTranslate(dx, dy);
        currentScale = MIN_SCALE;
        setImageMatrix(matrix);
        setDisallowIntercept(false);
    }

    private void constrain() {
        Drawable drawable = getDrawable();
        if (drawable == null) return;

        matrix.getValues(values);
        float scale = values[Matrix.MSCALE_X];
        float drawableWidth = drawable.getIntrinsicWidth() * scale;
        float drawableHeight = drawable.getIntrinsicHeight() * scale;

        float paddingLeft = getPaddingLeft();
        float paddingTop = getPaddingTop();
        float contentWidth = getWidth() - paddingLeft - getPaddingRight();
        float contentHeight = getHeight() - paddingTop - getPaddingBottom();

        float transX = values[Matrix.MTRANS_X];
        float transY = values[Matrix.MTRANS_Y];

        float targetX;
        if (drawableWidth <= contentWidth) {
            targetX = paddingLeft + (contentWidth - drawableWidth) / 2f;
        } else {
            targetX = clamp(transX,
                    getWidth() - getPaddingRight() - drawableWidth,
                    paddingLeft);
        }

        float targetY;
        if (drawableHeight <= contentHeight) {
            targetY = paddingTop + (contentHeight - drawableHeight) / 2f;
        } else {
            targetY = clamp(transY,
                    getHeight() - getPaddingBottom() - drawableHeight,
                    paddingTop);
        }

        matrix.postTranslate(targetX - transX, targetY - transY);
    }

    private void setDisallowIntercept(boolean disallow) {
        ViewParent parent = getParent();
        if (parent != null) {
            parent.requestDisallowInterceptTouchEvent(disallow);
        }
    }

    private static float clamp(float value) {
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, value));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
