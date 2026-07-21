package com.example.findit;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class LostItemAdapter extends ArrayAdapter<LostItem> {

    private Activity context;
    private List<LostItem> lostItemList;

    public LostItemAdapter(Activity context, List<LostItem> lostItemList) {
        super(context, R.layout.item_lost, lostItemList);
        this.context = context;
        this.lostItemList = lostItemList;
    }

    @NonNull
    @Override
    public View getView(int position,
                        @Nullable View convertView,
                        @NonNull ViewGroup parent) {

        LayoutInflater inflater = context.getLayoutInflater();

        View listViewItem = inflater.inflate(
                R.layout.item_lost,
                null,
                true
        );

        TextView txtItemName = listViewItem.findViewById(R.id.txtItemName);
        TextView txtCategory = listViewItem.findViewById(R.id.txtCategory);
        TextView txtLocation = listViewItem.findViewById(R.id.txtLocation);
        TextView txtStatus = listViewItem.findViewById(R.id.txtStatus);

        LostItem lostItem = lostItemList.get(position);

        txtItemName.setText("Item : " + lostItem.getItemName());
        txtCategory.setText("Category : " + lostItem.getCategory());
        txtLocation.setText("Location : " + lostItem.getLocation());

        if ("RETURNED".equals(lostItem.getStatus())) {

            txtStatus.setText("🟢 RETURNED");

        } else if ("FOUND".equals(lostItem.getStatus())) {

            txtStatus.setText("🟡 FOUND");

        } else {

            txtStatus.setText("🔴 LOST");

        }

        return listViewItem;
    }
}