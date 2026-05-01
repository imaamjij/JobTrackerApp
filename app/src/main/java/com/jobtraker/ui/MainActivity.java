package com.jobtraker.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.ItemTouchHelper;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.snackbar.Snackbar;
import com.jobtraker.R;
import com.jobtraker.adapter.JobAdapter;
import com.jobtraker.model.JobApplication;
import com.jobtraker.viewmodel.JobViewModel;

import java.util.List;

public class MainActivity extends AppCompatActivity implements JobAdapter.JobActionListener {
    private JobViewModel jobViewModel;
    private JobAdapter jobAdapter;
    private TextView emptyStateText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply theme preference before setting content view
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        boolean darkMode = prefs.getBoolean("dark_mode", false);
        AppCompatDelegate.setDefaultNightMode(darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.mainToolbar);
        setSupportActionBar(toolbar);

        // Theme switch in toolbar
        SwitchMaterial themeSwitch = toolbar.findViewById(R.id.themeSwitch);
        if (themeSwitch != null) {
            themeSwitch.setChecked(darkMode);
            themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("dark_mode", isChecked);
                editor.apply();
                AppCompatDelegate.setDefaultNightMode(isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
                recreate();
            });
        }

        emptyStateText = findViewById(R.id.emptyStateText);
        TextInputEditText searchInput = findViewById(R.id.searchInput);
        Spinner statusFilterSpinner = findViewById(R.id.statusFilterSpinner);
        Spinner sortSpinner = findViewById(R.id.sortSpinner);
        RecyclerView recyclerView = findViewById(R.id.jobRecyclerView);
        FloatingActionButton fab = findViewById(R.id.addJobFab);

        jobAdapter = new JobAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(jobAdapter);
        recyclerView.setItemAnimator(new DefaultItemAnimator());

        // Swipe-to-delete with undo
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int pos = viewHolder.getAdapterPosition();
                JobApplication job = jobAdapter.getJobAt(pos);
                if (job == null) return;
                jobViewModel.delete(job);
                Snackbar.make(recyclerView, R.string.toast_deleted, Snackbar.LENGTH_LONG)
                        .setAction(R.string.undo, v -> jobViewModel.insert(job))
                        .show();
            }
        };
        new ItemTouchHelper(simpleCallback).attachToRecyclerView(recyclerView);

        jobViewModel = new ViewModelProvider(this).get(JobViewModel.class);
        jobViewModel.getVisibleJobs().observe(this, this::updateList);

        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(
                this, R.array.status_filter_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusFilterSpinner.setAdapter(statusAdapter);

        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                this, R.array.sort_array, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(sortAdapter);

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                jobViewModel.setSearchQuery(s == null ? "" : s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        statusFilterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String value = parent.getItemAtPosition(position).toString();
                jobViewModel.setStatusFilter(value);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                jobViewModel.setStatusFilter("All");
            }
        });

        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String value = parent.getItemAtPosition(position).toString();
                jobViewModel.setSortOption(value);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                jobViewModel.setSortOption("Date (Newest)");
            }
        });

        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddJobActivity.class);
            startActivity(intent);
        });
    }

    private void updateList(List<JobApplication> jobs) {
        jobAdapter.setJobs(jobs);
        if (jobs == null || jobs.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
        } else {
            emptyStateText.setVisibility(View.GONE);
        }
    }

    @Override
    public void onEdit(JobApplication jobApplication) {
        Intent intent = new Intent(MainActivity.this, AddJobActivity.class);
        intent.putExtra(AddJobActivity.EXTRA_ID, jobApplication.getId());
        intent.putExtra(AddJobActivity.EXTRA_TITLE, jobApplication.getJobTitle());
        intent.putExtra(AddJobActivity.EXTRA_COMPANY, jobApplication.getCompanyName());
        intent.putExtra(AddJobActivity.EXTRA_DATE, jobApplication.getDateApplied());
        intent.putExtra(AddJobActivity.EXTRA_STATUS, jobApplication.getStatus());
        startActivity(intent);
    }

    @Override
    public void onDelete(JobApplication jobApplication) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_job_title)
                .setMessage(R.string.delete_job_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    jobViewModel.delete(jobApplication);
                    Toast.makeText(this, R.string.toast_deleted, Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
