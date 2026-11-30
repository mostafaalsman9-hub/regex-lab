package com.mano.regexlab;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.*;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.regex.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#06141F"), CARD = Color.parseColor("#0E2A3F"), CY = Color.parseColor("#22D3EE"), TXT = Color.parseColor("#E6F7FF"), SUB = Color.parseColor("#7FA8BF");
    EditText pat, txt, rep; TextView out, info; boolean fi = true, fm, fs; LinearLayout flagRow;
    static final String[][] PRESETS = {
        {"📧 إيميل", "[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+"}, {"📱 موبايل مصري", "01[0125][0-9]{8}"}, {"🔗 رابط", "https?://[^\\s]+"},
        {"📅 تاريخ", "\\d{4}[-/]\\d{1,2}[-/]\\d{1,2}"}, {"🔢 أرقام", "-?\\d+(\\.\\d+)?"}, {"#️⃣ هاشتاج", "#[\\p{L}\\d_]+"},
        {"🕒 وقت", "([01]?\\d|2[0-3]):[0-5]\\d"}, {"🌐 IP", "\\b(\\d{1,3}\\.){3}\\d{1,3}\\b"}, {"🔤 كلمات عربية", "[\\u0600-\\u06FF]+"}, {"🎨 لون hex", "#[0-9a-fA-F]{6}\\b"}};

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    EditText input(String hint, int lines, boolean mono) {
        EditText e = new EditText(this); e.setHint(hint); e.setTextColor(TXT); e.setHintTextColor(SUB); e.setTextSize(15); if (mono) e.setTypeface(Typeface.MONOSPACE);
        e.setBackground(bg(Color.parseColor("#09202F"), 12)); e.setPadding(dp(12), dp(10), dp(12), dp(10)); e.setGravity(Gravity.START | Gravity.TOP);
        e.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); e.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        if (lines > 1) e.setMinLines(lines); else e.setSingleLine(true); return e;
    }

    static class Safe implements CharSequence {
        final CharSequence s; final long dead;
        Safe(CharSequence s, long ms) { this.s = s; dead = System.currentTimeMillis() + ms; }
        public char charAt(int i) { if (System.currentTimeMillis() > dead) throw new RuntimeException("timeout"); return s.charAt(i); }
        public int length() { return s.length(); }
        public CharSequence subSequence(int a, int b) { return new Safe(s.subSequence(a, b), 1500); }
        public String toString() { return s.toString(); }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🧪 مختبر الأنماط", 28, CY, true));
        c.addView(tv("جرّب Regex على نصك وشوف النتيجة فوراً", 14, SUB, false));
        HorizontalScrollView hs = new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false); LinearLayout pr = new LinearLayout(this); hs.addView(pr);
        for (String[] p : PRESETS) {
            TextView t = tv(p[0], 13, TXT, true); t.setSingleLine(true); t.setPadding(dp(12), dp(7), dp(12), dp(7)); t.setBackground(bg(CARD, 16));
            LinearLayout.LayoutParams lpp = new LinearLayout.LayoutParams(-2, -2); lpp.setMarginEnd(dp(8)); t.setOnClickListener(v -> { pat.setText(p[1]); run(); }); pr.addView(t, lpp);
        }
        c.addView(hs, lp(14));
        pat = input("النمط، مثال: \\d+", 1, true); c.addView(pat, lp(12));
        flagRow = new LinearLayout(this); c.addView(flagRow, lp(8)); drawFlags();
        txt = input("النص الذي تختبر عليه", 5, false); c.addView(txt, lp(8));
        rep = input("استبدال (اختياري، مثال: [$0])", 1, true); c.addView(rep, lp(8));
        info = tv("", 15, CY, true); c.addView(info, lp(12));
        out = tv("", 16, TXT, false); out.setPadding(dp(14), dp(14), dp(14), dp(14)); out.setBackground(bg(CARD, 16)); out.setTextIsSelectable(true); c.addView(out, lp(8));
        TextWatcher w = new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int d) {} public void onTextChanged(CharSequence s, int a, int b, int d) {} public void afterTextChanged(Editable e) { run(); } };
        pat.addTextChangedListener(w); txt.addTextChangedListener(w); rep.addTextChangedListener(w);
        setContentView(sv); run();
    }

    void drawFlags() {
        flagRow.removeAllViews(); String[] n = {"i تجاهل الحالة", "m أسطر", "s نقطة=سطر"}; boolean[] on = {fi, fm, fs};
        for (int i = 0; i < 3; i++) {
            final int k = i; TextView t = tv(n[i], 12, on[i] ? Color.BLACK : TXT, true); t.setSingleLine(true); t.setPadding(dp(10), dp(6), dp(10), dp(6)); t.setBackground(bg(on[i] ? CY : CARD, 14));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(8));
            t.setOnClickListener(v -> { if (k == 0) fi = !fi; else if (k == 1) fm = !fm; else fs = !fs; drawFlags(); run(); }); flagRow.addView(t, p);
        }
    }

    void run() {
        String p = pat.getText().toString(), s = txt.getText().toString();
        if (p.isEmpty()) { info.setText("اكتب نمطاً أو اختر واحداً جاهزاً ☝️"); info.setTextColor(SUB); out.setText(""); return; }
        if (s.length() > 20000) s = s.substring(0, 20000);
        try {
            int f = (fi ? Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE : 0) | (fm ? Pattern.MULTILINE : 0) | (fs ? Pattern.DOTALL : 0);
            Matcher m = Pattern.compile(p, f).matcher(new Safe(s, 1500));
            SpannableStringBuilder sb = new SpannableStringBuilder(s); int n = 0; StringBuilder groups = new StringBuilder();
            while (m.find()) {
                n++; if (m.end() > m.start()) { sb.setSpan(new BackgroundColorSpan(Color.parseColor("#0891B2")), m.start(), m.end(), 0); sb.setSpan(new ForegroundColorSpan(Color.WHITE), m.start(), m.end(), 0); }
                if (n <= 8) { groups.append("\n#").append(n).append(": ").append(m.group()); for (int g = 1; g <= m.groupCount(); g++) groups.append("\n    ").append("(").append(g).append(") ").append(m.group(g)); }
                if (m.end() == m.start()) { if (m.end() >= s.length()) break; m.region(m.end() + 1, s.length()); }
                if (n >= 1000) break;
            }
            info.setTextColor(n > 0 ? CY : SUB); info.setText(n > 0 ? "✅ " + n + " نتيجة" : "لا توجد نتائج");
            sb.append(groups.length() > 0 ? "\n\n— النتائج —" + groups : "");
            String r = rep.getText().toString();
            if (!r.isEmpty() && n > 0) { try { sb.append("\n\n— بعد الاستبدال —\n").append(Pattern.compile(p, f).matcher(s).replaceAll(r)); } catch (Exception e) { sb.append("\n\nخطأ في الاستبدال"); } }
            out.setText(sb);
        } catch (PatternSyntaxException e) { info.setTextColor(Color.parseColor("#F87171")); info.setText("⚠️ النمط غير صحيح: " + e.getDescription()); out.setText(s);
        } catch (RuntimeException e) { info.setTextColor(Color.parseColor("#F87171")); info.setText("⏱️ النمط بطيء جداً (تم إيقافه)"); out.setText(s); }
    }
}
