package com.example;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HistoryFragment extends Fragment {

    private RecyclerView recyclerHistory;
    private HistoryAdapter adapter;
    private HistoryManager historyManager;
    private List<HistoryItem> allHistory = new ArrayList<>();
    private List<HistoryItem> filteredHistory = new ArrayList<>();
    private EditText editSearch;
    private MaterialButton btnClearAll, btnFilter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        recyclerHistory = view.findViewById(R.id.recycler_history);
        editSearch = view.findViewById(R.id.edit_search);
        btnClearAll = view.findViewById(R.id.btn_clear_all);
        btnFilter = view.findViewById(R.id.btn_filter);

        historyManager = new HistoryManager(requireContext());
        loadHistory();

        adapter = new HistoryAdapter(filteredHistory, new HistoryAdapter.OnHistoryClickListener() {
            @Override
            public void onDelete(HistoryItem item, int position) {
                historyManager.deleteItem(item.id);
                allHistory.remove(item);
                filteredHistory.remove(position);
                adapter.notifyItemRemoved(position);
            }
        });
        recyclerHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerHistory.setAdapter(adapter);

        setupSearch();
        btnClearAll.setOnClickListener(v -> {
            historyManager.clearAll();
            allHistory.clear();
            filteredHistory.clear();
            adapter.notifyDataSetChanged();
            Toast.makeText(requireContext(), R.string.history_cleared, Toast.LENGTH_SHORT).show();
        });

        btnFilter.setOnClickListener(v -> showFilterDialog());
    }

    private void loadHistory() {
        allHistory = historyManager.getHistory();
        filteredHistory.clear();
        filteredHistory.addAll(allHistory);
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
            filteredHistory.clear();
            filteredHistory.addAll(allHistory);
        } else {
            filteredHistory.clear();
            filteredHistory.addAll(allHistory.stream()
                    .filter(h -> h.type.toLowerCase().contains(query.toLowerCase()) || 
                                h.status.toLowerCase().contains(query.toLowerCase()) ||
                                h.date.toLowerCase().contains(query.toLowerCase()))
                    .collect(Collectors.toList()));
        }
        adapter.notifyDataSetChanged();
    }

    private void showFilterDialog() {
        String[] options = {
            getString(R.string.all), 
            getString(R.string.nav_planner), 
            getString(R.string.stopwatch), 
            getString(R.string.completed), 
            getString(R.string.stop), 
            getString(R.string.newest), 
            getString(R.string.oldest)
        };
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.filter_history)
                .setItems(options, (dialog, which) -> {
                    String selected = options[which];
                    // Using index to avoid translation issues in switch
                    applyFilterByIndex(which);
                })
                .show();
    }

    private void applyFilterByIndex(int index) {
        switch (index) {
            case 0: // All
                filteredHistory.clear();
                filteredHistory.addAll(allHistory);
                break;
            case 1: // Planner (mapped to Timer in h.type)
                filteredHistory.clear();
                filteredHistory.addAll(allHistory.stream().filter(h -> h.type.equals("Planner")).collect(Collectors.toList()));
                break;
            case 2: // Stopwatch
                filteredHistory.clear();
                filteredHistory.addAll(allHistory.stream().filter(h -> h.type.equals("Stopwatch")).collect(Collectors.toList()));
                break;
            case 3: // Completed
                filteredHistory.clear();
                filteredHistory.addAll(allHistory.stream().filter(h -> h.status.equals("Completed")).collect(Collectors.toList()));
                break;
            case 4: // Stopped
                filteredHistory.clear();
                filteredHistory.addAll(allHistory.stream().filter(h -> h.status.equals("Stopped")).collect(Collectors.toList()));
                break;
            case 5: // Newest
                filteredHistory.clear();
                filteredHistory.addAll(allHistory);
                break;
            case 6: // Oldest
                filteredHistory.clear();
                filteredHistory.addAll(allHistory);
                java.util.Collections.reverse(filteredHistory);
                break;
        }
        adapter.notifyDataSetChanged();
    }
}
