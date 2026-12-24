package com.cinesparkai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.content.*;
import android.net.Uri;

public class MainActivity extends Activity {

    EditText idea;
    TextView output;
    Spinner style, duration;

    @Override
    public void onCreate(Bundle saved) {
        super.onCreate(saved);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(30,40,30,30);
        layout.setBackgroundColor(Color.rgb(18,18,32));

        TextView title = new TextView(this);
        title.setText("🎬 CineSpark AI");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        layout.addView(title);

        idea = new EditText(this);
        idea.setHint("Enter your video idea");
        idea.setTextColor(Color.WHITE);
        idea.setHintTextColor(Color.GRAY);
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
        layout.addView(output);

        Button copy = new Button(this);
        copy.setText("COPY PROMPT");
        layout.addView(copy);

        Button video = new Button(this);
        video.setText("CREATE VIDEO ONLINE");
        layout.addView(video);

        generate.setOnClickListener(v -> {
            output.setText("Create a "+duration.getSelectedItem()+
            " vertical 9:16 video in "+style.getSelectedItem()+
            " style. Idea: "+idea.getText()+
            ". Use expressive characters, natural movements, clear Sinhala dialogue, funny reactions and a surprising ending.");
        });

        copy.setOnClickListener(v -> {
            ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("Prompt",output.getText()));
            Toast.makeText(this,"Copied!",Toast.LENGTH_SHORT).show();
        });

        video.setOnClickListener(v ->
            startActivity(new Intent(Intent.ACTION_VIEW,
            Uri.parse("https://labs.google/fx/tools/flow"))));

        setContentView(layout);
    }
}
