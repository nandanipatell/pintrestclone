package com.yourname.pinit.fragments;

import android.os.Bundle;
import android.view.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.*;
import com.yourname.pinit.R;
import com.yourname.pinit.adapters.PinAdapter;
import com.yourname.pinit.models.Pin;
import java.util.*;

public class HomeFragment extends Fragment {
    RecyclerView recyclerPins;
    SwipeRefreshLayout swipeRefresh;
    ChipGroup chipGroupHome;
    PinAdapter pinAdapter;
    List<Pin> pinList = new ArrayList<>();
    FirebaseFirestore db;
    String[] categories = {"All", "Food", "Travel", "Fashion", "Art", "Home", "DIY", "Fitness", "Nature"};

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        db           = FirebaseFirestore.getInstance();
        recyclerPins = view.findViewById(R.id.recyclerPins);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        chipGroupHome = view.findViewById(R.id.chipGroupHome);
        recyclerPins.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        pinAdapter = new PinAdapter(getContext(), pinList);
        recyclerPins.setAdapter(pinAdapter);

        // Add filter chips
        for (int i = 0; i < categories.length; i++) {
            Chip chip = new Chip(requireContext());
            chip.setText(categories[i]);
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            chip.setChipBackgroundColorResource(R.color.chip_selector);
            chip.setTextColor(getResources().getColorStateList(R.color.chip_text_selector, null));
            chip.setChipStrokeColorResource(R.color.border_gray);
            chip.setChipStrokeWidth(1f);
            final String cat = categories[i];
            chip.setOnClickListener(v -> {
                if (cat.equals("All")) loadPins(null);
                else loadPins(cat);
            });
            chipGroupHome.addView(chip);
        }

        swipeRefresh.setColorSchemeResources(R.color.pinterest_red);
        swipeRefresh.setOnRefreshListener(() -> loadPins(null));
        loadPins(null);
        return view;
    }

    private void loadPins(String category) {
        Query query = db.collection("pins").orderBy("createdAt", Query.Direction.DESCENDING).limit(60);
        if (category != null) query = db.collection("pins").whereArrayContains("tags", category.toLowerCase()).limit(60);
        query.addSnapshotListener((value, error) -> {
            if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
            if (error != null || value == null) return;
            pinList.clear();
            for (DocumentSnapshot doc : value.getDocuments()) {
                Pin pin = doc.toObject(Pin.class);
                if (pin != null) { pin.setPinId(doc.getId()); pinList.add(pin); }
            }
            pinAdapter.notifyDataSetChanged();
        });
    }
}
