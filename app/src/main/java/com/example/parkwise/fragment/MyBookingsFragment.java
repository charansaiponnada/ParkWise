package com.example.parkwise.fragment;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.parkwise.R;
import com.example.parkwise.adapter.MyBookingsAdapter;
import com.example.parkwise.data.DatabaseHelper;
import com.example.parkwise.data.SessionManager;
import com.example.parkwise.model.BookingDetails;

import java.util.ArrayList;
import java.util.List;

public class MyBookingsFragment extends Fragment {

    private RecyclerView recyclerView;
    private MyBookingsAdapter adapter;
    private List<BookingDetails> bookingDetailsList;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Change the layout being inflated to our new list layout
        View view = inflater.inflate(R.layout.fragment_parking_list, container, false); // Reusing the list layout

        // Initialization
        recyclerView = view.findViewById(R.id.recycler_view_parking_slots);
        dbHelper = DatabaseHelper.getInstance(getActivity());
        sessionManager = new SessionManager(getActivity());
        bookingDetailsList = new ArrayList<>();

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        adapter = new MyBookingsAdapter(getActivity(), bookingDetailsList);
        recyclerView.setAdapter(adapter);

        // Load the user's bookings from the database
        loadUserBookings();

        return view;
    }

    private void loadUserBookings() {
        bookingDetailsList.clear();
        long userId = sessionManager.getUserId();

        if (userId != -1) {
            Cursor cursor = dbHelper.getBookingsForUser(userId);
            if (cursor != null && cursor.moveToFirst()) {
                // Get column indices
                int idIndex = cursor.getColumnIndex("booking_id");
                int nameIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SLOT_NAME);
                int locationIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_SLOT_LOCATION);
                int dateIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_BOOKING_DATE);
                int startIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_BOOKING_START_TIME);
                int endIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_BOOKING_END_TIME);

                do {
                    long id = cursor.getLong(idIndex);
                    String name = cursor.getString(nameIndex);
                    String location = cursor.getString(locationIndex);
                    String date = cursor.getString(dateIndex);
                    String startTime = cursor.getString(startIndex);
                    String endTime = cursor.getString(endIndex);

                    bookingDetailsList.add(new BookingDetails(id, name, location, date, startTime, endTime));
                } while (cursor.moveToNext());

                cursor.close();
            }
        }

        adapter.notifyDataSetChanged();
    }
}