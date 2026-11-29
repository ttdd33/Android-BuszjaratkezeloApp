package hu.nje.dzs_busbusters.ui.login;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;

import hu.nje.dzs_busbusters.R;
import hu.nje.dzs_busbusters.data.BusDatabase;
import hu.nje.dzs_busbusters.data.SyncService;
import hu.nje.dzs_busbusters.data.entities.User;
import hu.nje.dzs_busbusters.util.SessionManager;

// Bejelentkező képernyő (1. képernyő a terveken).
public class LoginFragment extends Fragment {

    private EditText userEditText;
    private EditText passwordEditText;
    private SessionManager sessionManager;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());

        // Ha már be van jelentkezve valaki, rögtön a kezdőlapra lépünk
        if (sessionManager.isLoggedIn()) {
            navigateToCalendar();
            return;
        }

        ImageView backgroundImageView = view.findViewById(R.id.loginBackgroundImageView);
        ImageView logoImageView = view.findViewById(R.id.busLogoImageFilterView);
        userEditText = view.findViewById(R.id.userPlainText);
        passwordEditText = view.findViewById(R.id.editTextTextPassword);
        Button loginButton = view.findViewById(R.id.loginButton);
        Button forgotPasswordButton = view.findViewById(R.id.forgotPasswordButton);

        // A nagy felbontású képeket Glide-dal töltjük be (követelmény)
        Glide.with(this).load(R.drawable.login_background).centerCrop().into(backgroundImageView);
        Glide.with(this).load(R.drawable.bus_logo).into(logoImageView);

        loginButton.setOnClickListener(v -> login());
        forgotPasswordButton.setOnClickListener(v ->
                Toast.makeText(requireContext(),
                        "Új jelszóért fordulj a HR osztályhoz!", Toast.LENGTH_LONG).show());
    }

    private void login() {
        String username = userEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();

        if (username.isEmpty()) {
            userEditText.setError("Add meg a törzsszámodat!");
            return;
        }
        if (password.isEmpty()) {
            passwordEditText.setError("Add meg a jelszavadat!");
            return;
        }

        BusDatabase database = BusDatabase.getDatabase(requireContext());
        SyncService syncService = new SyncService(requireContext());
        Handler mainHandler = new Handler(Looper.getMainLooper());

        BusDatabase.databaseExecutor.execute(() -> {
            boolean online = true;
            try {
                syncService.syncNow();
            } catch (Exception e) {
                online = false;
            }
            User user = database.userDao().login(username, password);
            boolean wasOnline = online;
            mainHandler.post(() -> {
                if (!isAdded()) {
                    return;
                }
                if (user != null) {
                    sessionManager.login(user);
                    if (!wasOnline) {
                        Toast.makeText(requireContext(), "Offline mód: a legutóbb letöltött adatok látszanak.", Toast.LENGTH_LONG).show();
                    }
                    navigateToCalendar();
                } else if (wasOnline) {
                    Toast.makeText(requireContext(), "Hibás törzsszám vagy jelszó!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Nincs kapcsolat a szerverrel. Ellenőrizd az internetet!", Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void navigateToCalendar() {
        NavHostFragment.findNavController(this)
                .navigate(R.id.action_loginFragment_to_calendarFragment);
    }
}
