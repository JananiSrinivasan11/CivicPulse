package com.example.cp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    //"Connect. Complain. Change."
    private TextView animatedText;
    private String[] texts = {"CIVIC PULSE", "Your Voice. Our Action."};
    private int textIndex = 0;     // Tracks which text in array
    private int charIndex = 0;     // Tracks character in current text
    private long delay = 100;      // Delay per character
    private Handler handler = new Handler();

    private Runnable characterAdder = new Runnable() {
        @Override
        public void run() {
            String currentText = texts[textIndex];

            if (charIndex <= currentText.length()) {
                animatedText.setText(currentText.substring(0, charIndex));
                animatedText.setAlpha(0f);
                animatedText.animate().alpha(1f).setDuration(200).start();
                charIndex++;
                handler.postDelayed(this, delay);
            } else {
                // Finished current text animation
                textIndex++;
                if (textIndex < texts.length) {
                    // Animate next text after delay
                    charIndex = 0;
                    handler.postDelayed(this, 1000);
                } else {
                    // All texts animated, move to next activity
                    handler.postDelayed(() -> {
                        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                        startActivity(intent);
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                        finish();
                    }, 1000);
                }
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        animatedText = findViewById(R.id.animatedText);
        handler.postDelayed(characterAdder, delay);
    }
}
