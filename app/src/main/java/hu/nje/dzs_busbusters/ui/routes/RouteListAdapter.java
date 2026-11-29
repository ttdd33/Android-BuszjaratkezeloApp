package hu.nje.dzs_busbusters.ui.routes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import hu.nje.dzs_busbusters.R;
import hu.nje.dzs_busbusters.data.entities.Route;
import hu.nje.dzs_busbusters.data.entities.RouteWithReserved;

// A járatlista RecyclerView adaptere (a tanári StudentListAdapter mintájára ListAdapter + DiffUtil).
public class RouteListAdapter extends ListAdapter<RouteWithReserved, RouteListAdapter.RouteViewHolder> {

    // A két gomb eseményeit a Fragment kezeli, az adapter csak továbbítja őket.
    public interface OnRouteClickListener {
        void onDetailsClick(RouteWithReserved route);
        void onReserveClick(RouteWithReserved route);
    }

    private final OnRouteClickListener listener;

    public RouteListAdapter(OnRouteClickListener listener) {
        super(new DiffUtil.ItemCallback<RouteWithReserved>() {
            @Override
            public boolean areItemsTheSame(@NonNull RouteWithReserved oldItem, @NonNull RouteWithReserved newItem) {
                return oldItem.getRoute().getId().equals(newItem.getRoute().getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull RouteWithReserved oldItem, @NonNull RouteWithReserved newItem) {
                return oldItem.getReservedCount() == newItem.getReservedCount()
                        && oldItem.getRoute().getName().equals(newItem.getRoute().getName());
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public RouteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_route, parent, false);
        return new RouteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RouteViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class RouteViewHolder extends RecyclerView.ViewHolder {
        private final ImageView busImageView;
        private final TextView nameTextView;
        private final TextView timeTextView;
        private final TextView capacityTextView;
        private final TextView reservedTextView;
        private final Button detailsButton;
        private final Button reserveButton;

        RouteViewHolder(@NonNull View itemView) {
            super(itemView);
            busImageView = itemView.findViewById(R.id.routeBusImageView);
            nameTextView = itemView.findViewById(R.id.routeNameTextView);
            timeTextView = itemView.findViewById(R.id.routeTimeTextView);
            capacityTextView = itemView.findViewById(R.id.routeCapacityTextView);
            reservedTextView = itemView.findViewById(R.id.routeReservedTextView);
            detailsButton = itemView.findViewById(R.id.detailsButton);
            reserveButton = itemView.findViewById(R.id.reserveButton);
        }

        void bind(RouteWithReserved item, OnRouteClickListener listener) {
            Route route = item.getRoute();

            Glide.with(itemView).load(R.drawable.bus_icon).into(busImageView);
            nameTextView.setText(route.getName());
            timeTextView.setText(route.getTimeRange());
            capacityTextView.setText(route.getCapacity() + " férőhely");
            reservedTextView.setText(item.getReservedCount() + " foglalt");

            // Betelt járatnál pirossal jelezzük a foglaltságot
            int color = item.isFull() ? R.color.red : R.color.gray_text;
            reservedTextView.setTextColor(ContextCompat.getColor(itemView.getContext(), color));

            detailsButton.setOnClickListener(v -> listener.onDetailsClick(item));
            reserveButton.setOnClickListener(v -> listener.onReserveClick(item));
        }
    }
}
