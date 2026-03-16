package com.yourname.pinit.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import com.yourname.pinit.R;
import com.yourname.pinit.adapters.PinAdapter;
import com.yourname.pinit.models.Pin;
import java.util.*;

public class SavedPinsTabFragment extends Fragment {
    RecyclerView recyclerSavedPins;
    TextView tvEmpty;
    PinAdapter pinAdapter;
    List<Pin> pinList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_saved_pins_tab, container, false);
        recyclerSavedPins = view.findViewById(R.id.recyclerSavedPins);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        recyclerSavedPins.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        pinAdapter = new PinAdapter(getContext(), pinList);
        recyclerSavedPins.setAdapter(pinAdapter);
        loadSavedPins();
        return view;
    }

    private void loadSavedPins() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("saved").document(uid).collection("pins")
            .orderBy("savedAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener(snap -> {
                for (DocumentSnapshot savedDoc : snap.getDocuments()) {
                    String pinId = savedDoc.getString("pinId");
                    if (pinId != null) {
                        db.collection("pins").document(pinId).get()
                            .addOnSuccessListener(pinDoc -> {
                                Pin pin = pinDoc.toObject(Pin.class);
                                if (pin != null) {
                                    pin.setPinId(pinDoc.getId());
                                    pinList.add(pin);
                                    pinAdapter.notifyDataSetChanged();
                                }
                                tvEmpty.setVisibility(pinList.isEmpty() ? View.VISIBLE : View.GONE);
                            });
                    }
                }
                if (snap.isEmpty()) tvEmpty.setVisibility(View.VISIBLE);
            });
    }
}
