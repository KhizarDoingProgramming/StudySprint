package com.example.studysprint;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivProfileAvatar;
    private TextView tvName, tvEmail;
    private Button btnChangeAvatar, btnChangePassword, btnLogout;
    private AlertDialog activeAvatarDialog;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), new ActivityResultCallback<Uri>() {
                @Override
                public void onActivityResult(Uri uri) {
                    if (uri == null) {
                        return;
                    }
                    String email = UserManager.getLoggedInUserEmail(ProfileActivity.this);
                    String saved = AvatarHelper.saveUploadedAvatar(ProfileActivity.this, email, uri);
                    if (saved != null) {
                        UserManager.setUserAvatar(ProfileActivity.this, email, saved);
                        displayUserData();
                        if (activeAvatarDialog != null && activeAvatarDialog.isShowing()) {
                            activeAvatarDialog.dismiss();
                        }
                        Toast.makeText(ProfileActivity.this, R.string.msg_avatar_updated, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(ProfileActivity.this, R.string.msg_avatar_error, Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ivProfileAvatar = findViewById(R.id.ivProfileAvatar);
        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        btnChangeAvatar = findViewById(R.id.btnChangeAvatar);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout = findViewById(R.id.btnLogout);

        displayUserData();

        View.OnClickListener openAvatarPicker = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAvatarPickerDialog();
            }
        };
        ivProfileAvatar.setOnClickListener(openAvatarPicker);
        btnChangeAvatar.setOnClickListener(openAvatarPicker);

        btnChangePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showChangePasswordDialog();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutConfirmationDialog();
            }
        });
    }

    private void displayUserData() {
        String name = UserManager.getLoggedInUserName(this);
        String email = UserManager.getLoggedInUserEmail(this);
        String avatar = UserManager.getUserAvatar(this, email);

        tvName.setText(name);
        tvEmail.setText(email);
        AvatarHelper.bindAvatar(this, ivProfileAvatar, avatar);
    }

    private void showAvatarPickerDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_avatar_picker, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.title_choose_avatar)
                .setView(dialogView)
                .setNegativeButton(R.string.dialog_cancel, null)
                .create();
        activeAvatarDialog = dialog;

        bindPresetChoice(dialogView, R.id.ivPickCat, "preset:cat", dialog);
        bindPresetChoice(dialogView, R.id.ivPickBunny, "preset:bunny", dialog);
        bindPresetChoice(dialogView, R.id.ivPickBear, "preset:bear", dialog);
        bindPresetChoice(dialogView, R.id.ivPickFrog, "preset:frog", dialog);
        bindPresetChoice(dialogView, R.id.ivPickPanda, "preset:panda", dialog);

        Button btnUpload = dialogView.findViewById(R.id.btnUploadCustomAvatar);
        btnUpload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickImageLauncher.launch("image/*");
            }
        });

        dialog.show();
    }

    private void bindPresetChoice(View parent, int viewId, final String presetValue, final AlertDialog dialog) {
        parent.findViewById(viewId).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = UserManager.getLoggedInUserEmail(ProfileActivity.this);
                UserManager.setUserAvatar(ProfileActivity.this, email, presetValue);
                displayUserData();
                dialog.dismiss();
                Toast.makeText(ProfileActivity.this, R.string.msg_avatar_updated, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showChangePasswordDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null);
        final TextInputEditText etOld = dialogView.findViewById(R.id.etOldPassword);
        final TextInputEditText etNew = dialogView.findViewById(R.id.etChangeNewPassword);
        final TextInputEditText etConfirm = dialogView.findViewById(R.id.etChangeConfirmPassword);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.title_change_password)
                .setView(dialogView)
                .setPositiveButton(R.string.dialog_save, null)
                .setNegativeButton(R.string.dialog_cancel, null)
                .create();

        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                Button saveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                saveBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String oldPw = etOld.getText() != null ? etOld.getText().toString().trim() : "";
                        String newPw = etNew.getText() != null ? etNew.getText().toString().trim() : "";
                        String confirmPw = etConfirm.getText() != null ? etConfirm.getText().toString().trim() : "";
                        String email = UserManager.getLoggedInUserEmail(ProfileActivity.this);

                        if (TextUtils.isEmpty(oldPw)) {
                            etOld.setError(getString(R.string.err_empty_field));
                            etOld.requestFocus();
                            return;
                        }
                        if (!UserManager.validateUser(ProfileActivity.this, email, oldPw)) {
                            etOld.setError(getString(R.string.err_wrong_old_password));
                            etOld.requestFocus();
                            return;
                        }
                        if (TextUtils.isEmpty(newPw)) {
                            etNew.setError(getString(R.string.err_empty_field));
                            etNew.requestFocus();
                            return;
                        }
                        if (newPw.length() < 6) {
                            etNew.setError(getString(R.string.err_short_password));
                            etNew.requestFocus();
                            return;
                        }
                        if (!newPw.equals(confirmPw)) {
                            etConfirm.setError(getString(R.string.err_password_mismatch));
                            etConfirm.requestFocus();
                            return;
                        }

                        if (UserManager.updatePassword(ProfileActivity.this, email, newPw)) {
                            Toast.makeText(ProfileActivity.this, R.string.msg_password_changed, Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        }
                    }
                });
            }
        });

        dialog.show();
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_logout_title)
                .setMessage(R.string.dialog_logout_msg)
                .setPositiveButton(R.string.dialog_yes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        performLogout();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    private void performLogout() {
        UserManager.logout(this);

        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
