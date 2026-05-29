package com.tumbuhkembang.presentation.ui.growth;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.tumbuhkembang.data.local.dao.ChildDao;
import com.tumbuhkembang.data.local.dao.MeasurementDao;
import com.tumbuhkembang.data.local.entity.ChildEntity;
import com.tumbuhkembang.data.local.entity.MeasurementEntity;
import com.tumbuhkembang.databinding.DialogAddMeasurementBinding;
import com.tumbuhkembang.databinding.FragmentGrowthBinding;
import com.tumbuhkembang.util.ZScoreCalculator;
import dagger.hilt.android.AndroidEntryPoint;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.inject.Inject;

@AndroidEntryPoint
public class GrowthFragment extends Fragment {

    private FragmentGrowthBinding binding;
    private long activeChildId = -1L;
    private ChildEntity activeChild;
    private ZScoreCalculator.MeasurementType currentTab = ZScoreCalculator.MeasurementType.WFA;

    @Inject
    public ChildDao childDao;

    @Inject
    public MeasurementDao measurementDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGrowthBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Load active child session
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
        activeChildId = sharedPref.getLong("ACTIVE_CHILD_ID", -1L);

        loadGrowthChart();

        // Setup tab toggles
        binding.toggleGroupChart.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == binding.btnTabWeight.getId()) {
                    currentTab = ZScoreCalculator.MeasurementType.WFA;
                } else if (checkedId == binding.btnTabHeight.getId()) {
                    currentTab = ZScoreCalculator.MeasurementType.LHFA;
                } else if (checkedId == binding.btnTabHead.getId()) {
                    currentTab = ZScoreCalculator.MeasurementType.HCFA;
                }
                loadGrowthChart();
            }
        });

        // "+ Ukur Baru" FAB click listener
        binding.fabGrowthAdd.setOnClickListener(v -> {
            if (activeChildId != -1L) {
                showAddMeasurementDialog();
            } else {
                Toast.makeText(getContext(), "Pilihlah atau daftarkan profil anak terlebih dahulu!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadGrowthChart() {
        if (activeChildId == -1L) {
            binding.lineChartKms.clear();
            binding.tvInterpretationBody.setText("Belum ada profil anak aktif.");
            return;
        }

        new Thread(() -> {
            activeChild = childDao.getById(activeChildId);
            if (activeChild == null) return;

            List<MeasurementEntity> measurements = measurementDao.getMeasurementsByChild(activeChildId);
            requireActivity().runOnUiThread(() -> updateChartUI(measurements));
        }).start();
    }

    private void updateChartUI(List<MeasurementEntity> measurements) {
        LineChart chart = binding.lineChartKms;
        chart.clear();

        // 1. Generate WHO reference curves (-2.0 SD, 0 SD, +2.0 SD) dynamically
        double maxAge = 24.0;
        for (MeasurementEntity m : measurements) {
            double age = calculateAgeInMonths(activeChild.birthDate, m.date);
            if (age > maxAge) {
                maxAge = age;
            }
        }
        int maxMonthsLimit = (int) Math.ceil(maxAge);
        if (maxMonthsLimit > 60) {
            maxMonthsLimit = 60; // Batas dataset referensi WHO di folder assets
        }

        List<Entry> sdMinus2Entries = new ArrayList<>();
        List<Entry> sdMedianEntries = new ArrayList<>();
        List<Entry> sdPlus2Entries = new ArrayList<>();

        // Generate WHO boundaries dynamically
        for (int m = 0; m <= maxMonthsLimit; m++) {
            ZScoreCalculator.LMSVal lms = ZScoreCalculator.getInterpolatedLms(getContext(), m, activeChild.gender, currentTab);
            double valMinus2 = ZScoreCalculator.getValueFromZScore(lms.L, lms.M, lms.S, -2.0);
            double valMedian = ZScoreCalculator.getValueFromZScore(lms.L, lms.M, lms.S, 0.0);
            double valPlus2 = ZScoreCalculator.getValueFromZScore(lms.L, lms.M, lms.S, 2.0);

            sdMinus2Entries.add(new Entry(m, (float) valMinus2));
            sdMedianEntries.add(new Entry(m, (float) valMedian));
            sdPlus2Entries.add(new Entry(m, (float) valPlus2));
        }

        // 2. Child's actual growth entries
        List<Entry> childEntries = new ArrayList<>();
        
        // Add birth point
        float birthVal = (float) (currentTab == ZScoreCalculator.MeasurementType.WFA ? activeChild.birthWeight / 1000.0 :
                         currentTab == ZScoreCalculator.MeasurementType.LHFA ? activeChild.birthHeight : activeChild.birthHeadCirc);
        childEntries.add(new Entry(0, birthVal));

        for (MeasurementEntity m : measurements) {
            double ageInMonths = calculateAgeInMonths(activeChild.birthDate, m.date);
            float val = (float) (currentTab == ZScoreCalculator.MeasurementType.WFA ? m.weight :
                         currentTab == ZScoreCalculator.MeasurementType.LHFA ? m.height : m.headCirc);
            childEntries.add(new Entry((float) ageInMonths, val));
        }

        // Create line data sets
        LineDataSet dsMinus2 = new LineDataSet(sdMinus2Entries, "Batas Bawah (-2 SD)");
        dsMinus2.setColor(Color.RED);
        dsMinus2.setDrawCircles(false);
        dsMinus2.setLineWidth(1.5f);
        dsMinus2.enableDashedLine(10f, 5f, 0f);

        LineDataSet dsMedian = new LineDataSet(sdMedianEntries, "Median (WHO Standar)");
        dsMedian.setColor(Color.parseColor("#4CAF82")); // Primary Sage Green
        dsMedian.setDrawCircles(false);
        dsMedian.setLineWidth(2f);

        LineDataSet dsPlus2 = new LineDataSet(sdPlus2Entries, "Batas Atas (+2 SD)");
        dsPlus2.setColor(Color.RED);
        dsPlus2.setDrawCircles(false);
        dsPlus2.setLineWidth(1.5f);
        dsPlus2.enableDashedLine(10f, 5f, 0f);

        LineDataSet dsChild = new LineDataSet(childEntries, "Pertumbuhan " + activeChild.name);
        dsChild.setColor(Color.BLUE);
        dsChild.setCircleColor(Color.BLUE);
        dsChild.setLineWidth(3f);
        dsChild.setCircleRadius(5f);
        dsChild.setDrawCircleHole(true);
        dsChild.setValueTextSize(9f);

        LineData lineData = new LineData(dsMinus2, dsMedian, dsPlus2, dsChild);
        chart.setData(lineData);

        // Styling
        chart.getDescription().setEnabled(false);
        chart.getXAxis().setGranularity(1f);
        chart.getXAxis().setLabelCount(12);
        chart.animateX(600);
        chart.invalidate();

        // 3. Dynamic Medical Interpretation
        if (!measurements.isEmpty()) {
            MeasurementEntity latest = measurements.get(measurements.size() - 1);
            double age = calculateAgeInMonths(activeChild.birthDate, latest.date);
            double val = currentTab == ZScoreCalculator.MeasurementType.WFA ? latest.weight :
                         currentTab == ZScoreCalculator.MeasurementType.LHFA ? latest.height : latest.headCirc;

            double z = ZScoreCalculator.calculateZScore(getContext(), age, activeChild.gender, currentTab, val);
            String label = currentTab == ZScoreCalculator.MeasurementType.WFA ? ZScoreCalculator.getWfaInterpretation(z) :
                           currentTab == ZScoreCalculator.MeasurementType.LHFA ? ZScoreCalculator.getLhfaInterpretation(z) :
                           ZScoreCalculator.getHcfaInterpretation(z);

            binding.tvInterpretationBody.setText(String.format(Locale.US,
                "Berdasarkan Z-Score WHO terbaru (%.1f %s di usia %s), status %s anak tergolong: %s.",
                val, currentTab == ZScoreCalculator.MeasurementType.WFA ? "kg" : "cm",
                formatAge(age), currentTab == ZScoreCalculator.MeasurementType.WFA ? "Gizi" :
                currentTab == ZScoreCalculator.MeasurementType.LHFA ? "Tinggi" : "Lingkar Kepala", label));
        } else {
            binding.tvInterpretationBody.setText("Belum ada data penimbangan. Klik tombol di bawah untuk mencatat ukuran pertama anak.");
        }
    }

    private void showAddMeasurementDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        DialogAddMeasurementBinding dialogBinding = DialogAddMeasurementBinding.inflate(getLayoutInflater());
        builder.setView(dialogBinding.getRoot());

        AlertDialog dialog = builder.create();
        dialog.show();

        // Setup Datepicker
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        dialogBinding.etMeasureDate.setText(dateFormat.format(calendar.getTime()));

        dialogBinding.etMeasureDate.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                dialogBinding.etMeasureDate.setText(dateFormat.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        dialogBinding.btnSaveMeasurement.setOnClickListener(v -> {
            String date = dialogBinding.etMeasureDate.getText().toString().trim();
            String weightStr = dialogBinding.etWeight.getText().toString().trim();
            String heightStr = dialogBinding.etHeight.getText().toString().trim();
            String headStr = dialogBinding.etHead.getText().toString().trim();

            if (TextUtils.isEmpty(weightStr) || TextUtils.isEmpty(heightStr) || TextUtils.isEmpty(headStr)) {
                Toast.makeText(getContext(), "Mohon isi semua bidang dengan lengkap!", Toast.LENGTH_SHORT).show();
                return;
            }

            double weight = ZScoreCalculator.parseDoubleSafely(weightStr);
            double height = ZScoreCalculator.parseDoubleSafely(heightStr);
            double head = ZScoreCalculator.parseDoubleSafely(headStr);

            if (weight <= 0 || height <= 0 || head <= 0) {
                Toast.makeText(getContext(), "Mohon masukkan format angka yang valid (contoh: 10.5 atau 10)!", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                MeasurementEntity measurement = new MeasurementEntity(activeChildId, date, weight, height, head, "", System.currentTimeMillis());
                measurementDao.insert(measurement);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Pengukuran baru berhasil disimpan!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadGrowthChart();
                });
            }).start();
        });
    }

    private double calculateAgeInMonths(String birthDateStr, String measureDateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date birthDate = sdf.parse(birthDateStr);
            Date measureDate = sdf.parse(measureDateStr);
            long diff = measureDate.getTime() - birthDate.getTime();
            double days = diff / (1000.0 * 60 * 60 * 24);
            return days / 30.4375;
        } catch (Exception e) {
            return 0.0;
        }
    }

    private String formatAge(double ageInMonths) {
        int years = (int) (ageInMonths / 12);
        int months = (int) (ageInMonths % 12);
        if (years > 0) {
            return String.format(Locale.US, "%d Tahun %d Bulan", years, months);
        } else {
            return String.format(Locale.US, "%d Bulan", months);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
