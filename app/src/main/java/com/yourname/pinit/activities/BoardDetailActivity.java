package com.yourname.pinit.activities;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.*;
import com.yourname.pinit.R;
import com.yourname.pinit.adapters.PinAdapter;
import com.yourname.pinit.models.Pin;
import java.util.*;

public class BoardDetailActivity extends AppCompatActivity {
    RecyclerView recyclerPins;
    TextView tvBoardName;
    ImageButton btnBack;
    PinAdapter pinAdapter;
    List<Pin> pinList = new ArrayList<>();
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_board_detail);
        db           = FirebaseFirestore.getInstance();
        tvBoardName  = findViewById(R.id.tvBoardName);
        recyclerPins = findViewById(R.id.recyclerPins);
        btnBack      = findViewById(R.id.btnBack);
        String boardName = getIntent().getStringExtra("boardName");
        String userId    = getIntent().getStringExtra("userId");
        tvBoardName.setText(boardName != null ? boardName : "Board");
        btnBack.setOnClickListener(v -> finish());
        recyclerPins.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        pinAdapter = new PinAdapter(this, pinList);
        recyclerPins.setAdapter(pinAdapter);
        loadSavedPins(userId);
    }

    private void loadSavedPins(String userId) {
        if (userId == null) return;
        db.collection("saved").document(userId).collection("pins").get()
            .addOnSuccessListener(snap -> {
                for (DocumentSnapshot s : snap.getDocuments()) {
                    String pid = s.getString("pinId");
                    if (pid != null) db.collection("pins").document(pid).get()
                        .addOnSuccessListener(doc -> {
                            Pin pin = doc.toObject(Pin.class);
                            if (pin != null) { pin.setPinId(doc.getId()); pinList.add(pin); pinAdapter.notifyDataSetChanged(); }
                        });
                }
            });
    }
}
