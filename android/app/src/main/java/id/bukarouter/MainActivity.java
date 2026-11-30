package id.bukarouter;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.DhcpInfo;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.net.Inet4Address;
import java.net.InetAddress;

/**
 * Buka Router: saat aplikasi dibuka, IP gateway dari Wi-Fi yang tersambung
 * dibaca, lalu halaman router langsung dibuka di browser.
 */
public class MainActivity extends Activity {

    private static final int HIJAU = Color.parseColor("#19C37D");
    private static final int GELAP = Color.parseColor("#1D2327");

    private TextView teksIp;
    private TextView teksStatus;
    private Button tombolBuka;
    private String gateway;
    private boolean sudahDibuka = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) sudahDibuka = state.getBoolean("dibuka", false);
        bangunTampilan();
        deteksi(!sudahDibuka);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean("dibuka", sudahDibuka);
    }

    // ------------------------------------------------------------------
    // Deteksi gateway
    // ------------------------------------------------------------------
    private void deteksi(boolean langsungBuka) {
        gateway = cariGateway();
        if (gateway == null) {
            teksIp.setText("—");
            teksStatus.setText("Gateway tidak ditemukan.\nSambungkan HP ke Wi-Fi router dulu, lalu ketuk Deteksi Ulang.");
            tombolBuka.setEnabled(false);
            tombolBuka.setAlpha(0.4f);
            return;
        }
        teksIp.setText(gateway);
        teksStatus.setText("Gateway dari Wi-Fi yang tersambung");
        tombolBuka.setEnabled(true);
        tombolBuka.setAlpha(1f);
        if (langsungBuka) bukaRouter();
    }

    private String cariGateway() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            // 1) Rute default milik jaringan Wi-Fi / Ethernet
            try {
                for (Network n : cm.getAllNetworks()) {
                    NetworkCapabilities nc = cm.getNetworkCapabilities(n);
                    if (nc == null) continue;
                    if (!nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                            && !nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) continue;
                    String g = gatewayDari(cm.getLinkProperties(n));
                    if (g != null) return g;
                }
            } catch (Exception ignored) { }
        }

        // 2) Cadangan: data DHCP Wi-Fi
        try {
            WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm != null) {
                DhcpInfo d = wm.getDhcpInfo();
                if (d != null && d.gateway != 0) {
                    int g = d.gateway; // urutan byte little-endian
                    return (g & 0xff) + "." + ((g >> 8) & 0xff) + "." + ((g >> 16) & 0xff) + "." + ((g >> 24) & 0xff);
                }
            }
        } catch (Exception ignored) { }
        return null;
    }

    private String gatewayDari(LinkProperties lp) {
        if (lp == null) return null;
        for (RouteInfo r : lp.getRoutes()) {
            InetAddress g = r.getGateway();
            if (r.isDefaultRoute() && g instanceof Inet4Address && !g.isAnyLocalAddress()) {
                return g.getHostAddress();
            }
        }
        return null;
    }

    private void bukaRouter() {
        if (gateway == null) return;
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("http://" + gateway));
            i.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(i);
            sudahDibuka = true;
        } catch (Exception e) {
            Toast.makeText(this, "Tidak ada browser untuk membuka http://" + gateway, Toast.LENGTH_LONG).show();
        }
    }

    // ------------------------------------------------------------------
    // Tampilan (dibuat lewat kode, tanpa pustaka tambahan)
    // ------------------------------------------------------------------
    private void bangunTampilan() {
        LinearLayout akar = new LinearLayout(this);
        akar.setOrientation(LinearLayout.VERTICAL);
        akar.setGravity(Gravity.CENTER_HORIZONTAL);
        akar.setBackgroundColor(Color.parseColor("#F4F6F7"));
        int p = dp(24);
        akar.setPadding(p, dp(56), p, p);

        TextView judul = teks("Buka Router", 30, GELAP, true);
        akar.addView(judul);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(20), dp(24), dp(20), dp(24));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(GELAP);
        bg.setCornerRadius(dp(22));
        panel.setBackground(bg);
        LinearLayout.LayoutParams lpPanel = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpPanel.topMargin = dp(24);
        panel.setLayoutParams(lpPanel);

        panel.addView(teks("IP GATEWAY", 13, Color.parseColor("#99A5AC"), true));
        teksIp = teks("…", 38, Color.WHITE, true);
        teksIp.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        panel.addView(teksIp);
        teksStatus = teks("Mendeteksi…", 14, Color.parseColor("#C3CCD1"), false);
        teksStatus.setGravity(Gravity.CENTER);
        panel.addView(teksStatus);
        akar.addView(panel);

        tombolBuka = tombol("Buka Router", HIJAU, GELAP);
        tombolBuka.setOnClickListener(v -> bukaRouter());
        akar.addView(tombolBuka);

        Button ulang = tombol("Deteksi Ulang", Color.WHITE, GELAP);
        ulang.setOnClickListener(v -> deteksi(false));
        akar.addView(ulang);

        Button salin = tombol("Salin Alamat", Color.WHITE, GELAP);
        salin.setOnClickListener(v -> {
            if (gateway == null) return;
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cb.setPrimaryClip(ClipData.newPlainText("router", "http://" + gateway));
            Toast.makeText(this, "Disalin: http://" + gateway, Toast.LENGTH_SHORT).show();
        });
        akar.addView(salin);

        TextView catatan = teks("Kalau browser memperingatkan \"tidak aman\", itu wajar untuk halaman router rumahan.",
                13, Color.parseColor("#5B666D"), false);
        catatan.setGravity(Gravity.CENTER);
        catatan.setPadding(0, dp(18), 0, 0);
        akar.addView(catatan);

        setContentView(akar);
    }

    private TextView teks(String s, int sp, int warna, boolean tebal) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(warna);
        if (tebal) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(4), 0, dp(4));
        return t;
    }

    private Button tombol(String s, int latar, int warnaTeks) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        b.setTextColor(warnaTeks);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable g = new GradientDrawable();
        g.setColor(latar);
        g.setCornerRadius(dp(14));
        g.setStroke(dp(1), Color.parseColor("#DDE3E6"));
        b.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        lp.topMargin = dp(14);
        b.setLayoutParams(lp);
        b.setStateListAnimator(null);
        return b;
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }
}
