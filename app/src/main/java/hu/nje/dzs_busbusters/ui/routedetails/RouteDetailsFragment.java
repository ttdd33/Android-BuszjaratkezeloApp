package hu.nje.dzs_busbusters.ui.routedetails;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;

import hu.nje.dzs_busbusters.R;
import hu.nje.dzs_busbusters.data.BusDatabase;
import hu.nje.dzs_busbusters.data.ReservationService;
import hu.nje.dzs_busbusters.data.entities.Route;
import hu.nje.dzs_busbusters.ui.common.DialogHelper;
import hu.nje.dzs_busbusters.util.DateUtils;
import hu.nje.dzs_busbusters.util.SessionManager;

// Egy járat részletes nézete (4. képernyő a terveken).
public class RouteDetailsFragment extends Fragment {

    private String routeId;
    private String selectedDate;
    private Route currentRoute;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_route_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // A listából átadott adatok
        Bundle bundle = requireArguments();
        routeId = bundle.getString("routeId");
        selectedDate = bundle.getString("selectedDate");

        ImageView busImageView = view.findViewById(R.id.detailBusImageView);
        TextView detailRouteName = view.findViewById(R.id.detailRouteName);
        TextView detailDate = view.findViewById(R.id.detailDate);
        TextView detailTime = view.findViewById(R.id.detailTime);
        TextView detailPlate = view.findViewById(R.id.detailPlate);
        TextView detailCapacity = view.findViewById(R.id.detailCapacity);
        TextView detailReserved = view.findViewById(R.id.detailReserved);
        TextView detailStops = view.findViewById(R.id.detailStops);
        Button reserveButton = view.findViewById(R.id.detailReserveButton);

        Glide.with(this).load(R.drawable.bus_icon).into(busImageView);
        detailDate.setText(DateUtils.formatLong(selectedDate));

        // A járat adatai az adatbázisból (LiveData: foglalás után a foglaltság is frissül)
        BusDatabase.getDatabase(requireContext()).routeDao()
                .getRouteForDate(routeId, selectedDate)
                .observe(getViewLifecycleOwner(), item -> {
                    if (item == null) {
                        return;
                    }
                    currentRoute = item.getRoute();
                    detailRouteName.setText(currentRoute.getName());
                    detailTime.setText(currentRoute.getTimeRange());
                    detailPlate.setText(currentRoute.getPlateNumber());
                    detailCapacity.setText(currentRoute.getCapacity() + " fő");
                    detailReserved.setText(item.getReservedCount() + " fő");
                    detailStops.setText(currentRoute.getStops());
                });

        reserveButton.setOnClickListener(v -> reserve());
    }

    private void reserve() {
        if (currentRoute == null) {
            return;
        }
        String userId = new SessionManager(requireContext()).getUserId();
        String details = currentRoute.getName() + "\n"
                + DateUtils.formatLong(selectedDate) + "\n"
                + currentRoute.getTimeRange();

        new ReservationService(requireContext()).reserve(userId, routeId, selectedDate, result -> {
            if (isAdded()) {
                DialogHelper.showReservationResult(requireContext(), result, details);
            }
        });
    }
}
