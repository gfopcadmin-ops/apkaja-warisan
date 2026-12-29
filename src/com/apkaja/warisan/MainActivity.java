package com.apkaja.warisan;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Kalkulator Warisan (Faraidh) - APK Aja (com.apkaja.warisan)
 * Ahli waris: suami / istri, ayah, ibu, anak laki-laki, anak perempuan.
 * Menangani ashabul furud, asabah, umariyatain, aul, dan radd dengan pecahan eksak.
 * Tanpa iklan, tanpa izin, offline.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF0E1A14;
    private static final int CARD = 0xFF182B20;
    private static final int ACCENT = 0xFFE0B84C;
    private static final int TEXT = 0xFFF5F3E7;
    private static final int MUTED = 0xFF9DB0A3;
    private static final int DARK = 0xFF1C1606;

    private final DecimalFormat f0 = df("#,##0");
    private final DecimalFormat f2 = df("#,##0.00");

    private SharedPreferences prefs;
    private boolean suami = false, istri = false, ayah = false, ibu = false;
    private TextView cSuami, cIstri, cAyah, cIbu, tvBig, tvDetail;
    private EditText inHarta, inSons, inDaughters;

    private static class Frac {
        long n, d;
        Frac(long n, long d) {
            if (d < 0) { n = -n; d = -d; }
            long g = gcd(Math.abs(n), d);
            this.n = n / g;
            this.d = d / g;
        }
        static long gcd(long a, long b) { while (b != 0) { long t = a % b; a = b; b = t; } return a == 0 ? 1 : a; }
        Frac add(Frac o) { return new Frac(n * o.d + o.n * d, d * o.d); }
        Frac sub(Frac o) { return new Frac(n * o.d - o.n * d, d * o.d); }
        Frac mul(Frac o) { return new Frac(n * o.n, d * o.d); }
        Frac div(Frac o) { return new Frac(n * o.d, d * o.n); }
        double val() { return (double) n / (double) d; }
        Frac norm() { return new Frac(n, d); }
    }

    private static DecimalFormat df(String pattern) {
        DecimalFormatSymbols s = new DecimalFormatSymbols(new Locale("id", "ID"));
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        return new DecimalFormat(pattern, s);
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable round(int fill, int stroke, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(r));
        if (stroke != 0) g.setStroke(dp(1.2f), stroke);
        return g;
    }

    private TextView label(String s, int color, float size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private TextView chip(String s) {
        TextView t = label(s, TEXT, 14, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(4), dp(12), dp(4), dp(12));
        t.setClickable(true);
        return t;
    }

    private EditText num(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setTextColor(TEXT);
        e.setHintTextColor(0xFF6E8A77);
        e.setTextSize(17);
        e.setGravity(Gravity.CENTER);
        e.setSingleLine(true);
        e.setBackground(round(0xFF10241A, 0x55E0B84C, 12));
        e.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50)));
        return e;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("warisan", MODE_PRIVATE);
        suami = prefs.getBoolean("suami", false);
        istri = prefs.getBoolean("istri", false);
        ayah = prefs.getBoolean("ayah", false);
        ibu = prefs.getBoolean("ibu", false);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        sv.addView(root);

        root.addView(label("Kalkulator Warisan", ACCENT, 23, true));
        root.addView(label("Faraidh: suami/istri, ayah, ibu, anak \u2022 aul & radd \u2022 pecahan eksak", MUTED, 12, false));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(CARD, 0, 22));
        card.setPadding(dp(16), dp(16), dp(16), dp(18));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(18);
        root.addView(card, clp);

        card.addView(label("Total harta warisan (Rp)", TEXT, 14, true));
        inHarta = num("Contoh: 240000000", prefs.getString("harta", ""));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(8);
        card.addView(inHarta, hlp);

        TextView l2 = label("Ahli waris yang ada (pilih yang meninggal meninggalkan)", TEXT, 14, true);
        LinearLayout.LayoutParams l2lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        l2lp.topMargin = dp(16);
        card.addView(l2, l2lp);

        LinearLayout r1 = new LinearLayout(this);
        r1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r1lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r1lp.topMargin = dp(8);
        card.addView(r1, r1lp);
        cSuami = chip("Suami");
        cIstri = chip("Istri");
        r1.addView(cSuami, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        r1.addView(cIstri, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        LinearLayout r2 = new LinearLayout(this);
        r2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2lp.topMargin = dp(8);
        card.addView(r2, r2lp);
        cAyah = chip("Ayah");
        cIbu = chip("Ibu");
        LinearLayout.LayoutParams lpl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lpl.rightMargin = dp(3);
        r2.addView(cAyah, lpl);
        LinearLayout.LayoutParams lpr = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lpr.leftMargin = dp(3);
        r2.addView(cIbu, lpr);

        cSuami.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { suami = !suami; if (suami) istri = false; paint(); } });
        cIstri.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { istri = !istri; if (istri) suami = false; paint(); } });
        cAyah.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { ayah = !ayah; paint(); } });
        cIbu.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { ibu = !ibu; paint(); } });

        TextView l3 = label("Jumlah anak (isi 0 bila tidak ada)", TEXT, 14, true);
        LinearLayout.LayoutParams l3lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        l3lp.topMargin = dp(16);
        card.addView(l3, l3lp);

        LinearLayout r3 = new LinearLayout(this);
        r3.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r3lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r3lp.topMargin = dp(8);
        card.addView(r3, r3lp);
        LinearLayout colA = new LinearLayout(this);
        colA.setOrientation(LinearLayout.VERTICAL);
        LinearLayout colB = new LinearLayout(this);
        colB.setOrientation(LinearLayout.VERTICAL);
        colA.addView(label("Anak laki-laki", MUTED, 12, false));
        colB.addView(label("Anak perempuan", MUTED, 12, false));
        inSons = num("0", prefs.getString("sons", "0"));
        inDaughters = num("0", prefs.getString("daughters", "0"));
        LinearLayout.LayoutParams n1lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        n1lp.topMargin = dp(6);
        colA.addView(inSons, n1lp);
        colB.addView(inDaughters, n1lp);
        LinearLayout.LayoutParams calp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        calp.rightMargin = dp(4);
        r3.addView(colA, calp);
        LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        cblp.leftMargin = dp(4);
        r3.addView(colB, cblp);

        TextView btn = label("Hitung Pembagian Warisan", DARK, 17, true);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(round(ACCENT, 0, 16));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        blp.topMargin = dp(18);
        card.addView(btn, blp);
        btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { hitung(); } });

        LinearLayout res = new LinearLayout(this);
        res.setOrientation(LinearLayout.VERTICAL);
        res.setBackground(round(0xFF10241A, 0x55E0B84C, 22));
        res.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp2.topMargin = dp(16);
        root.addView(res, rlp2);
        res.addView(label("Hasil", ACCENT, 12, true));
        tvBig = label("\u2014", TEXT, 18, true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(4);
        res.addView(tvBig, tlp);
        tvDetail = label("Pilih ahli waris, isi harta, lalu tekan Hitung.", MUTED, 14, false);
        tvDetail.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams tdlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tdlp.topMargin = dp(10);
        res.addView(tvDetail, tdlp);

        LinearLayout note = new LinearLayout(this);
        note.setOrientation(LinearLayout.VERTICAL);
        note.setBackground(round(CARD, 0, 18));
        note.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = dp(14);
        root.addView(note, nlp);
        note.addView(label("Ketentuan yang dipakai", TEXT, 14, true));
        TextView n1 = label("\u2022 Suami: 1/4 bila ada anak, 1/2 bila tidak. Istri: 1/8 bila ada anak, 1/4 bila tidak.\n"
                + "\u2022 Ayah: 1/6 bila ada anak laki-laki; 1/6 + sisa (asabah) bila hanya ada anak perempuan; asabah penuh bila tidak ada anak.\n"
                + "\u2022 Ibu: 1/6 bila ada anak; 1/3 bila tidak ada anak; pada kasus umariyatain (hanya suami/istri + ayah + ibu) ibu mendapat 1/3 dari sisa setelah bagian pasangan.\n"
                + "\u2022 Anak: laki-laki dan perempuan berbagi sisa dengan rasio 2:1 (asabah). Anak perempuan tunggal tanpa saudara laki-laki: 1/2; dua atau lebih: 2/3 dibagi rata.\n"
                + "\u2022 Aul: bila jumlah bagian melebihi harta, semua bagian dinormalkan proporsional. Radd: sisa dikembalikan kepada ahli waris selain pasangan sesuai bagiannya.\n"
                + "\u2022 Cucu, saudara, kakek/nenek, dan wasiat/hibah belum dihitung di versi ini.", MUTED, 12.5f, false);
        n1.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams n1lp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        n1lp2.topMargin = dp(6);
        note.addView(n1, n1lp2);
        TextView dis = label("Sesuai mazhab Syafi'i yang dominan di Indonesia. Untuk harta besar atau sengketa, konsultasikan ke ulama/kantor urusan agama atau notaris.", 0xFFC4D0C6, 12, false);
        LinearLayout.LayoutParams dislp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dislp.topMargin = dp(8);
        note.addView(dis, dislp);

        TextView footer = label("APK Aja \u2022 apkaja.com \u2022 v1.0.0", 0xFF5E7768, 11, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(18);
        root.addView(footer, flp);

        setContentView(sv);
        paint();
        if (prefs.getString("harta", "").length() > 0) hitung();
    }

    private void paint() {
        paintChip(cSuami, suami);
        paintChip(cIstri, istri);
        paintChip(cAyah, ayah);
        paintChip(cIbu, ibu);
    }

    private void paintChip(TextView v, boolean on) {
        v.setBackground(round(on ? ACCENT : 0xFF10241A, on ? 0 : 0x55E0B84C, 12));
        v.setTextColor(on ? DARK : TEXT);
    }

    private static String pct(double v) {
        DecimalFormatSymbols s = new DecimalFormatSymbols(new Locale("id", "ID"));
        s.setDecimalSeparator(',');
        return new DecimalFormat("0.00", s).format(v * 100) + "%";
    }

    private void hitung() {
        String sh = inHarta.getText().toString().trim();
        long harta;
        try {
            harta = Long.parseLong(sh);
        } catch (Exception e) {
            harta = -1;
        }
        if (harta < 1000000L) {
            tvBig.setText("Periksa isian");
            tvDetail.setText("Masukkan total harta warisan (angka rupiah tanpa titik), minimal 1.000.000. Contoh: 240000000");
            return;
        }
        int sons, daughters;
        try {
            sons = Integer.parseInt(inSons.getText().toString().trim().isEmpty() ? "0" : inSons.getText().toString().trim());
            daughters = Integer.parseInt(inDaughters.getText().toString().trim().isEmpty() ? "0" : inDaughters.getText().toString().trim());
        } catch (NumberFormatException e) {
            tvBig.setText("Periksa isian");
            tvDetail.setText("Jumlah anak harus berupa angka bulat, mis. 1 atau 2.");
            return;
        }
        if (sons < 0 || daughters < 0 || sons > 30 || daughters > 30) {
            tvBig.setText("Periksa isian");
            tvDetail.setText("Jumlah anak maksimal 30 orang. Periksa kembali isian.");
            return;
        }
        if (!suami && !istri && !ayah && !ibu && sons == 0 && daughters == 0) {
            tvBig.setText("Belum ada ahli waris");
            tvDetail.setText("Pilih minimal satu: suami/istri, ayah, ibu, atau isi jumlah anak.");
            return;
        }
        prefs.edit().putString("harta", sh).putString("sons", String.valueOf(sons)).putString("daughters", String.valueOf(daughters))
                .putBoolean("suami", suami).putBoolean("istri", istri).putBoolean("ayah", ayah).putBoolean("ibu", ibu).apply();

        boolean hasDesc = sons + daughters > 0;
        boolean hasSpouse = suami || istri;
        boolean hasSon = sons > 0;
        boolean hasDaughter = daughters > 0;
        Frac satu = new Frac(1, 1);
        Frac oneSixth = new Frac(1, 6);

        Frac fSpouse = null, fAyah = null, fIbu = null, fDaughters = null;
        boolean ayahAsabah = false, childrenAsabah = false;
        Frac fixed = new Frac(0, 1);

        if (suami) {
            fSpouse = hasDesc ? new Frac(1, 4) : new Frac(1, 2);
            fixed = fixed.add(fSpouse);
        } else if (istri) {
            fSpouse = hasDesc ? new Frac(1, 8) : new Frac(1, 4);
            fixed = fixed.add(fSpouse);
        }

        if (ayah) {
            if (hasSon) {
                fAyah = oneSixth;
                fixed = fixed.add(fAyah);
            } else if (hasDaughter) {
                fAyah = oneSixth;
                fixed = fixed.add(fAyah);
                ayahAsabah = true; // dapat sisa juga
            } else {
                ayahAsabah = true; // asabah penuh
            }
        }

        if (ibu) {
            if (hasDesc) {
                fIbu = oneSixth;
            } else if (hasSpouse && ayah) {
                // umariyatain: 1/3 dari sisa setelah bagian pasangan
                Frac sisa = satu.sub(fSpouse);
                fIbu = sisa.div(new Frac(3, 1));
            } else {
                fIbu = new Frac(1, 3);
            }
            fixed = fixed.add(fIbu);
        }

        if (!hasSon && hasDaughter) {
            fDaughters = daughters == 1 ? new Frac(1, 2) : new Frac(2, 3);
            fixed = fixed.add(fDaughters);
        }

        Frac sisa = satu.sub(fixed);
        boolean aul = sisa.n < 0;
        boolean radd = false;
        Frac fSons = null;
        Frac fMotherExtra = null, fDaughterExtra = null, fSpouseExtra = null;

        if (aul) {
            // normalkan semua bagian proporsional terhadap total fixed
            Frac totalFixed = fixed;
            if (fSpouse != null) fSpouse = fSpouse.div(totalFixed);
            if (fAyah != null) fAyah = fAyah.div(totalFixed);
            if (fIbu != null) fIbu = fIbu.div(totalFixed);
            if (fDaughters != null) fDaughters = fDaughters.div(totalFixed);
            if (hasSon) {
                // anak laki-laki tidak mungkin aul (asabah), tapi jaga-jaga
                fSons = new Frac(0, 1);
            }
            ayahAsabah = false;
        } else {
            double residual = sisa.val();
            if (residual > 0.0000001) {
                if (hasSon) {
                    childrenAsabah = true;
                    fSons = sisa.div(new Frac(sons * 2 + daughters, 1)).mul(new Frac(2, 1));
                    if (hasDaughter) fDaughters = sisa.div(new Frac(sons * 2 + daughters, 1)).mul(new Frac(daughters, 1));
                } else if (ayah) {
                    fAyah = (fAyah == null ? new Frac(0, 1) : fAyah).add(sisa);
                } else {
                    radd = true;
                    // sisa dikembalikan ke ahli waris selain pasangan sesuai porsi fixed mereka
                    Frac nonSpouse = new Frac(0, 1);
                    if (fIbu != null) nonSpouse = nonSpouse.add(fIbu);
                    if (fDaughters != null) nonSpouse = nonSpouse.add(fDaughters);
                    if (nonSpouse.n > 0) {
                        if (fIbu != null) fMotherExtra = sisa.mul(fIbu).div(nonSpouse);
                        if (fDaughters != null) fDaughterExtra = sisa.mul(fDaughters).div(nonSpouse);
                    } else if (fSpouse != null) {
                        fSpouseExtra = sisa; // hanya pasangan yang ada: seluruh sisa untuk pasangan
                    }
                }
            }
        }

        // Susun baris hasil
        List<String> lines = new ArrayList<String>();
        double total = harta;
        StringBuilder detail = new StringBuilder();
        detail.append("Harta: Rp ").append(f0.format(harta)).append("\n\n");

        if (fSpouse != null) {
            Frac fs = fSpouse.add(fSpouseExtra == null ? new Frac(0, 1) : fSpouseExtra);
            detail.append(suami ? "Suami" : "Istri").append(": ").append(fracStr(fs)).append(" \u2192 Rp ").append(f0.format(fs.val() * total)).append("\n");
        }
        if (fAyah != null) {
            detail.append("Ayah: ").append(fracStr(fAyah)).append(" \u2192 Rp ").append(f0.format(fAyah.val() * total)).append("\n");
        }
        if (fIbu != null) {
            Frac fi = fIbu.add(fMotherExtra == null ? new Frac(0, 1) : fMotherExtra);
            detail.append("Ibu: ").append(fracStr(fi)).append(" \u2192 Rp ").append(f0.format(fi.val() * total)).append("\n");
        }
        double anakTotal = 0;
        if (sons > 0) {
            Frac fSonsTotal = fSons == null ? new Frac(0, 1) : fSons.mul(new Frac(sons, 1));
            double perSon = fSons == null ? 0 : fSons.val() * total;
            double sonsAmt = fSonsTotal.val() * total;
            detail.append("Anak laki-laki (").append(sons).append("): ").append(fracStr(fSonsTotal)).append(" \u2192 Rp ").append(f0.format(sonsAmt)).append(" (Rp ").append(f0.format(perSon)).append(" per anak)\n");
            if (daughters > 0) {
                double perD = fDaughters.val() * total;
                detail.append("Anak perempuan (").append(daughters).append("): ").append(fracStr(fDaughters)).append(" \u2192 Rp ").append(f0.format(perD)).append(" (Rp ").append(f0.format(perD / daughters)).append(" per anak)\n");
            }
        } else if (fDaughters != null) {
            Frac fd = fDaughters.add(fDaughterExtra == null ? new Frac(0, 1) : fDaughterExtra);
            double amt = fd.val() * total;
            anakTotal += amt;
            detail.append("Anak perempuan (").append(daughters).append("): ").append(fracStr(fd)).append(" \u2192 Rp ").append(f0.format(amt)).append(" (Rp ").append(f0.format(amt / daughters)).append(" per anak)\n");
        }

        String ket;
        if (aul) {
            ket = "Kasus AUL: jumlah bagian melebihi harta, semua bagian dinormalkan proporsional.";
        } else if (radd) {
            ket = "Kasus RADD: ada sisa harta, dikembalikan kepada ahli waris selain pasangan sesuai porsinya.";
        } else if (ayahAsabah || childrenAsabah) {
            ket = "Sisa harta diberikan kepada asabah (ayah dan/atau anak).";
        } else {
            ket = "Bagian sudah pas sesuai ketentuan.";
        }
        detail.append("\n").append(ket);

        String utamaName = null;
        Frac utamaFig = null;
        if (fSpouse != null) {
            utamaName = suami ? "Suami" : "Istri";
            utamaFig = fSpouse.add(fSpouseExtra == null ? new Frac(0, 1) : fSpouseExtra);
        } else if (fIbu != null) {
            utamaName = "Ibu";
            utamaFig = fIbu.add(fMotherExtra == null ? new Frac(0, 1) : fMotherExtra);
        } else if (fAyah != null) {
            utamaName = "Ayah";
            utamaFig = fAyah;
        } else if (fDaughters != null) {
            utamaName = "Anak perempuan";
            utamaFig = fDaughters.add(fDaughterExtra == null ? new Frac(0, 1) : fDaughterExtra);
        } else if (fSons != null && sons > 0) {
            utamaName = "Anak laki-laki";
            utamaFig = fSons.mul(new Frac(sons, 1));
        }
        if (utamaFig != null) {
            tvBig.setText(utamaName + " " + fracStr(utamaFig) + " = Rp " + f0.format(utamaFig.val() * total));
        }
        tvDetail.setText(detail.toString().trim());
    }

    private static String fracStr(Frac f) {
        String pct = pct(f.val());
        if (f.d == 1) return f.n + " (" + pct + ")";
        return f.n + "/" + f.d + " (" + pct + ")";
    }
}