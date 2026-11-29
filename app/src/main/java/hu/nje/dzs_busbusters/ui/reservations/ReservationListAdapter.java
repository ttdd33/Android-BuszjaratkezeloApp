package hu.nje.dzs_busbusters.ui.reservations;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import hu.nje.dzs_busbusters.R;
import hu.nje.dzs_busbusters.data.entities.ReservationWithRoute;
import hu.nje.dzs_busbusters.util.DateUtils;

//"Saját foglalásaim" lista adapter
public class ReservationListAdapter extends ListAdapter<ReservationWithRoute, ReservationListAdapter.ReservationViewHolder> {

    public interface OnReservationClickListener {
        void onReservationClick(ReservationWithRoute reservation);
        void onCancelClick(ReservationWithRoute reservation);
    }

    private final OnReservationClickListener listener;
    private boolean cancelEnabled = true;

    public ReservationListAdapter(OnReservationClickListener listener) {
        super(new DiffUtil.ItemCallback<ReservationWithRoute>() {
            @Override
            public boolean areItemsTheSame(@NonNull ReservationWithRoute oldItem, @NonNull ReservationWithRoute newItem) {
                return oldItem.getReservationId().equals(newItem.getReservationId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull ReservationWithRoute oldItem, @NonNull ReservationWithRoute newItem) {
                return oldItem.getTravelDate().equals(newItem.getTravelDate())
                        && oldItem.getRouteName().equals(newItem.getRouteName());
            }
        });
        this.listener = listener;
    }

    //Aktuális fülön "Mégse" gomb
    public void setCancelEnabled(boolean cancelEnabled) {
        if (this.cancelEnabled != cancelEnabled) {
            this.cancelEnabled = cancelEnabled;
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reservation, parent, false);
        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservationViewHolder holder, int position) {
        holder.bind(getItem(position), listener, cancelEnabled);
    }

    static class ReservationViewHolder extends RecyclerView.ViewHolder {
        private final TextView dateTextView;
        private final ImageView busImageView;
        private final TextView nameTextView;
        private final TextView timeTextView;
        private final TextView plateTextView;
        private final Button cancelButton;

        ReservationViewHolder(@NonNull View itemView) {
            super(itemView);
            dateTextView = itemView.findViewById(R.id.reservationDateTextView);
            busImageView = itemView.findViewById(R.id.reservationBusImageView);
            nameTextView = itemView.findViewById(R.id.reservationRouteTextView);
            timeTextView = itemView.findViewById(R.id.reservationTimeTextView);
            plateTextView = itemView.findViewById(R.id.reservationPlateTextView);
            cancelButton = itemView.findViewById(R.id.cancelReservationButton);
        }

        void bind(ReservationWithRoute item, OnReservationClickListener listener, boolean cancelEnabled) {
            dateTextView.setText(DateUtils.formatLong(item.getTravelDate()));
            Glide.with(itemView).load(R.drawable.bus_icon).into(busImageView);
            nameTextView.setText(item.getRouteName());
            timeTextView.setText(item.getTimeRange());
            plateTextView.setText("Rendszám: " + item.getPlateNumber());

            cancelButton.setVisibility(cancelEnabled ? View.VISIBLE : View.GONE);
            cancelButton.setOnClickListener(v -> listener.onCancelClick(item));
            itemView.setOnClickListener(v -> listener.onReservationClick(item));
        }
    }
}
