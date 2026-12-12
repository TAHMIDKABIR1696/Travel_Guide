package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/** Admin: all hotels, with search. Tap one to edit or delete it. */
public class AdminHotelsActivity extends AppCompatActivity {

    private List<Hotel> all = new ArrayList<>();
    private List<Hotel> shown = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private EditText searchEdit;

    private final HotelRepository.Callback callback = new HotelRepository.Callback() {
        @Override
        public void onLoaded(List<Hotel> hotels) {
            all = hotels;
            filter();
        }

        @Override
        public void onError(HotelRepository.LoadError error) {
            all = new ArrayList<>();
            filter();
            Toast.makeText(AdminHotelsActivity.this, R.string.hotel_error_file_missing,
                    Toast.LENGTH_LONG).show();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isAdmin(this)) {
            finish();
            return;
        }
        AdminUi.ListScreen screen = AdminUi.listScreen(this, R.string.admin_hotels);
        AdminUi.button(this, screen.top, R.string.admin_add_hotel,
                v -> startActivity(new Intent(this, AdminHotelEditActivity.class)));
        AdminUi.button(this, screen.top, R.string.admin_restore_deleted, v ->
                new AlertDialog.Builder(this)
                        .setMessage(R.string.admin_restore_confirm)
                        .setPositiveButton(R.string.common_ok, (d, w) -> {
                            new AdminHotelRepository(this).restoreDeleted();
                            reload();
                        })
                        .setNegativeButton(R.string.panel_cancel, null)
                        .show());
        searchEdit = AdminUi.field(this, screen.top, R.string.panel_search,
                InputType.TYPE_CLASS_TEXT);
        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                filter();
            }
        });

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        screen.list.setAdapter(adapter);
        screen.list.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, AdminHotelEditActivity.class);
            intent.putExtra(AdminHotelEditActivity.EXTRA_HOTEL_ID, shown.get(position).id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) reload();   // also after coming back from the edit screen
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        HotelRepository.getInstance(this).cancel(callback);
    }

    private void reload() {
        HotelRepository.getInstance(this).cancel(callback);
        HotelRepository.getInstance(this).load(callback);
    }

    private void filter() {
        String query = TextNormalizer.normalize(searchEdit.getText().toString());
        shown = new ArrayList<>();
        adapter.clear();
        for (Hotel hotel : all) {
            if (!query.isEmpty() && !hotel.searchKey.contains(query)) continue;
            shown.add(hotel);
            adapter.add(hotel.location.isEmpty() ? hotel.name : hotel.name + "  •  " + hotel.location);
        }
    }
}