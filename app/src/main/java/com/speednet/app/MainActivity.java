package com.speednet.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;

public class MainActivity extends Activity {
    private final int navy = Color.rgb(10, 22, 48);
    private final int gold = Color.rgb(220, 174, 75);
    private LinearLayout list;
    private EditText nameInput;
    private SharedPreferences prefs;
    private JSONArray subscribers;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        prefs = getSharedPreferences("speednet_local", MODE_PRIVATE);
        try { subscribers = new JSONArray(prefs.getString("subscribers", "[]")); }
        catch (JSONException e) { subscribers = new JSONArray(); }
        buildScreen();
        renderSubscribers();
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL); t.setPadding(18, 12, 18, 12);
        return t;
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(18, 18, 18, 24);
        root.setBackgroundColor(navy); root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView title = text("Speed Net", 28, gold); title.setTypeface(null, Typeface.BOLD);
        root.addView(title);
        root.addView(text("إدارة المشتركين — بيانات محلية على الجهاز", 15, Color.WHITE));
        nameInput = new EditText(this);
        nameInput.setSingleLine(true); nameInput.setHint("اسم المشترك");
        nameInput.setTextColor(Color.WHITE); nameInput.setHintTextColor(0xFFB7C1D1);
        nameInput.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));
        root.addView(nameInput, new LinearLayout.LayoutParams(-1, -2));
        Button add = new Button(this); add.setText("إضافة مشترك"); add.setTextColor(navy);
        add.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));
        root.addView(add);
        add.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (name.isEmpty()) { nameInput.setError("اكتب اسم المشترك"); return; }
            subscribers.put(name);
            prefs.edit().putString("subscribers", subscribers.toString()).apply();
            nameInput.setText(""); renderSubscribers();
        });
        root.addView(text("قائمة المشتركين", 20, gold));
        list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);
        scroll.addView(root); setContentView(scroll);
    }

    private void renderSubscribers() {
        if (list == null) return;
        list.removeAllViews();
        if (subscribers.length() == 0) {
            list.addView(text("لا يوجد مشتركين بعد", 15, Color.LTGRAY));
            return;
        }
        for (int i = 0; i < subscribers.length(); i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL); row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(text(subscribers.optString(i), 16, Color.WHITE),
                new LinearLayout.LayoutParams(0, -2, 1));
            Button delete = new Button(this); delete.setText("حذف");
            delete.setOnClickListener(v -> {
                JSONArray updated = new JSONArray();
                for (int j=0; j<subscribers.length(); j++) if (j != index) updated.put(subscribers.opt(j));
                subscribers = updated;
                prefs.edit().putString("subscribers", subscribers.toString()).apply();
                renderSubscribers();
            });
            row.addView(delete); list.addView(row);
            View divider = new View(this); divider.setBackgroundColor(0xFF34425B);
            list.addView(divider, new LinearLayout.LayoutParams(-1, 1));
        }
    }
}
