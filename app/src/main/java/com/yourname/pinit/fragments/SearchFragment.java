package com.yourname.pinit.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.EditText;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.*;
import com.yourname.pinit.R;
import com.yourname.pinit.adapters.PinAdapter;
import com.yourname.pinit.models.Pin;
import java.util.*;

public class SearchFragment extends Fragment {
    EditText etSearch;
    RecyclerView recyclerSearch;
    ChipGroup chipGroup;
    PinAdapter pinAdapter;
    List<Pin> pinList = new ArrayList<>();
    FirebaseFirestore db;
    String[] categories = {"Nature","Food","Travel","Fashion","Art","Home Decor","DIY","Fitness","Quotes","Tech"};

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);
        db            = FirebaseFirestore.getInstance();
        etSearch      = view.findViewById(R.id.etSearch);
        recyclerSearch = view.findViewById(R.id.recyclerSearch);
        chipGroup     = view.findViewById(R.id.chipGroup);
        recyclerSearch.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        pinAdapter = new PinAdapter(getContext(), pinList);
        recyclerSearch.setAdapter(pinAdapter);

        for (String cat : categories) {
            Chip chip = new Chip(requireContext());
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_selector);
            chip.setTextColor(getResources().getColorStateList(R.color.chip_text_selector, null));
            chip.setChipStrokeColorResource(R.color.border_gray);
            chip.setChipStrokeWidth(1f);
            chip.setOnClickListener(v -> searchPins(cat));
            chipGroup.addView(chip);
        }

        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { searchPins(s.toString().trim()); }
            public void afterTextChanged(Editable s) {}
        });

        loadAllPins();
        return view;
    }

    private void loadAllPins() {
        db.collection("pins").orderBy("createdAt", Query.Direction.DESCENDING).limit(60).get()
            .addOnSuccessListener(snap -> {
                pinList.clear();
                for (DocumentSnapshot doc : snap.getDocuments()) {
                    Pin p = doc.toObject(Pin.class);
                    if (p != null) { p.setPinId(doc.getId()); pinList.add(p); }
                }
                pinAdapter.notifyDataSetChanged();
            });
    }

    private void searchPins(String query) {
        if (query.isEmpty()) { loadAllPins(); return; }
        db.collection("pins").orderBy("title").startAt(query).endAt(query + "\uf8ff").get()
            .addOnSuccessListener(snap -> {
                pinList.clear();
                for (DocumentSnapshot doc : snap.getDocuments()) {
                    Pin p = doc.toObject(Pin.class);
                    if (p != null) { p.setPinId(doc.getId()); pinList.add(p); }
                }
                pinAdapter.notifyDataSetChanged();
            });
    }
}
