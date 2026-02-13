package com.smartbus.passengerapp;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class BusAdapter extends RecyclerView.Adapter<BusAdapter.BusViewHolder> {

    private Context context;
    private ArrayList<BusModel> list;

    // To remember what the user searched for
    private String userFrom, userTo;

    public BusAdapter(Context context, ArrayList<BusModel> list) {
        this.context = context;
        this.list = list;
    }

    public void setUserRoute(String f, String t) {
        this.userFrom = f;
        this.userTo = t;
    }

    @NonNull
    @Override
    public BusViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_bus, parent, false);
        return new BusViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BusViewHolder holder, int position) {
        BusModel bus = list.get(position);
        holder.tvBusNumber.setText(bus.getBusNumber());
        holder.tvRoute.setText(bus.getRouteName());

        // --- DISPLAY THE CALCULATED SEATS ---
        int seats = bus.getAvailableSeats();
        holder.tvSeatCount.setText(seats + " Seats Available");

        // Color Logic: Red if < 5 seats, Green otherwise
        if (seats < 5) {
            holder.tvSeatCount.setTextColor(Color.RED);
        } else {
            holder.tvSeatCount.setTextColor(Color.parseColor("#388E3C")); // Dark Green
        }

        // --- TRACK BUTTON ---
        holder.btnTrack.setOnClickListener(v -> {
            Intent intent = new Intent(context, TrackBusActivity.class);
            intent.putExtra("VEHICLE_ID", bus.getBusNumber());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        });

        // --- BOOK BUTTON (Optional) ---
        // If you want to link the booking page here:
        /*
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, BookTicketActivity.class);
            intent.putExtra("VEHICLE_ID", bus.getBusNumber());
            intent.putExtra("FROM_STOP", userFrom);
            intent.putExtra("TO_STOP", userTo);
            context.startActivity(intent);
        });
        */
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class BusViewHolder extends RecyclerView.ViewHolder {
        TextView tvBusNumber, tvRoute, tvSeatCount;
        Button btnTrack;

        public BusViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBusNumber = itemView.findViewById(R.id.tvBusNumber);
            tvRoute = itemView.findViewById(R.id.tvRouteInfo);
            tvSeatCount = itemView.findViewById(R.id.tvSeatCount); // Ensure this ID is in XML
            btnTrack = itemView.findViewById(R.id.btnTrack);
        }
    }
}