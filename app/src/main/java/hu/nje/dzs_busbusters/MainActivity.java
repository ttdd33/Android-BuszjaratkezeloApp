package hu.nje.dzs_busbusters;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import hu.nje.dzs_busbusters.util.SessionManager;

// Az alkalmazás egyetlen Activity-je. A képernyőket Fragmentek adják,
// a köztük lévő váltást a Navigation Component végzi.
public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private AppBarConfiguration appBarConfiguration;
    private Toolbar mainToolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Toolbar beállítása Action Bar-ként
        mainToolbar = findViewById(R.id.mainToolbar);
        setSupportActionBar(mainToolbar);

        // Navigation beállítása
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.navHostFragment);
        navController = navHostFragment.getNavController();

        // Legfelső szintű képernyők: ezeken nincs vissza nyíl
        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.loginFragment, R.id.calendarFragment, R.id.myReservationsFragment
        ).build();

        // A Toolbar címe és vissza nyila automatikusan a navigációhoz igazodik
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        // A bejelentkező képernyőn elrejtjük a Toolbar-t (a terveken ott nincs felső sáv)
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            if (destination.getId() == R.id.loginFragment) {
                mainToolbar.setVisibility(View.GONE);
            } else {
                mainToolbar.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.logout) {
            logout();
            return true;
        }
        if (itemId == R.id.calendarFragment || itemId == R.id.myReservationsFragment) {
            // A kezdőlap mindig a back stack alján van: oda visszalépünk, és onnan nyitjuk meg a célt,
            // így a menü többszöri használata sem halmozza fel a képernyőket.
            NavOptions navOptions = new NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setPopUpTo(R.id.calendarFragment, false)
                    .build();
            navController.navigate(itemId, null, navOptions);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }

    private void logout() {
        new SessionManager(this).logout();
        NavOptions navOptions = new NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, true)
                .build();
        navController.navigate(R.id.loginFragment, null, navOptions);
    }
}
