package com.example.capsprobe;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.util.Range;
import android.util.Size;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Arrays;

public class ProbeActivity extends Activity {
    private String report = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        report = buildReport();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        Button copy = new Button(this);
        copy.setText("Copy report");
        copy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("CapsProbe", report));
                Toast.makeText(ProbeActivity.this, "Copied", Toast.LENGTH_SHORT).show();
            }
        });

        TextView tv = new TextView(this);
        tv.setText(report);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setTextSize(11);
        tv.setPadding(16, 16, 16, 16);
        tv.setTextIsSelectable(true);

        ScrollView sv = new ScrollView(this);
        sv.addView(tv);

        root.addView(copy, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        root.addView(sv, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private static String s(Object o) {
        return o == null ? "n/a" : o.toString();
    }

    private static String level(Integer l) {
        if (l == null) return "n/a";
        switch (l.intValue()) {
            case 0: return "LIMITED";
            case 1: return "FULL";
            case 2: return "LEGACY";
            case 3: return "LEVEL_3";
            case 4: return "EXTERNAL";
            default: return "unknown(" + l + ")";
        }
    }

    private static String facing(Integer f) {
        if (f == null) return "n/a";
        switch (f.intValue()) {
            case 0: return "FRONT";
            case 1: return "BACK";
            case 2: return "EXTERNAL";
            default: return "unknown(" + f + ")";
        }
    }

    private String buildReport() {
        StringBuilder r = new StringBuilder();
        r.append("DEVICE: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');
        r.append("ANDROID: ").append(Build.VERSION.RELEASE)
                .append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        r.append("ABIS: ").append(Arrays.toString(Build.SUPPORTED_ABIS)).append('\n');
        try {
            CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            String[] ids = cm.getCameraIdList();
            r.append("CAMERAS: ").append(ids.length).append('\n');
            for (int i = 0; i < ids.length; i++) {
                String id = ids[i];
                CameraCharacteristics c = cm.getCameraCharacteristics(id);
                r.append("\n== camera ").append(id).append(" ==\n");
                r.append("facing: ").append(facing(c.get(CameraCharacteristics.LENS_FACING))).append('\n');
                r.append("hw level: ").append(level(c.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL))).append('\n');
                int[] caps = c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES);
                r.append("capabilities: ").append(caps == null ? "n/a" : Arrays.toString(caps))
                        .append("  (1=MANUAL_SENSOR 2=MANUAL_POST_PROCESSING 3=RAW)\n");
                r.append("ISO range: ").append(s(c.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE))).append('\n');
                r.append("exposure time ns: ").append(s(c.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE))).append('\n');
                r.append("AE comp range: ").append(s(c.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_RANGE)))
                        .append(" step ").append(s(c.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_STEP))).append('\n');
                r.append("min focus distance (0 = fixed focus): ").append(s(c.get(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE))).append('\n');
                int[] af = c.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES);
                r.append("AF modes: ").append(af == null ? "n/a" : Arrays.toString(af)).append('\n');
                int[] awb = c.get(CameraCharacteristics.CONTROL_AWB_AVAILABLE_MODES);
                r.append("AWB modes: ").append(awb == null ? "n/a" : Arrays.toString(awb)).append('\n');
                r.append("flash: ").append(s(c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))).append('\n');
                Range<Integer>[] fps = c.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES);
                r.append("fps ranges: ").append(fps == null ? "n/a" : Arrays.toString(fps)).append('\n');
                StreamConfigurationMap map = c.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
                if (map != null) {
                    Size[] sizes = map.getOutputSizes(MediaRecorder.class);
                    r.append("video sizes: ").append(sizes == null ? "n/a" : Arrays.toString(sizes)).append('\n');
                } else {
                    r.append("video sizes: n/a\n");
                }
            }
        } catch (Throwable t) {
            r.append("\nERROR: ").append(t).append('\n');
        }
        return r.toString();
    }
  }
