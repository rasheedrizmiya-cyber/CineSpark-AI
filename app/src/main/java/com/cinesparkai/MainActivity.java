package com.cinesparkai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.widget.*;

public class MainActivity extends Activity {

    EditText idea;
    TextView output;
    Spinner style, duration;

    @Override
    public void onCreate(Bundle saved) {
        super.onCreate(saved);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 40, 30, 30);
        layout.setBackgroundColor(Color.rgb(18,18,32));
        scroll.addView(layout);

        TextView title = new TextView(this);
        title.setText("🎬 CineSpark AI");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        layout.addView(title);

        idea = new EditText(this);
        idea.setHint("Enter your video idea");
        idea.setTextColor(Color.WHITE);
        idea.setHintTextColor(Color.GRAY);
        idea.setSingleLine(false);
        idea.setMinLines(1);
        idea.setMaxLines(3);
        layout.addView(idea);

        style = new Spinner(this);
        style.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Sinhala Comedy","Chimpanzee Comedy","Islamic Reminder"}));
        layout.addView(style);

        duration = new Spinner(this);
        duration.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"7 seconds","10 seconds","15 seconds","30 seconds"}));
        layout.addView(duration);

        Button generate = new Button(this);
        generate.setText("GENERATE VIDEO PROMPT");
        layout.addView(generate);

        output = new TextView(this);
        output.setTextColor(Color.WHITE);
        output.setTextSize(15);
        output.setPadding(0, 20, 0, 20);
        layout.addView(output);

        Button copy = new Button(this);
        copy.setText("COPY PROMPT");
        layout.addView(copy);

        Button video = new Button(this);
        video.setText("CREATE VIDEO ONLINE");
        layout.addView(video);

        generate.setOnClickListener(v -> {
            String ideaText = idea.getText().toString().trim();
            if (ideaText.isEmpty()) {
                idea.setError("Enter your video idea first");
                idea.requestFocus();
                return;
            }

            String selectedDuration = duration.getSelectedItem().toString();
            int totalSeconds = Integer.parseInt(selectedDuration.split(" ")[0]);
            int clipCount = (totalSeconds + 9) / 10;
            StringBuilder prompt = new StringBuilder();
            prompt.append("Create a ").append(totalSeconds)
                    .append("-second vertical 9:16 video in ")
                    .append(style.getSelectedItem()).append(" style. Idea: ")
                    .append(ideaText).append(".\\n");
            prompt.append("IMPORTANT: The full finished video must be ")
                    .append(totalSeconds).append(" seconds. Google Flow generation is limited to clips of up to 10 seconds, so create ")
                    .append(clipCount).append(" separate clip prompt(s), each no longer than 10 seconds, then join them in order in a video editor.\\n");
            int remaining = totalSeconds;
            int start = 0;
            for (int i = 1; i <= clipCount; i++) {
                int clipLength = Math.min(10, remaining);
                prompt.append("CLIP ").append(i).append(" (")
                        .append(clipLength).append(" seconds, timeline ")
                        .append(start).append("-").append(start + clipLength)
                        .append(" seconds): Keep character appearance, clothing, location, lighting and story continuity consistent. Include clear Sinhala dialogue and timed actions.\\n");
                remaining -= clipLength;
                start += clipLength;
            }
            prompt.append("Make the transitions between clips seamless and end with a satisfying conclusion.");
            output.setText(prompt.toString());

            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(idea.getWindowToken(), 0);
            idea.clearFocus();
            scroll.post(() -> scroll.smoothScrollTo(0, generate.getBottom()));
        });

        copy.setOnClickListener(v -> {
            if (output.getText().length() == 0) {
                Toast.makeText(this, "Generate a prompt first", Toast.LENGTH_SHORT).show();
                return;
            }
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("Prompt", output.getText()));
            Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
        });

        video.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://labs.google/fx/tools/flow"))));

        setContentView(scroll);
    }
}
