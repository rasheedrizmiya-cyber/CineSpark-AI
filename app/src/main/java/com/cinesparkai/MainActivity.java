package com.cinesparkai;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private EditText prompt;
    private Spinner duration;
    private TextView creditsText, statusText;
    private SharedPreferences prefs;
    private static final int DAILY_CREDITS = 5;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("cinespark", MODE_PRIVATE);
        refreshDailyCredits();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(28, 34, 28, 30);
        page.setBackgroundColor(Color.rgb(13, 17, 32));
        scroll.addView(page);

        TextView brand = new TextView(this);
        brand.setText("CINESPARK AI");
        brand.setTextColor(Color.WHITE);
        brand.setTextSize(27);
        brand.setTypeface(null, Typeface.BOLD);
        page.addView(brand);

        TextView subtitle = new TextView(this);
        subtitle.setText("One prompt. One complete video.");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(14);
        subtitle.setPadding(0, 5, 0, 22);
        page.addView(subtitle);

        creditsText = new TextView(this);
        creditsText.setTextColor(Color.rgb(120, 230, 190));
        creditsText.setTextSize(17);
        creditsText.setTypeface(null, Typeface.BOLD);
        creditsText.setPadding(0, 12, 0, 18);
        page.addView(creditsText);
        updateCreditsLabel();

        label(page, "YOUR VIDEO PROMPT");
        prompt = new EditText(this);
        prompt.setHint("Describe the complete video you want...");
        prompt.setHintTextColor(Color.GRAY);
        prompt.setTextColor(Color.WHITE);
        prompt.setTextSize(16);
        prompt.setGravity(Gravity.TOP);
        prompt.setMinLines(5);
        prompt.setPadding(16, 14, 16, 14);
        prompt.setBackgroundColor(Color.rgb(31, 38, 59));
        page.addView(prompt, new LinearLayout.LayoutParams(-1, -2));

        label(page, "VIDEO DURATION");
        duration = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"15 seconds", "30 seconds"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        duration.setAdapter(adapter);
        page.addView(duration);

        Button generate = new Button(this);
        generate.setText("GENERATE VIDEO");
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-1, -2);
        gp.setMargins(0, 24, 0, 12);
        page.addView(generate, gp);

        statusText = new TextView(this);
        statusText.setText("Video engine setup required");
        statusText.setTextColor(Color.rgb(255, 205, 120));
        statusText.setTextSize(14);
        statusText.setPadding(0, 8, 0, 8);
        page.addView(statusText);

        TextView note = new TextView(this);
        note.setText("Daily allowance: 5 generations. One credit is used only when a video is successfully generated. Your selected duration does not change the credit cost.");
        note.setTextColor(Color.LTGRAY);
        note.setTextSize(13);
        note.setPadding(0, 18, 0, 0);
        page.addView(note);

        generate.setOnClickListener(v -> {
            if (prompt.getText().toString().trim().isEmpty()) {
                prompt.setError("Enter a video prompt");
                return;
            }
            InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(prompt.getWindowToken(), 0);
            statusText.setText("The video-generation service is not connected yet. No credit has been used.");
            Toast.makeText(this, "Backend connection is still required.", Toast.LENGTH_LONG).show();
        });

        setContentView(scroll);
    }

    private void refreshDailyCredits() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String savedDay = prefs.getString("credit_day", "");
        if (!today.equals(savedDay)) {
            prefs.edit().putString("credit_day", today)
                    .putInt("credits_left", DAILY_CREDITS).apply();
        }
    }

    private void updateCreditsLabel() {
        creditsText.setText("✦  " + prefs.getInt("credits_left", DAILY_CREDITS) + " / 5 DAILY CREDITS");
    }

    private void label(LinearLayout parent, String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(Color.WHITE);
        t.setTextSize(13);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, 18, 0, 8);
        parent.addView(t);
    }
}