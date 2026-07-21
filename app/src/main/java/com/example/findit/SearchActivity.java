package com.example.findit;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.content.Intent;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DatabaseError;

import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity {

    EditText etSearch;
    // Declare Button
    Button btnSearch, btnBack;
    ListView listViewItems;



    DatabaseReference databaseLostItems;

    ArrayList<LostItem> lostItemList;
    LostItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);

        // Connect XML
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        listViewItems = findViewById(R.id.listViewItems);
        btnBack = findViewById(R.id.btnBack);

        // Firebase Reference
        databaseLostItems = FirebaseDatabase.getInstance().getReference("LostItems");

        // ArrayList
        lostItemList = new ArrayList<>();

        // Adapter
        adapter = new LostItemAdapter(this, lostItemList);

        listViewItems.setAdapter(adapter);

        // Display all items
        loadItems();

        // Search Button
        btnSearch.setOnClickListener(v -> {

            String keyword = etSearch.getText().toString().trim().toLowerCase();

            searchItem(keyword);

        });

        // Open Item Details when item is clicked
        listViewItems.setOnItemClickListener((parent, view, position, id) -> {

            LostItem selectedItem = lostItemList.get(position);

            Intent intent = new Intent(SearchActivity.this,
                    ItemDetailsActivity.class);

            intent.putExtra("itemName", selectedItem.getItemName());
            intent.putExtra("category", selectedItem.getCategory());
            intent.putExtra("location", selectedItem.getLocation());
            intent.putExtra("dateLost", selectedItem.getDateLost());
            intent.putExtra("description", selectedItem.getDescription());
            intent.putExtra("contactNumber", selectedItem.getContactNumber());
            intent.putExtra("imagePath", selectedItem.getImagePath());
            intent.putExtra("itemId", selectedItem.getItemId());

            startActivity(intent);

        });

        // Back Button
        btnBack.setOnClickListener(v -> {
            finish();
        });
    }

    private void loadItems() {

        databaseLostItems.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                lostItemList.clear();

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {

                    LostItem item = dataSnapshot.getValue(LostItem.class);

                    lostItemList.add(item);

                }

                adapter.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(DatabaseError error) {

            }
        });

    }

    private void searchItem(String keyword) {

        databaseLostItems.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                lostItemList.clear();

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {

                    LostItem item = dataSnapshot.getValue(LostItem.class);

                    if (item != null &&
                            item.getItemName().toLowerCase().contains(keyword)) {

                        lostItemList.add(item);

                    }

                }

                adapter.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(DatabaseError error) {

            }
        });

    }
}