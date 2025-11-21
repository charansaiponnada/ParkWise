package com.example.parkwise.fragment;

import android.database.Cursor;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.parkwise.R;
import com.example.parkwise.adapter.ParkingListAdapter;
import com.example.parkwise.data.DatabaseHelper;
import com.example.parkwise.model.ParkingSlot;

import java.util.ArrayList;
import java.util.List;

public class ParkingListFragment extends Fragment {

    private RecyclerView recyclerView;
    private ParkingListAdapter adapter;
    private List<ParkingSlot> parkingSlotList;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_parking_list, container, false);

        // Initialization
        recyclerView = view.findViewById(R.id.recycler_view_parking_slots);
        dbHelper = DatabaseHelper.getInstance(getActivity());
        parkingSlotList = new ArrayList<>();

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        adapter = new ParkingListAdapter(getActivity(), parkingSlotList);
        recyclerView.setAdapter(adapter);

        // Load data from the database
        loadParkingSlots();

        return view;
    }

    private void loadParkingSlots() {
        // Clear the list before loading new data
        parkingSlotList.clear();

        Cursor cursor = dbHelper.getAllParkingSlots();

        if (cursor != null && cursor.moveToFirst()) {
            // Get column indices from the database helper constants
            int idIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ID);
            int nameIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SLOT_NAME);
            int locationIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SLOT_LOCATION);
            int priceIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SLOT_PRICE);
            int favoriteIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SLOT_IS_FAVORITE);

            do {
                // Extract data from the cursor row
                long id = cursor.getLong(idIndex);
                String name = cursor.getString(nameIndex);
                String location = cursor.getString(locationIndex);
                double price = cursor.getDouble(priceIndex);
                boolean isFavorite = cursor.getInt(favoriteIndex) == 1;

                // Create a new ParkingSlot object and add it to the list
                parkingSlotList.add(new ParkingSlot(id, name, location, price, isFavorite));

            } while (cursor.moveToNext());

            cursor.close();
        }

        // Notify the adapter that the data has changed, so it can refresh the list
        adapter.notifyDataSetChanged();
    }
}