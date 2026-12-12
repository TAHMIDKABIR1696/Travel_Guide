package com.example.traveler;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Add a new attraction, or change or delete an existing one. */
public class AdminEditActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "attraction_id";
    private static final String STATE_NEW_PHOTO = "new_photo";

    private static final String[] GROUPS = {CategoryMapper.HISTORICAL, CategoryMapper.CULTURAL,
            CategoryMapper.NATURAL, CategoryMapper.OTHER};

    private Attraction attraction;
    private String newPhotoPath = "";   // picked but not saved yet
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<String> photoPicker = registerForActivityResult(
            new ActivityResultContracts.GetContent(), this::importPhoto);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isAdmin(this)) {
            finish();
            return;
        }
        setContentView(R.layout.activity_admin_edit);
        UiHelper.applyInsets(findViewById(R.id.header), true, false);
        UiHelper.applyInsets(findViewById(R.id.content), false, true, true);

        Spinner spinner = findViewById(R.id.spinnerCategory);
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{getString(R.string.category_historical),
                        getString(R.string.category_cultural),
                        getString(R.string.category_natural),
                        getString(R.string.category_other)}));

        int id = getIntent().getIntExtra(EXTRA_ID, 0);
        if (id == 0) {
            attraction = new Attraction();
            attraction.divisionEn = "Dhaka";
            attraction.divisionBn = "ঢাকা";
            attraction.districtEn = "Dhaka";
            attraction.districtBn = "ঢাকা";
            findViewById(R.id.buttonDelete).setVisibility(View.GONE);
        } else {
            attraction = new AttractionRepository(this).getById(id);
            if (attraction == null) {
                finish();
                return;
            }
            fillForm();
        }

        if (savedInstanceState != null) {
            newPhotoPath = savedInstanceState.getString(STATE_NEW_PHOTO, "");
        }
        showPhoto();

        findViewById(R.id.buttonPhoto).setOnClickListener(v -> photoPicker.launch("image/*"));
        findViewById(R.id.buttonSave).setOnClickListener(v -> save());
        findViewById(R.id.buttonDelete).setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_NEW_PHOTO, newPhotoPath);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
        if (isFinishing()) ImageStore.delete(newPhotoPath);   // left without saving
    }

    private void fillForm() {
        set(R.id.editNameEn, attraction.nameEn);
        set(R.id.editNameBn, attraction.nameBn);
        set(R.id.editAreaEn, attraction.upazilaEn);
        set(R.id.editAreaBn, attraction.upazilaBn);
        set(R.id.editDescriptionEn, attraction.descriptionEn);
        set(R.id.editDescriptionBn, attraction.descriptionBn);
        if (attraction.hasCoordinates) {
            set(R.id.editLatitude, String.valueOf(attraction.latitude));
            set(R.id.editLongitude, String.valueOf(attraction.longitude));
        }
        Spinner spinner = findViewById(R.id.spinnerCategory);
        for (int i = 0; i < GROUPS.length; i++) {
            if (GROUPS[i].equals(attraction.categoryGroup)) spinner.setSelection(i);
        }
    }

    private void importPhoto(Uri uri) {
        if (uri == null) return;   // the picker was closed
        Button save = findViewById(R.id.buttonSave);
        save.setEnabled(false);
        executor.execute(() -> {
            String path = ImageStore.importPhoto(getApplicationContext(), uri);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    ImageStore.delete(path);
                    return;
                }
                save.setEnabled(true);
                if (path == null) {
                    Toast.makeText(this, R.string.panel_photo_failed, Toast.LENGTH_LONG).show();
                    return;
                }
                ImageStore.delete(newPhotoPath);
                newPhotoPath = path;
                showPhoto();
            });
        });
    }

    private void showPhoto() {
        ImageView image = findViewById(R.id.imagePreview);
        String path = newPhotoPath.isEmpty() ? attraction.imagePath : newPhotoPath;
        if (!path.isEmpty()) image.setImageURI(Uri.fromFile(new java.io.File(path)));
        image.setVisibility(path.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void save() {
        String nameEn = get(R.id.editNameEn);
        if (nameEn.isEmpty()) {
            ((EditText) findViewById(R.id.editNameEn)).setError(getString(R.string.panel_required));
            return;
        }

        String latitude = get(R.id.editLatitude);
        String longitude = get(R.id.editLongitude);
        boolean hasCoordinates = !latitude.isEmpty() || !longitude.isEmpty();
        double lat = 0;
        double lon = 0;
        if (hasCoordinates) {
            try {
                lat = Double.parseDouble(latitude);
                lon = Double.parseDouble(longitude);
            } catch (NumberFormatException e) {
                lat = 999;   // fails the range check below
            }
            if (!(Math.abs(lat) <= 90 && Math.abs(lon) <= 180)) {
                Toast.makeText(this, R.string.panel_bad_coordinates, Toast.LENGTH_LONG).show();
                return;
            }
        }

        attraction.nameEn = nameEn;
        attraction.nameBn = get(R.id.editNameBn);
        attraction.upazilaEn = get(R.id.editAreaEn);
        attraction.upazilaBn = get(R.id.editAreaBn);
        attraction.descriptionEn = get(R.id.editDescriptionEn);
        attraction.descriptionBn = get(R.id.editDescriptionBn);
        attraction.latitude = lat;
        attraction.longitude = lon;
        attraction.hasCoordinates = hasCoordinates;

        String group = GROUPS[((Spinner) findViewById(R.id.spinnerCategory)).getSelectedItemPosition()];
        if (attraction.id == 0 || !group.equals(attraction.categoryGroup)) {
            attraction.categoryGroup = group;
            attraction.categoryRaw = group;
        }

        String oldPhoto = attraction.imagePath;
        if (!newPhotoPath.isEmpty()) attraction.imagePath = newPhotoPath;

        if (!new AdminRepository(this).save(attraction)) {
            attraction.imagePath = oldPhoto;
            Toast.makeText(this, R.string.panel_save_failed, Toast.LENGTH_LONG).show();
            return;
        }
        if (!newPhotoPath.isEmpty()) ImageStore.delete(oldPhoto);
        newPhotoPath = "";
        Toast.makeText(this, R.string.panel_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.panel_delete)
                .setMessage(getString(R.string.panel_delete_question, attraction.nameEn))
                .setPositiveButton(R.string.panel_delete, (dialog, which) -> {
                    new AdminRepository(this).delete(attraction);
                    finish();
                })
                .setNegativeButton(R.string.panel_cancel, null)
                .show();
    }

    private String get(int viewId) {
        return ((EditText) findViewById(viewId)).getText().toString().trim();
    }

    private void set(int viewId, String value) {
        ((EditText) findViewById(viewId)).setText(value);
    }
}