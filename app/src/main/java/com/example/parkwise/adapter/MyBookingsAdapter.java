package com.example.parkwise.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.parkwise.R;
import com.example.parkwise.activity.BookingDetailsActivity;
import com.example.parkwise.model.BookingDetails;

import java.util.List;

public class MyBookingsAdapter extends RecyclerView.Adapter<MyBookingsAdapter.BookingViewHolder> {

    private final List<BookingDetails> bookingDetailsList;
    private final Context context;

    public MyBookingsAdapter(Context context, List<BookingDetails> bookingDetailsList) {
        this.context = context;
        this.bookingDetailsList = bookingDetailsList;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        BookingDetails currentBooking = bookingDetailsList.get(position);
        holder.slotName.setText(currentBooking.getSlotName());
        holder.bookingDate.setText("Date: " + currentBooking.getDate());
        String timeRange = "Time: " + currentBooking.getStartTime() + " - " + currentBooking.getEndTime();
        holder.bookingTime.setText(timeRange);
    }

    @Override
    public int getItemCount() {
        return bookingDetailsList.size();
    }

    // MODIFIED THE VIEWHOLDER TO BE CLICKABLE
    public class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView slotName, bookingDate, bookingTime;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            slotName = itemView.findViewById(R.id.text_view_booking_slot_name);
            bookingDate = itemView.findViewById(R.id.text_view_booking_date);
            bookingTime = itemView.findViewById(R.id.text_view_booking_time);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    BookingDetails clickedBooking = bookingDetailsList.get(position);

                    Intent intent = new Intent(context, BookingDetailsActivity.class);
                    intent.putExtra("BOOKING_DETAILS", clickedBooking); // Pass the whole object
                    context.startActivity(intent);
                }
            });
        }
    }
}