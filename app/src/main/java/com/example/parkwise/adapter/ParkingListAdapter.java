package com.example.parkwise.adapter;

import android.content.Context;
import android.content.Intent; // <-- IMPORT
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;
import android.text.util.Linkify;
import android.text.method.LinkMovementMethod;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.parkwise.R;
import com.example.parkwise.activity.BookingActivity; // <-- IMPORT
import com.example.parkwise.model.ParkingSlot;

import java.util.List;
import java.util.Locale;

public class ParkingListAdapter extends RecyclerView.Adapter<ParkingListAdapter.ParkingViewHolder> {

    private List<ParkingSlot> parkingSlotList;
    private Context context;

    public ParkingListAdapter(Context context, List<ParkingSlot> parkingSlotList) {
        this.context = context;
        this.parkingSlotList = parkingSlotList;
    }

    @NonNull
    @Override
    public ParkingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_parking_slot, parent, false);
        return new ParkingViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ParkingViewHolder holder, int position) {
        ParkingSlot currentSlot = parkingSlotList.get(position);
        holder.nameTextView.setText(currentSlot.getName());
        holder.locationTextView.setText(currentSlot.getLocation());
        Linkify.addLinks(holder.locationTextView, Linkify.MAP_ADDRESSES);

        // --- NEW: Set the MovementMethod to make the links clickable ---
        holder.locationTextView.setMovementMethod(LinkMovementMethod.getInstance());

        // --- NEW: Add Linkify to the location text view ---

        Linkify.addLinks(holder.locationTextView, Linkify.MAP_ADDRESSES);
        String priceText = String.format(Locale.getDefault(), "₹%.2f / hour", currentSlot.getPricePerHour());
        holder.priceTextView.setText(priceText);
        holder.favoriteToggle.setChecked(currentSlot.isFavorite());

        holder.favoriteToggle.setOnClickListener(v -> {
            boolean isChecked = holder.favoriteToggle.isChecked();
            currentSlot.setFavorite(isChecked);
            if (isChecked) {
                Toast.makeText(context, currentSlot.getName() + " added to favorites", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, currentSlot.getName() + " removed from favorites", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return parkingSlotList.size();
    }

    // --- MODIFICATION IS IN THE VIEWHOLDER ---
    public class ParkingViewHolder extends RecyclerView.ViewHolder {
        public TextView nameTextView, locationTextView, priceTextView;
        public ToggleButton favoriteToggle;

        public ParkingViewHolder(View view) {
            super(view);
            nameTextView = view.findViewById(R.id.text_view_slot_name);
            locationTextView = view.findViewById(R.id.text_view_slot_location);
            priceTextView = view.findViewById(R.id.text_view_slot_price);
            favoriteToggle = view.findViewById(R.id.toggle_favorite);

            // --- NEW: SET ONCLICKLISTENER FOR THE ENTIRE ITEM ---
            view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        ParkingSlot clickedSlot = parkingSlotList.get(position);

                        // Create an Intent to start BookingActivity
                        Intent intent = new Intent(context, BookingActivity.class);

                        // Pass the ID of the clicked parking slot to the next activity
                        intent.putExtra("PARKING_SLOT_ID", clickedSlot.getId());
                        intent.putExtra("PARKING_SLOT_NAME", clickedSlot.getName());

                        context.startActivity(intent);
                    }
                }
            });
        }
    }
}