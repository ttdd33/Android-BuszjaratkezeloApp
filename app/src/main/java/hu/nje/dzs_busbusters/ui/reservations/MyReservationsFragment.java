package hu.nje.dzs_busbusters.ui.reservations;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import hu.nje.dzs_busbusters.R;
import hu.nje.dzs_busbusters.data.BusDatabase;
import hu.nje.dzs_busbusters.data.ReservationService;
import hu.nje.dzs_busbusters.data.SyncService;
import hu.nje.dzs_busbusters.data.entities.ReservationWithRoute;
import hu.nje.dzs_busbusters.ui.common.DialogHelper;
import hu.nje.dzs_busbusters.util.DateUtils;
import hu.nje.dzs_busbusters.util.SessionManager;

//Saját foglalásaim: Aktuális/Korábbi fül, lemondás, üres állapot
public class MyReservationsFragment extends Fragment implements ReservationListAdapter.OnReservationClickListener {

    private Button actualReservationButton;
    private Button previousReservationButton;
    private ReservationListAdapter adapter;
    private View emptyStateGroup;
    private TextView emptyTitleTextView;
    private TextView emptySubtitleTextView;
    private LiveData<List<ReservationWithRoute>> currentLiveData;
    private boolean showActual = true;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_reservations, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        actualReservationButton = view.findViewById(R.id.actualReservationButton);
        previousReservationButton = view.findViewById(R.id.previousReservationButton);
        RecyclerView recyclerView = view.findViewById(R.id.reservationsRecyclerView);
        emptyStateGroup = view.findViewById(R.id.emptyStateGroup);
        emptyTitleTextView = view.findViewById(R.id.emptyTitleTextView);
        emptySubtitleTextView = view.findViewById(R.id.emptySubtitleTextView);
        ImageView emptyImageView = view.findViewById(R.id.emptyImageView);

        Glide.with(this).load(R.drawable.bus_icon).into(emptyImageView);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ReservationListAdapter(this);
        recyclerView.setAdapter(adapter);

        actualReservationButton.setOnClickListener(v -> showTab(true));
        previousReservationButton.setOnClickListener(v -> showTab(false));

        showTab(showActual);

        //Friss foglalások letöltése a Firebase-ből
        new SyncService(requireContext()).sync(success -> {
            if (!success && isAdded()) {
                Toast.makeText(requireContext(), "Offline mód: a legutóbb letöltött adatok látszanak", Toast.LENGTH_SHORT).show();
            }
        });
    }

    //Fülek közti váltás: gombok színe + megfelelő lista betöltése
    private void showTab(boolean actual) {
        showActual = actual;
        if (actual) {
            setButtonState(actualReservationButton, previousReservationButton);
        } else {
            setButtonState(previousReservationButton, actualReservationButton);
        }
        adapter.setCancelEnabled(actual);

        if (currentLiveData != null) {
            currentLiveData.removeObservers(getViewLifecycleOwner());
        }

        String userId = new SessionManager(requireContext()).getUserId();
        String today = DateUtils.today();
        BusDatabase database = BusDatabase.getDatabase(requireContext());
        currentLiveData = actual
                ? database.reservationDao().getActualReservations(userId, today)
                : database.reservationDao().getPreviousReservations(userId, today);

        currentLiveData.observe(getViewLifecycleOwner(), reservations -> {
            adapter.submitList(reservations);
            updateEmptyState(reservations.isEmpty());
        });
    }

    //Üres állapot
    private void updateEmptyState(boolean isEmpty) {
        emptyStateGroup.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (showActual) {
            emptyTitleTextView.setText("Nincsenek aktuális foglalásaid.");
            emptySubtitleTextView.setText("Foglalj helyet a Kezdőlap menüben!");
        } else {
            emptyTitleTextView.setText("Nincsenek korábbi foglalásaid.");
            emptySubtitleTextView.setText("Itt jelennek meg a már lezajlott utazásaid.");
        }
    }

    //Aktív fül: kék, Inaktív fül: szürke
    private void setButtonState(Button activeButton, Button inactiveButton) {
        activeButton.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.blue));
        activeButton.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white));

        inactiveButton.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.light_gray));
        inactiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.blue));
    }

    @Override
    public void onReservationClick(ReservationWithRoute reservation) {
        Bundle bundle = new Bundle();
        bundle.putString("routeId", reservation.getRouteId());
        bundle.putString("selectedDate", reservation.getTravelDate());
        NavHostFragment.findNavController(this)
                .navigate(R.id.action_myReservationsFragment_to_routeDetailsFragment, bundle);
    }

    @Override
    public void onCancelClick(ReservationWithRoute reservation) {
        String details = reservation.getRouteName() + "\n"
                + DateUtils.formatLong(reservation.getTravelDate()) + "\n"
                + reservation.getTimeRange();

        DialogHelper.showCancelConfirmation(requireContext(), details, () ->
                new ReservationService(requireContext()).cancel(reservation.getReservationId(), success -> {
                    if (!isAdded()) {
                        return;
                    }
                    if (success) {
                        DialogHelper.showCancelled(requireContext());
                    } else {
                        DialogHelper.showNetworkError(requireContext());
                    }
                }));
    }
}
