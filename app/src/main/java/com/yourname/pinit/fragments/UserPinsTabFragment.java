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

public class UserPinsTabFragment extends Fragment {
    RecyclerView recycler;
    TextView tvEmpty;
    PinAdapter adapter;
    List<Pin> pinList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_saved_pins_tab, container, false);
        recycler = view.findViewById(R.id.recyclerSavedPins);
        tvEmpty  = view.findViewById(R.id.tvEmpty);
        recycler.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        adapter = new PinAdapter(getContext(), pinList);
        recycler.setAdapter(adapter);
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("pins")
            .whereEqualTo("userId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get().addOnSuccessListener(snap -> {
                pinList.clear();
                for (DocumentSnapshot doc : snap.getDocuments()) {
                    Pin p = doc.toObject(Pin.class);
                    if (p != null) { p.setPinId(doc.getId()); pinList.add(p); }
                }
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(pinList.isEmpty() ? View.VISIBLE : View.GONE);
                if (pinList.isEmpty()) tvEmpty.setText("No pins yet.\nTap + to create your first pin!");
            });
        return view;
    }
}
