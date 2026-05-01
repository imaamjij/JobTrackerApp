package com.jobtraker.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.jobtraker.R;
import com.jobtraker.model.JobApplication;
import com.jobtraker.viewmodel.JobViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddJobActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "extra_id";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_COMPANY = "extra_company";
    public static final String EXTRA_DATE = "extra_date";
    public static final String EXTRA_STATUS = "extra_status";

    private TextInputEditText jobTitleInput;
    private TextInputEditText companyNameInput;
    private TextInputEditText dateAppliedInput;
    private Spinner statusSpinner;
    private JobViewModel jobViewModel;

    private int editingId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_job);

        MaterialToolbar toolbar = findViewById(R.id.addJobToolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_close_clear_cancel);
        toolbar.setNavigationOnClickListener(v -> finish());

        jobTitleInput = findViewById(R.id.jobTitleInput);
        companyNameInput = findViewById(R.id.companyNameInput);
        dateAppliedInput = findViewById(R.id.dateAppliedInput);
        statusSpinner = findViewById(R.id.statusSpinner);
        MaterialButton saveButton = findViewById(R.id.saveJobButton);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.status_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(adapter);

        jobViewModel = new ViewModelProvider(this).get(JobViewModel.class);

        dateAppliedInput.setOnClickListener(v -> showDatePicker());

        if (getIntent() != null && getIntent().hasExtra(EXTRA_ID)) {
            editingId = getIntent().getIntExtra(EXTRA_ID, -1);
            String title = getIntent().getStringExtra(EXTRA_TITLE);
            String company = getIntent().getStringExtra(EXTRA_COMPANY);
            String date = getIntent().getStringExtra(EXTRA_DATE);
            String status = getIntent().getStringExtra(EXTRA_STATUS);

            jobTitleInput.setText(title);
            companyNameInput.setText(company);
            dateAppliedInput.setText(date);
            setSpinnerSelection(status);
            toolbar.setTitle(R.string.edit_job);
            saveButton.setText(R.string.update);
        }

        saveButton.setOnClickListener(v -> saveJob());
    }

    private void setSpinnerSelection(String status) {
        if (status == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) statusSpinner.getAdapter();
        int position = adapter.getPosition(status);
        if (position >= 0) {
            statusSpinner.setSelection(position);
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    Calendar picked = Calendar.getInstance();
                    picked.set(year, month, dayOfMonth);
                    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    dateAppliedInput.setText(formatter.format(picked.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void saveJob() {
        String title = safeText(jobTitleInput);
        String company = safeText(companyNameInput);
        String date = safeText(dateAppliedInput);
        String status = statusSpinner.getSelectedItem() != null
                ? statusSpinner.getSelectedItem().toString()
                : "";

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(company)
                || TextUtils.isEmpty(date) || TextUtils.isEmpty(status)) {
            Toast.makeText(this, R.string.validation_error, Toast.LENGTH_SHORT).show();
            return;
        }

        if (editingId >= 0) {
            JobApplication jobApplication = new JobApplication(editingId, title, company, date, status);
            jobViewModel.update(jobApplication);
            Toast.makeText(this, R.string.toast_updated, Toast.LENGTH_SHORT).show();
        } else {
            JobApplication jobApplication = new JobApplication(title, company, date, status);
            jobViewModel.insert(jobApplication);
            Toast.makeText(this, R.string.toast_saved, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private String safeText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
