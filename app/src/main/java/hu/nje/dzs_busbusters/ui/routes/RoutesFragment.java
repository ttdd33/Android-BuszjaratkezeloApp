package hu.nje.dzs_busbusters.ui.routes;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import hu.nje.dzs_busbusters.R;
import hu.nje.dzs_busbusters.data.BusDatabase;
import hu.nje.dzs_busbusters.data.ReservationService;
import hu.nje.dzs_busbusters.data.SyncService;
import hu.nje.dzs_busbusters.data.entities.RouteWithReserved;
import hu.nje.dzs_busbusters.ui.common.DialogHelper;
import hu.nje.dzs_busbusters.util.DateUtils;
import hu.nje.dzs_busbusters.util.SessionManager;

// Járatok listája a kiválasztott napra (3. képernyő a terveken), kereséssel.
public class RoutesFragment extends Fragment implements RouteListAdapter.OnRouteClickListener {

    private String selectedDate;
    private RouteListAdapter adapter;
    private TextView emptyTextView;
    private List<RouteWithReserved> allRoutes = new ArrayList<>();
    private String searchText = "";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_routes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // A naptárból átadott dátum kiolvasása
        selectedDate = requireArguments().getString("selectedDate");

        TextView routesDateTextView = view.findViewById(R.id.routesDateTextView);
        EditText searchEditText = view.findViewById(R.id.searchEditText);
        RecyclerView routesRecyclerView = view.findViewById(R.id.routesRecyclerView);
        emptyTextView = view.findViewById(R.id.routesEmptyTextView);

        routesDateTextView.setText(DateUtils.formatLong(selectedDate));

        // A járatok egymás alatt jelenjenek meg
        routesRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RouteListAdapter(this);
        routesRecyclerView.setAdapter(adapter);

        // Járatok betöltése az adatbázisból – LiveData, így foglalás után magától frissül
        BusDatabase.getDatabase(requireContext()).routeDao()
                .getRoutesForDate(selectedDate)
                .observe(getViewLifecycleOwner(), routes -> {
                    allRoutes = routes;
                    applyFilter();
                });

        // Friss adatok letöltése a Firebase-ből (a lista a Room-on keresztül magától frissül)
        new SyncService(requireContext()).sync(success -> {
            if (!success && isAdded()) {
                Toast.makeText(requireContext(), "Offline mód: a legutóbb letöltött adatok látszanak.", Toast.LENGTH_SHORT).show();
            }
        });

        // Keresés járat neve alapján, gépelés közben
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchText = s.toString();
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // A lista szűrése a keresőszöveg alapján (kis- és nagybetű nem számít)
    private void applyFilter() {
        String query = searchText.trim().toLowerCase(Locale.ROOT);
        List<RouteWithReserved> filtered = new ArrayList<>();
        for (RouteWithReserved item : allRoutes) {
            if (item.getRoute().getName().toLowerCase(Locale.ROOT).contains(query)) {
                filtered.add(item);
            }
        }
        adapter.submitList(filtered);
        emptyTextView.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDetailsClick(RouteWithReserved item) {
        Bundle bundle = new Bundle();
        bundle.putString("routeId", item.getRoute().getId());
        bundle.putString("selectedDate", selectedDate);
        NavHostFragment.findNavController(this)
                .navigate(R.id.action_routesFragment_to_routeDetailsFragment, bundle);
    }

    @Override
    public void onReserveClick(RouteWithReserved item) {
        String userId = new SessionManager(requireContext()).getUserId();
        String details = item.getRoute().getName() + "\n"
                + DateUtils.formatLong(selectedDate) + "\n"
                + item.getRoute().getTimeRange();

        new ReservationService(requireContext()).reserve(userId, item.getRoute().getId(), selectedDate,
                result -> {
                    if (isAdded()) {
                        DialogHelper.showReservationResult(requireContext(), result, details);
                    }
                });
    }
}
