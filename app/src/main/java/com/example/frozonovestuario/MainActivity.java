package com.example.frozonovestuario;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

public class MainActivity extends AppCompatActivity {

    private ConstraintLayout avatarContainer;

    private ImageView imgBase, imgTraje, imgCasco;
    private Button btnTraje, btnCasco, btnReset;
    private ProgressBar pbTraje, pbCasco;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        avatarContainer = findViewById(R.id.avatarContainer);
        imgBase  = findViewById(R.id.imgBase);
        imgTraje = findViewById(R.id.imgTraje);
        imgCasco = findViewById(R.id.imgCasco);
        btnTraje = findViewById(R.id.btnTraje);
        btnCasco = findViewById(R.id.btnCasco);
        btnReset = findViewById(R.id.btnReset);
        pbTraje  = findViewById(R.id.pbTraje);
        pbCasco  = findViewById(R.id.pbCasco);

        imgBase.setZ(0f);
        imgTraje.setZ(1f);
        imgCasco.setZ(2f);

        tweak(imgTraje,  0.000f, 0.000f, 1.000f);
        tweak(imgCasco,  0.000f, 0.000f, 1.000f);

        setupItem(btnTraje, pbTraje, imgTraje);
        setupItem(btnCasco, pbCasco, imgCasco);

        btnReset.setOnClickListener(v -> {
            imgTraje.setVisibility(View.GONE);
            imgCasco.setVisibility(View.GONE);
            btnTraje.setText("Descargar");
            btnCasco.setText("Descargar");
            tweak(imgTraje,  0.000f, 0.000f, 1.000f);
            tweak(imgCasco,  0.000f, 0.000f, 1.000f);
        });
    }

    private void tweak(final View v, final float dxPercent, final float dyPercent, final float scale) {
        avatarContainer.post(() -> {
            float w = avatarContainer.getWidth();
            float h = avatarContainer.getHeight();
            v.setTranslationX(dxPercent * w);
            v.setTranslationY(dyPercent * h);
            v.setScaleX(scale);
            v.setScaleY(scale);
        });
    }

    private void setupItem(Button button, ProgressBar progress, ImageView layer) {
        button.setOnClickListener(v -> {
            if (layer.getVisibility() == View.VISIBLE && "Quitar".contentEquals(button.getText())) {
                layer.setVisibility(View.GONE);
                button.setText("Descargar");
                return;
            }
            button.setEnabled(false);
            progress.setVisibility(View.VISIBLE);
            button.setText("Descargando...");
            new CountDownTimer(900, 50) {
                @Override public void onTick(long millisUntilFinished) { }
                @Override public void onFinish() {
                    progress.setVisibility(View.GONE);
                    button.setEnabled(true);
                    layer.setVisibility(View.VISIBLE);
                    button.setText("Quitar");
                }
            }.start();
        });
    }

    private Drawable transparentize(int resId) {
        Bitmap src = BitmapFactory.decodeResource(getResources(), resId)
                .copy(Bitmap.Config.ARGB_8888, true);
        int w = src.getWidth(), h = src.getHeight();
        int[] px = new int[w*h];
        src.getPixels(px, 0, w, 0, 0, w, h);

        for (int i = 0; i < px.length; i++) {
            int c = px[i];
            int a = (c >>> 24) & 0xff;
            int r = (c >>> 16) & 0xff;
            int g = (c >>> 8) & 0xff;
            int b = (c) & 0xff;

            boolean nearWhite = (r > 230 && g > 230 && b > 230);
            boolean checker   = (r > 205 && r < 235) && (g > 205 && g < 235) && (b > 205 && b < 235);
            if (a > 0 && (nearWhite || checker)) {
                px[i] = 0x00FFFFFF;
            }
        }
        src.setPixels(px, 0, w, 0, 0, w, h);
        return new BitmapDrawable(getResources(), src);
    }
}
