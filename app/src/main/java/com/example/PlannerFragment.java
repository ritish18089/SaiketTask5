package com.example;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class PlannerFragment extends Fragment {

    private EditText editSearch;
    private RecyclerView recyclerPlanner;
    private FloatingActionButton fabAdd;

    private PlannerManager plannerManager;
    private List<PlannerActivityItem> allActivities = new ArrayList<>();
    private List<PlannerActivityItem> filteredActivities = new ArrayList<>();
    private PlannerAdapter adapter;

    private BroadcastReceiver statusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("PLANNER_STATUS_UPDATE".equals(intent.getAction())) {
                loadActivities();
                adapter.notifyDataSetChanged();
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_planner, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        editSearch = view.findViewById(R.id.edit_search);
        recyclerPlanner = view.findViewById(R.id.recycler_planner);
        fabAdd = view.findViewById(R.id.fab_add_activity);

        plannerManager = new PlannerManager(requireContext());
        loadActivities();
        setupRecyclerView();
        setupSearch();

        fabAdd.setOnClickListener(v -> showAddEditDialog(null));

        IntentFilter filter = new IntentFilter("PLANNER_STATUS_UPDATE");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requireContext().registerReceiver(statusReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            requireContext().registerReceiver(statusReceiver, filter);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        try {
            requireContext().unregisterReceiver(statusReceiver);
        } catch (Exception e) {}
    }

    private void loadActivities() {
        allActivities = plannerManager.getActivities();
        filteredActivities.clear();
        filteredActivities.addAll(allActivities);
    }

    private void setupRecyclerView() {
        adapter = new PlannerAdapter(filteredActivities, new PlannerAdapter.OnItemClickListener() {
            @Override
            public void onStartFocus(PlannerActivityItem item, int position) {
                tryToStartFocus(item);
            }
            @Override public void onEdit(PlannerActivityItem item, int position) { showAddEditDialog(item); }
            @Override public void onDelete(PlannerActivityItem item, int position) {
                plannerManager.deleteActivity(item.id);
                loadActivities();
                adapter.notifyDataSetChanged();
            }
        });
        recyclerPlanner.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerPlanner.setAdapter(adapter);
    }

    private void tryToStartFocus(PlannerActivityItem item) {
        startFocus(item);
    }

    private void startFocus(PlannerActivityItem item) {
        // 1. Clear any previous active timer session
        Intent stopIntent = new Intent(requireContext(), TimerService.class).setAction(TimerService.ACTION_STOP);
        requireContext().startService(stopIntent);

        // 2. Reset activity to original duration and status
        item.remainingSeconds = item.durationSeconds;
        item.status = "Pending";
        plannerManager.updateActivity(item);

        // 3. Set the selected activity as the current active activity
        plannerManager.setActiveActivityId(item.id);
        
        // 4. Update the notification with the newly selected activity
        Intent loadIntent = new Intent(requireContext(), TimerService.class).setAction(TimerService.ACTION_LOAD_ACTIVITY);
        requireContext().startService(loadIntent);

        // 5. Refresh the Home Screen immediately via broadcast
        Intent updateIntent = new Intent("PLANNER_STATUS_UPDATE");
        updateIntent.setPackage(requireContext().getPackageName());
        requireContext().sendBroadcast(updateIntent);

        // 6. Navigate to the Home Screen
        BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    private void setupSearch() {
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void filter(String query) {
        if (query.isEmpty()) {
            filteredActivities.clear();
            filteredActivities.addAll(allActivities);
        } else {
            filteredActivities.clear();
            filteredActivities.addAll(allActivities.stream()
                    .filter(a -> a.name.toLowerCase().contains(query.toLowerCase()))
                    .collect(Collectors.toList()));
        }
        adapter.notifyDataSetChanged();
    }

    private void showAddEditDialog(@Nullable PlannerActivityItem existingItem) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_add_activity, null);
        dialog.setContentView(view);

        TextView title = view.findViewById(R.id.text_dialog_title);
        TextInputEditText inputName = view.findViewById(R.id.input_activity_name);
        TextInputEditText inputHours = view.findViewById(R.id.input_hours);
        TextInputEditText inputMinutes = view.findViewById(R.id.input_minutes);
        TextInputEditText inputSeconds = view.findViewById(R.id.input_seconds);
        TextInputEditText inputNotes = view.findViewById(R.id.input_notes);
        ChipGroup chipGroup = view.findViewById(R.id.chip_group_category);
        MaterialButton btnSave = view.findViewById(R.id.btn_save);

        if (existingItem != null) {
            title.setText(R.string.edit_activity);
            inputName.setText(existingItem.name);
            inputHours.setText(String.valueOf(existingItem.durationSeconds / 3600));
            inputMinutes.setText(String.valueOf((existingItem.durationSeconds % 3600) / 60));
            inputSeconds.setText(String.valueOf(existingItem.durationSeconds % 60));
            inputNotes.setText(existingItem.notes);
        } else {
            title.setText(R.string.add_activity);
        }

        btnSave.setOnClickListener(v -> {
            String name = inputName.getText().toString();
            int h = inputHours.getText().toString().isEmpty() ? 0 : Integer.parseInt(inputHours.getText().toString());
            int m = inputMinutes.getText().toString().isEmpty() ? 0 : Integer.parseInt(inputMinutes.getText().toString());
            int s = inputSeconds.getText().toString().isEmpty() ? 0 : Integer.parseInt(inputSeconds.getText().toString());
            
            // Validation: Clamping values to specified ranges
            if (h > 23) h = 23;
            if (m > 59) m = 59;
            if (s > 59) s = 59;

            long duration = (h * 3600L) + (m * 60L) + s;
            
            if (name.isEmpty() || duration == 0) return;

            String category = getString(R.string.cat_custom);
            int chipId = chipGroup.getCheckedChipId();
            if (chipId != -1) {
                category = ((Chip) view.findViewById(chipId)).getText().toString();
            }

            if (existingItem != null) {
                existingItem.name = name;
                existingItem.durationSeconds = duration;
                existingItem.remainingSeconds = duration;
                existingItem.category = category;
                existingItem.notes = inputNotes.getText().toString();
                plannerManager.updateActivity(existingItem);
            } else {
                PlannerActivityItem newItem = new PlannerActivityItem();
                newItem.id = UUID.randomUUID().toString();
                newItem.name = name;
                newItem.durationSeconds = duration;
                newItem.remainingSeconds = duration;
                newItem.category = category;
                newItem.notes = inputNotes.getText().toString();
                plannerManager.addActivity(newItem);
            }
            loadActivities();
            adapter.notifyDataSetChanged();
            dialog.dismiss();
        });
        dialog.show();
    }
}
