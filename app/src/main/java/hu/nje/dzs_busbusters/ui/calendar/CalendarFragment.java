package hu.nje.dzs_busbusters.ui.calendar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import java.time.LocalDate;

import hu.nje.dzs_busbusters.R;
import hu.nje.dzs_busbusters.util.DateUtils;
import hu.nje.dzs_busbusters.util.SessionManager;

// Nap kiválasztása (2. képernyő a terveken) – ez a kezdőlap bejelentkezés után.
public class CalendarFragment extends Fragment {

    private LocalDate selectedDate;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_calendar, container, false);

        TextView calendarTitleTextView = view.findViewById(R.id.calendarTitleTextView);
        CalendarView calendarView = view.findViewById(R.id.calendarView);
        TextView selectedDateTextView = view.findViewById(R.id.selectedDateTextView);
        Button continueButton = view.findViewById(R.id.continueButton);

        // Személyes köszöntés a bejelentkezett felhasználó nevével
        String userName = new SessionManager(requireContext()).getUserName();
        calendarTitleTextView.setText("Szia, " + userName + "! Válassz utazási napot!");

        // Múltbeli napra nem lehet foglalni
        calendarView.setMinDate(System.currentTimeMillis());

        selectedDate = LocalDate.now();
        selectedDateTextView.setText("Kiválasztott dátum:\n" + DateUtils.formatLong(selectedDate.toString()));

        calendarView.setOnDateChangeListener((calendar, year, month, dayOfMonth) -> {
            selectedDate = LocalDate.of(year, month + 1, dayOfMonth);
            selectedDateTextView.setText("Kiválasztott dátum:\n" + DateUtils.formatLong(selectedDate.toString()));
        });

        // Naptár felület "Tovább" gomb funkció
        continueButton.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("selectedDate", selectedDate.toString());
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_calendarFragment_to_routesFragment, bundle);
        });

        return view;
    }
}
