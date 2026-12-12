package com.example.traveler;

import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/** Admin: all travelers. Tap one to change the name, reset the password or delete the account. */
public class AdminUsersActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private AdminUserRepository repository;
    private ArrayAdapter<String> adapter;
    private List<AdminUserRepository.Row> users = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isAdmin(this)) {
            finish();
            return;
        }
        repository = new AdminUserRepository(this);
        AdminUi.ListScreen screen = AdminUi.listScreen(this, R.string.admin_users);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        screen.list.setAdapter(adapter);
        screen.list.setOnItemClickListener((parent, view, position, id) -> choose(users.get(position)));
        reload();
    }

    private void reload() {
        users = repository.list();
        adapter.clear();
        for (AdminUserRepository.Row user : users) {
            adapter.add(user.name + "\n" + user.email);
        }
        if (users.isEmpty()) {
            Toast.makeText(this, R.string.admin_no_users, Toast.LENGTH_SHORT).show();
        }
    }

    private void choose(AdminUserRepository.Row user) {
        String[] options = {
                getString(R.string.admin_user_edit_name),
                getString(R.string.admin_user_reset_password),
                getString(R.string.panel_delete)
        };
        new AlertDialog.Builder(this)
                .setTitle(user.email)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) editName(user);
                    if (which == 1) resetPassword(user);
                    if (which == 2) confirmDelete(user);
                })
                .show();
    }

    private void editName(AdminUserRepository.Row user) {
        AdminUi.prompt(this, R.string.admin_user_edit_name, user.name, InputType.TYPE_CLASS_TEXT,
                text -> {
                    String name = text.trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, R.string.panel_required, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    repository.rename(user.id, name);
                    reload();
                });
    }

    private void resetPassword(AdminUserRepository.Row user) {
        AdminUi.prompt(this, R.string.admin_user_new_password, "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, text -> {
                    if (text.length() < MIN_PASSWORD_LENGTH) {
                        Toast.makeText(this, R.string.admin_user_password_short,
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    boolean ok = repository.resetPassword(user.id, text);
                    Toast.makeText(this, ok ? R.string.admin_password_changed
                            : R.string.panel_save_failed, Toast.LENGTH_SHORT).show();
                });
    }

    private void confirmDelete(AdminUserRepository.Row user) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.panel_delete)
                .setMessage(getString(R.string.admin_user_delete_question, user.email))
                .setPositiveButton(R.string.panel_delete, (d, w) -> {
                    repository.delete(user.id);
                    reload();
                })
                .setNegativeButton(R.string.panel_cancel, null)
                .show();
    }
}