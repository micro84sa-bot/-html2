package com.freehtmltoapk.builder;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Bundle;
import android.security.keystore.KeyGenParameterSpec;
import android.text.InputType;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.UnknownHostException;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Locale;
import java.util.Properties;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    private static final String CHROME = "AppleWebKit/537.36 (KHTML, like Gecko) ";
    private static final int PICK = 1;
    private static final int SAVE = 2;
    private Button ai;
    private File apk;
    private CheckBox autoplay;
    private CheckBox awake;
    private Button build;
    private Button code;
    private CheckBox confirm;
    private CheckBox external;
    private CheckBox full;
    private Spinner iconColor;
    private EditText idea;
    private boolean isZip;
    private CheckBox js;
    private CheckBox land;
    private Spinner mode;
    private EditText name;
    private CheckBox offline;
    private Button pick;
    private CheckBox portrait;
    private Button preview;
    private File site;
    private TextView status;
    private Spinner textSize;
    private CheckBox zoom;
    private static final String[] MODES = {"Default (Android WebView)", "Chrome (Android)", "Samsung Internet", "Firefox (Android)", "Safari (iPhone)", "Desktop Chrome", "Desktop Firefox"};
    private static final String[] AGENTS = {"", "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Mobile Safari/537.36", "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) SamsungBrowser/26.0 Chrome/122.0.0.0 Mobile Safari/537.36", "Mozilla/5.0 (Android 10; Mobile; rv:131.0) Gecko/131.0 Firefox/131.0", "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:131.0) Gecko/20100101 Firefox/131.0"};
    private static final String[] SIZES = {"80", "100", "125", "150", "200"};
    private static final String[] COLOR_NAMES = {"Automatic", "Blue", "Green", "Purple", "Red", "Orange", "Black"};
    private static final int[] COLORS = {0, -15374912, -13730510, -9823334, -3790808, -1683200, -14606047};

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.site = new File(getCacheDir(), "site");
        this.apk = new File(getCacheDir(), "built.apk");
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(PICK);
        int i = (int) (getResources().getDisplayMetrics().density * 20.0f);
        linearLayout.setPadding(i, i, i, i);
        TextView textView = new TextView(this);
        textView.setText("Free HTML to APK Builder\nBuilds on your phone. No server needed.");
        textView.setTextSize(20.0f);
        linearLayout.addView(textView);
        this.name = new EditText(this);
        this.name.setHint("App name");
        this.name.setSingleLine();
        linearLayout.addView(this.name);
        this.idea = new EditText(this);
        this.idea.setHint("Or describe the app you want the free AI to make");
        this.idea.setMinLines(3);
        linearLayout.addView(this.idea);
        this.ai = button(linearLayout, "Create & build APK with free AI (internet; no key)");
        this.ai.setOnClickListener(new View.OnClickListener() { // from class: com.freehtmltoapk.builder.MainActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.createWithAi();
            }
        });
        this.code = button(linearLayout, "Write HTML, CSS & JavaScript");
        this.code.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openCodeEditor();
            }
        });
        this.pick = button(linearLayout, "Choose HTML file or website ZIP");
        options(linearLayout);
        this.preview = button(linearLayout, "Preview website");
        this.preview.setEnabled(false);
        this.preview.setOnClickListener(new View.OnClickListener() { // from class: com.freehtmltoapk.builder.MainActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.preview();
            }
        });
        this.build = button(linearLayout, "Build APK");
        this.build.setEnabled(false);
        this.status = new TextView(this);
        this.status.setText("Choose an .html, .htm, or .zip website file.");
        linearLayout.addView(this.status);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFitsSystemWindows(true);
        scrollView.addView(linearLayout);
        setContentView(scrollView);
        this.pick.setOnClickListener(new View.OnClickListener() { // from class: com.freehtmltoapk.builder.MainActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.open(new Intent("android.intent.action.OPEN_DOCUMENT").addCategory("android.intent.category.OPENABLE").setType("*/*"), MainActivity.PICK);
            }
        });
        this.build.setOnClickListener(new View.OnClickListener() { // from class: com.freehtmltoapk.builder.MainActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.buildApk();
            }
        });
        if (bundle != null && this.site.exists() && bundle.containsKey("zip")) {
            this.isZip = bundle.getBoolean("zip");
            this.build.setEnabled(true);
            this.preview.setEnabled(true);
            this.status.setText("Website file ready.");
        }
    }

    @Override // android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        if (this.build.isEnabled()) {
            bundle.putBoolean("zip", this.isZip);
        }
    }

    private Button button(LinearLayout linearLayout, String str) {
        Button button = new Button(this);
        button.setText(str);
        linearLayout.addView(button);
        return button;
    }

    public void open(Intent intent, int i) {
        try {
            startActivityForResult(intent, i);
        } catch (Exception e) {
            this.status.setText("No file picker is available: " + e.getMessage());
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        String string;
        if (i2 != -1 || intent == null || intent.getData() == null) {
            if (i == SAVE) {
                this.status.setText("Save canceled. Tap Build APK to try again.");
                return;
            }
            return;
        }
        Uri data = intent.getData();
        try {
            if (i == PICK) {
                this.build.setEnabled(false);
                this.preview.setEnabled(false);
                Cursor cursorQuery = getContentResolver().query(data, new String[]{"_display_name"}, null, null, null);
                if (cursorQuery == null) {
                    string = "";
                } else {
                    try {
                        string = (!cursorQuery.moveToFirst() || cursorQuery.getString(0) == null) ? "" : cursorQuery.getString(0);
                    } finally {
                        cursorQuery.close();
                    }
                }
                String lowerCase = string.toLowerCase(Locale.ROOT);
                if (!lowerCase.matches(".*\\.(html?|zip)")) {
                    this.status.setText("Choose an .html, .htm, or .zip website file.");
                    return;
                }
                InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(data);
                try {
                    FileOutputStream fileOutputStream = new FileOutputStream(this.site);
                    try {
                        Builder.copy(inputStreamOpenInputStream, fileOutputStream, 104857600L);
                        fileOutputStream.close();
                        if (inputStreamOpenInputStream != null) {
                            inputStreamOpenInputStream.close();
                        }
                        this.isZip = lowerCase.endsWith(".zip");
                        if (this.name.length() == 0) {
                            this.name.setText(string.substring(0, string.lastIndexOf(46)));
                        }
                        this.build.setEnabled(true);
                        this.preview.setEnabled(true);
                        this.status.setText("Selected " + string);
                        return;
                    } catch (Throwable th) {
                        try {
                            fileOutputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                } catch (Throwable th3) {
                    if (inputStreamOpenInputStream != null) {
                        try {
                            inputStreamOpenInputStream.close();
                        } catch (Throwable th4) {
                            th3.addSuppressed(th4);
                        }
                    }
                    throw th3;
                }
            }
            FileInputStream fileInputStream = new FileInputStream(this.apk);
            try {
                OutputStream outputStreamOpenOutputStream = getContentResolver().openOutputStream(data, "wt");
                try {
                    Builder.copy(fileInputStream, outputStreamOpenOutputStream, Long.MAX_VALUE);
                    if (outputStreamOpenOutputStream != null) {
                        outputStreamOpenOutputStream.close();
                    }
                    fileInputStream.close();
                    this.status.setText("APK saved. Opening Android's installer...");
                    Intent installIntent = new Intent(Intent.ACTION_VIEW);
                    installIntent.setDataAndType(data, "application/vnd.android.package-archive");
                    installIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    try {
                        startActivity(installIntent);
                    } catch (Exception installError) {
                        this.status.setText("APK saved, but the installer could not open: "
                                + installError.getMessage());
                    }
                    return;
                } catch (Throwable th5) {
                    if (outputStreamOpenOutputStream != null) {
                        try {
                            outputStreamOpenOutputStream.close();
                        } catch (Throwable th6) {
                            th5.addSuppressed(th6);
                        }
                    }
                    throw th5;
                }
            } catch (Throwable th7) {
                try {
                    fileInputStream.close();
                } catch (Throwable th8) {
                    th7.addSuppressed(th8);
                }
                throw th7;
            }
        } catch (Exception e) {
            this.status.setText("Error: " + e.getMessage());
        }
    }

    private Spinner choice(LinearLayout linearLayout, String str, String[] strArr) {
        TextView textView = new TextView(this);
        textView.setText(str);
        linearLayout.addView(textView);
        Spinner spinner = new Spinner(this);
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, android.R.layout.simple_spinner_item, strArr);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter((SpinnerAdapter) arrayAdapter);
        spinner.setContentDescription(str);
        linearLayout.addView(spinner);
        return spinner;
    }

    private CheckBox box(LinearLayout linearLayout, String str, boolean z) {
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(str);
        checkBox.setChecked(z);
        linearLayout.addView(checkBox);
        return checkBox;
    }

    private EditText codeField(LinearLayout layout, String label, int minLines) {
        TextView title = new TextView(this);
        title.setText(label);
        layout.addView(title);
        EditText field = new EditText(this);
        field.setMinLines(minLines);
        field.setGravity(Gravity.TOP | Gravity.START);
        field.setTypeface(Typeface.MONOSPACE);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        layout.addView(field);
        return field;
    }

    private void openCodeEditor() {
        final Dialog dialog = new Dialog(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (getResources().getDisplayMetrics().density * 16.0f);
        content.setPadding(padding, padding, padding, padding);

        final EditText html = codeField(content, "HTML", 10);
        final EditText css = codeField(content, "CSS", 7);
        final EditText javascript = codeField(content, "JavaScript", 7);
        html.setText("<!doctype html>\n<html>\n<head>\n  <meta charset=\"utf-8\">\n"
                + "  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n"
                + "  <title>My App</title>\n</head>\n<body>\n  <h1>My App</h1>\n"
                + "  <button id=\"action\">Tap me</button>\n</body>\n</html>");
        if (this.site.exists() && !this.isZip) {
            try {
                html.setText(readSiteHtml());
            } catch (Exception e) {
                this.status.setText("Could not load the current HTML: " + e.getMessage());
                return;
            }
        }

        Button useCode = button(content, "Use code, then preview or build");
        useCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String htmlText = html.getText().toString();
                String cssText = css.getText().toString();
                String javascriptText = javascript.getText().toString();
                if ((long) htmlText.length() + cssText.length() + javascriptText.length() > 1000000L) {
                    status.setText("Keep the combined source under 1,000,000 characters.");
                    return;
                }
                try {
                    String document = WebSource.compose(htmlText, cssText, javascriptText);
                    try (FileOutputStream output = new FileOutputStream(site)) {
                        output.write(document.getBytes("UTF-8"));
                    }
                    isZip = false;
                    if (name.length() == 0) {
                        name.setText("My Web App");
                    }
                    build.setEnabled(true);
                    preview.setEnabled(true);
                    status.setText("Source ready. Preview it or build the APK.");
                    dialog.dismiss();
                } catch (Exception e) {
                    status.setText("Could not use the source: " + e.getMessage());
                }
            }
        });

        ScrollView editorScroll = new ScrollView(this);
        editorScroll.addView(content);
        dialog.setTitle("Edit web app source");
        dialog.setContentView(editorScroll);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(-1, -1);
        }
    }

    private String readSiteHtml() throws Exception {
        try (FileInputStream input = new FileInputStream(this.site);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Builder.copy(input, output, 100000000L);
            return output.toString("UTF-8");
        }
    }

    private void options(LinearLayout linearLayout) {
        TextView textView = new TextView(this);
        textView.setText("Browser mode (how the app identifies itself)");
        linearLayout.addView(textView);
        this.mode = new Spinner(this);
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, android.R.layout.simple_spinner_item, MODES);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.mode.setAdapter((SpinnerAdapter) arrayAdapter);
        this.mode.setContentDescription("Browser mode");
        linearLayout.addView(this.mode);
        this.js = box(linearLayout, "Enable JavaScript", true);
        this.zoom = box(linearLayout, "Allow pinch zoom", false);
        this.full = box(linearLayout, "Full screen", false);
        this.awake = box(linearLayout, "Keep screen on", false);
        this.land = box(linearLayout, "Lock to landscape", false);
        this.portrait = box(linearLayout, "Lock to portrait", false);
        View.OnClickListener onClickListener = new View.OnClickListener() { // from class: com.freehtmltoapk.builder.MainActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (((CheckBox) view).isChecked()) {
                    (view == MainActivity.this.land ? MainActivity.this.portrait : MainActivity.this.land).setChecked(false);
                }
            }
        };
        this.land.setOnClickListener(onClickListener);
        this.portrait.setOnClickListener(onClickListener);
        this.autoplay = box(linearLayout, "Autoplay audio and video", false);
        this.external = box(linearLayout, "Open web links in phone browser", false);
        this.confirm = box(linearLayout, "Ask before exiting", false);
        this.offline = box(linearLayout, "Offline only (block internet)", false);
        this.textSize = choice(linearLayout, "Text size (%)", SIZES);
        this.textSize.setSelection(PICK);
        this.iconColor = choice(linearLayout, "Icon colour", COLOR_NAMES);
    }

    private Properties config() {
        Properties properties = new Properties();
        properties.setProperty("ua", AGENTS[this.mode.getSelectedItemPosition()]);
        properties.setProperty("desktop", String.valueOf(this.mode.getSelectedItemPosition() >= 5));
        properties.setProperty("js", String.valueOf(this.js.isChecked()));
        properties.setProperty("zoom", String.valueOf(this.zoom.isChecked()));
        properties.setProperty("full", String.valueOf(this.full.isChecked()));
        properties.setProperty("awake", String.valueOf(this.awake.isChecked()));
        properties.setProperty("land", String.valueOf(this.land.isChecked()));
        properties.setProperty("portrait", String.valueOf(this.portrait.isChecked()));
        properties.setProperty("autoplay", String.valueOf(this.autoplay.isChecked()));
        properties.setProperty("external", String.valueOf(this.external.isChecked()));
        properties.setProperty("confirm", String.valueOf(this.confirm.isChecked()));
        properties.setProperty("offline", String.valueOf(this.offline.isChecked()));
        properties.setProperty("text", SIZES[this.textSize.getSelectedItemPosition()]);
        return properties;
    }

    static byte[] letterIcon(String str, int i) {
        int iCodePointAt;
        int iCharCount = 0;
        while (true) {
            if (iCharCount >= str.length()) {
                iCodePointAt = 65;
                break;
            }
            if (Character.isLetterOrDigit(str.codePointAt(iCharCount))) {
                iCodePointAt = str.codePointAt(iCharCount);
                break;
            }
            iCharCount += Character.charCount(str.codePointAt(iCharCount));
        }
        String upperCase = new String(Character.toChars(iCodePointAt)).toUpperCase(Locale.ROOT);
        int[] iArr = {-15374912, -13730510, -9823334, -3790808, -1683200, -16750244};
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(192, 192, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Paint paint = new Paint(PICK);
        if (i == 0) {
            i = iArr[(str.hashCode() & Integer.MAX_VALUE) % iArr.length];
        }
        paint.setColor(i);
        canvas.drawRoundRect(new RectF(0.0f, 0.0f, 192.0f, 192.0f), 42.0f, 42.0f, paint);
        paint.setColor(-1);
        paint.setTextSize(120.0f);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(upperCase, 96.0f, 96.0f - ((paint.ascent() + paint.descent()) / 2.0f), paint);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmapCreateBitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
        bitmapCreateBitmap.recycle();
        return byteArrayOutputStream.toByteArray();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createWithAi() {
        final String strTrim = this.idea.getText().toString().trim();
        if (strTrim.isEmpty() || strTrim.length() > 2000) {
            this.status.setText("Describe your app (1 to 2000 characters).");
            return;
        }
        final boolean zIsEnabled = this.build.isEnabled();
        busy(true, false);
        this.status.setText("The AI is writing your app. This can take a few minutes...");
        new Thread(new Runnable() { // from class: com.freehtmltoapk.builder.MainActivity.6
            @Override // java.lang.Runnable
            public void run() {
                String message = null;
                try {
                    String strGenerate = Ai.generate(strTrim);
                    FileOutputStream fileOutputStream = new FileOutputStream(MainActivity.this.site);
                    try {
                        fileOutputStream.write(strGenerate.getBytes("UTF-8"));
                        fileOutputStream.close();
                    } catch (Throwable th) {
                        try {
                            fileOutputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                } catch (Exception e) {
                    message = e instanceof UnknownHostException ? "No internet connection." : e.getMessage();
                }
                final String result = message;
                MainActivity.this.runOnUiThread(new Runnable() { // from class: com.freehtmltoapk.builder.MainActivity.6.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (result != null) {
                            MainActivity.this.busy(false, zIsEnabled);
                            MainActivity.this.status.setText("Could not create the app: " + result);
                            return;
                        }
                        MainActivity.this.isZip = false;
                        if (MainActivity.this.name.length() == 0) {
                            MainActivity.this.name.setText("My AI App");
                        }
                        MainActivity.this.busy(false, true);
                        MainActivity.this.status.setText("App created. Building the APK...");
                        MainActivity.this.buildApk();
                    }
                });
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void busy(boolean z, boolean z2) {
        this.ai.setEnabled(!z);
        this.code.setEnabled(!z);
        this.pick.setEnabled(!z);
        this.build.setEnabled(z2);
        this.preview.setEnabled(z2);
    }

    private static void wipe(File file) {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            int length = fileArrListFiles.length;
            for (int i = 0; i < length; i += PICK) {
                wipe(fileArrListFiles[i]);
            }
        }
        file.delete();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void preview() {
        try {
            File file = new File(getCacheDir(), "preview");
            wipe(file);
            file.mkdirs();
            if (this.isZip) {
                Builder.unpack(this.site, file);
            } else {
                FileInputStream fileInputStream = new FileInputStream(this.site);
                try {
                    FileOutputStream fileOutputStream = new FileOutputStream(new File(file, "index.html"));
                    try {
                        Builder.copy(fileInputStream, fileOutputStream, 104857600L);
                        fileOutputStream.close();
                        fileInputStream.close();
                    } catch (Throwable th) {
                        try {
                            fileOutputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                } catch (Throwable th3) {
                    try {
                        fileInputStream.close();
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                    }
                    throw th3;
                }
            }
            Properties propertiesConfig = config();
            WebView webView = new WebView(this);
            webView.getSettings().setJavaScriptEnabled(this.js.isChecked());
            webView.getSettings().setDomStorageEnabled(true);
            webView.getSettings().setAllowFileAccess(true);
            if (propertiesConfig.getProperty("ua").length() > 0) {
                webView.getSettings().setUserAgentString(propertiesConfig.getProperty("ua"));
            }
            boolean zEquals = "true".equals(propertiesConfig.getProperty("desktop"));
            webView.getSettings().setUseWideViewPort(zEquals);
            webView.getSettings().setLoadWithOverviewMode(zEquals);
            webView.getSettings().setBuiltInZoomControls(this.zoom.isChecked());
            webView.getSettings().setDisplayZoomControls(false);
            webView.getSettings().setTextZoom(Integer.parseInt(propertiesConfig.getProperty("text")));
            webView.getSettings().setMediaPlaybackRequiresUserGesture(this.autoplay.isChecked() ? false : true);
            webView.getSettings().setBlockNetworkLoads(this.offline.isChecked());
            webView.setWebViewClient(new WebViewClient());
            webView.loadUrl(Uri.fromFile(new File(file, "index.html")).toString());
            Dialog dialog = new Dialog(this, android.R.style.Theme_Material_Light_NoActionBar);
            dialog.setContentView(webView);
            dialog.show();
        } catch (Exception e) {
            this.status.setText("Preview failed: " + e.getMessage());
        }
    }

    public void buildApk() {
        final String strTrim = this.name.getText().toString().trim();
        if (!strTrim.isEmpty() && strTrim.length() <= 50) {
            this.pick.setEnabled(false);
            this.build.setEnabled(false);
            this.status.setText("Building APK...");
            this.ai.setEnabled(false);
            this.code.setEnabled(false);
            final Properties propertiesConfig = config();
            final byte[] bArrLetterIcon = letterIcon(strTrim, COLORS[this.iconColor.getSelectedItemPosition()]);
            new Thread(new Runnable() { // from class: com.freehtmltoapk.builder.MainActivity.7
                @Override // java.lang.Runnable
                public void run() {
                    String string = null;
                    try {
                        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
                        keyStore.load(null);
                        if (!keyStore.containsAlias("apk")) {
                            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA", "AndroidKeyStore");
                            keyPairGenerator.initialize(new KeyGenParameterSpec.Builder("apk", 12).setKeySize(2048).setDigests("SHA-256").setSignaturePaddings("PKCS1").build());
                            keyPairGenerator.generateKeyPair();
                        }
                        InputStream inputStreamOpen = MainActivity.this.getAssets().open("template.apk");
                        try {
                            Builder.build(inputStreamOpen, MainActivity.this.site, MainActivity.this.isZip, strTrim, (PrivateKey) keyStore.getKey("apk", null), (X509Certificate) keyStore.getCertificate("apk"), MainActivity.this.getCacheDir(), MainActivity.this.apk, propertiesConfig, bArrLetterIcon);
                            inputStreamOpen.close();
                            string = null;
                        } catch (Throwable th) {
                            inputStreamOpen.close();
                            throw th;
                        }
                    } catch (Throwable th2) {
                        string = th2.toString();
                    }
                    final String error = string;
                    MainActivity.this.runOnUiThread(new Runnable() { // from class: com.freehtmltoapk.builder.MainActivity.7.1
                        @Override // java.lang.Runnable
                        public void run() {
                            MainActivity.this.pick.setEnabled(true);
                            MainActivity.this.ai.setEnabled(true);
                            MainActivity.this.code.setEnabled(true);
                            MainActivity.this.build.setEnabled(true);
                            if (error != null) {
                                MainActivity.this.status.setText("Could not build APK: " + error);
                            } else {
                                MainActivity.this.status.setText("APK built. Choose where to save it.");
                                MainActivity.this.open(new Intent("android.intent.action.CREATE_DOCUMENT").addCategory("android.intent.category.OPENABLE").setType("application/vnd.android.package-archive").putExtra("android.intent.extra.TITLE", strTrim.replaceAll("[\\\\/:*?\"<>|]", "_") + ".apk"), MainActivity.SAVE);
                            }
                        }
                    });
                }
            }).start();
            return;
        }
        this.status.setText("Enter an app name (1 to 50 characters).");
    }
}
