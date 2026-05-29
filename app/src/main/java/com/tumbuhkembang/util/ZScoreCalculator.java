package com.tumbuhkembang.util;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ZScoreCalculator {

    public static class LMSVal {
        public double month;
        public double L;
        public double M;
        public double S;

        public LMSVal(double month, double L, double M, double S) {
            this.month = month;
            this.L = L;
            this.M = M;
            this.S = S;
        }
    }

    public enum MeasurementType {
        WFA,  // Weight-for-Age (Berat Badan vs Usia)
        LHFA, // Length/Height-for-Age (Tinggi Badan vs Usia)
        HCFA  // Head Circumference-for-Age (Lingkar Kepala vs Usia)
    }

    private static final Map<String, List<LMSVal>> cache = new HashMap<>();

    // Load dataset WHO dari file JSON di Assets
    private static List<LMSVal> loadLmsData(Context context, String filename) {
        if (cache.containsKey(filename)) {
            return cache.get(filename);
        }

        List<LMSVal> list = new ArrayList<>();
        try {
            InputStream is = context.getAssets().open(filename);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String jsonStr = new String(buffer, StandardCharsets.UTF_8);

            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                list.add(new LMSVal(
                    obj.getDouble("month"),
                    obj.getDouble("L"),
                    obj.getDouble("M"),
                    obj.getDouble("S")
                ));
            }
            cache.put(filename, list);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Mendapatkan file JSON yang sesuai berdasarkan jenis kelamin dan jenis pengukuran
    private static String getFilename(String gender, MeasurementType type) {
        boolean isBoy = "L".equalsIgnoreCase(gender);
        switch (type) {
            case WFA:
                return isBoy ? "who_wfa_boys.json" : "who_wfa_girls.json";
            case LHFA:
                return isBoy ? "who_lhfa_boys.json" : "who_lhfa_girls.json";
            case HCFA:
                return isBoy ? "who_hcfa_boys.json" : "who_hcfa_girls.json";
            default:
                throw new IllegalArgumentException("Unknown measurement type");
        }
    }

    // Melakukan interpolasi linier untuk mendapatkan L, M, S pada usia pecahan bulan
    public static LMSVal getInterpolatedLms(Context context, double ageInMonths, String gender, MeasurementType type) {
        String filename = getFilename(gender, type);
        List<LMSVal> data = loadLmsData(context, filename);

        if (data.isEmpty()) {
            return new LMSVal(ageInMonths, 1.0, 1.0, 0.1);
        }

        // Jika usia di luar batas data
        if (ageInMonths <= data.get(0).month) {
            LMSVal first = data.get(0);
            return new LMSVal(ageInMonths, first.L, first.M, first.S);
        }
        if (ageInMonths >= data.get(data.size() - 1).month) {
            LMSVal last = data.get(data.size() - 1);
            return new LMSVal(ageInMonths, last.L, last.M, last.S);
        }

        // Cari dua titik data yang mengapit usia anak
        LMSVal lower = null;
        LMSVal upper = null;
        for (int i = 0; i < data.size() - 1; i++) {
            if (ageInMonths >= data.get(i).month && ageInMonths <= data.get(i + 1).month) {
                lower = data.get(i);
                upper = data.get(i + 1);
                break;
            }
        }

        if (lower == null || upper == null) {
            // Fallback
            return new LMSVal(ageInMonths, 1.0, 1.0, 0.1);
        }

        // Rumus Interpolasi Linier: Y = Y1 + (X - X1) * (Y2 - Y1) / (X2 - X1)
        double ratio = (ageInMonths - lower.month) / (upper.month - lower.month);
        double L = lower.L + ratio * (upper.L - lower.L);
        double M = lower.M + ratio * (upper.M - lower.M);
        double S = lower.S + ratio * (upper.S - lower.S);

        return new LMSVal(ageInMonths, L, M, S);
    }

    // Hitung Z-Score berdasarkan rumus WHO LMS
    public static double calculateZScore(Context context, double ageInMonths, String gender, MeasurementType type, double value) {
        LMSVal lms = getInterpolatedLms(context, ageInMonths, gender, type);
        if (lms.L == 0.0) {
            return Math.log(value / lms.M) / lms.S;
        } else {
            return (Math.pow(value / lms.M, lms.L) - 1.0) / (lms.S * lms.L);
        }
    }

    // Hitung nilai fisik (misal kg atau cm) berdasarkan Z-score dan parameter LMS
    public static double getValueFromZScore(double L, double M, double S, double z) {
        if (L == 0.0) {
            return M * Math.exp(S * z);
        } else {
            // Tangani batas bawah agar tidak memicu NaN pada eksponen pecahan negatif
            double inner = 1.0 + L * S * z;
            if (inner < 0.0) return 0.0;
            return M * Math.pow(inner, 1.0 / L);
        }
    }

    // Mendapatkan interpretasi status gizi berdasarkan Berat Badan / Usia (WFA)
    public static String getWfaInterpretation(double zScore) {
        if (zScore < -3.0) {
            return "Gizi Buruk";
        } else if (zScore >= -3.0 && zScore < -2.0) {
            return "Gizi Kurang";
        } else if (zScore >= -2.0 && zScore <= 1.0) {
            return "Gizi Baik (Normal)";
        } else if (zScore > 1.0 && zScore <= 2.0) {
            return "Berisiko Gizi Lebih";
        } else {
            return "Obesitas";
        }
    }

    // Mendapatkan interpretasi status tinggi/panjang badan berdasarkan Tinggi / Usia (LHFA)
    public static String getLhfaInterpretation(double zScore) {
        if (zScore < -3.0) {
            return "Sangat Pendek (Severely Stunted)";
        } else if (zScore >= -3.0 && zScore < -2.0) {
            return "Pendek (Stunted)";
        } else if (zScore >= -2.0 && zScore <= 3.0) {
            return "Normal";
        } else {
            return "Tinggi";
        }
    }

    // Mendapatkan interpretasi status lingkar kepala berdasarkan Lingkar Kepala / Usia (HCFA)
    public static String getHcfaInterpretation(double zScore) {
        if (zScore < -2.0) {
            return "Mikrosefali (Kepala Kecil)";
        } else if (zScore >= -2.0 && zScore <= 2.0) {
            return "Normal";
        } else {
            return "Makrosefali (Kepala Besar)";
        }
    }

    // Metode parsing aman untuk mendukung input desimal berkoma (Indonesia) dan mencegah crash
    public static double parseDoubleSafely(String value) {
        if (value == null) return -1.0;
        String cleanValue = value.replace(",", ".").trim();
        try {
            return Double.parseDouble(cleanValue);
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }
}

