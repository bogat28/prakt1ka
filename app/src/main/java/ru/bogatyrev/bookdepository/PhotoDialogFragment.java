package ru.bogatyrev.bookdepository;

import android.app.Dialog;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class PhotoDialogFragment extends DialogFragment {
    private static final String ARG_PHOTO_PATH = "photo_path";
    private String mPhotoPath;

    public static PhotoDialogFragment newInstance(String photoPath) {
        Bundle args = new Bundle();
        args.putString(ARG_PHOTO_PATH, photoPath);
        PhotoDialogFragment fragment = new PhotoDialogFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mPhotoPath = getArguments().getString(ARG_PHOTO_PATH);
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        View v = LayoutInflater.from(getActivity())
                .inflate(R.layout.dialog_photo, null);

        ImageView photoView = v.findViewById(R.id.dialog_photo_view);
        if (mPhotoPath != null) {
            Bitmap bitmap = PictureUtils.getScaledBitmap(mPhotoPath, getActivity());
            photoView.setImageBitmap(bitmap);
        }

        return new AlertDialog.Builder(getActivity())
                .setView(v)
                .setTitle("Обложка книги")
                .setPositiveButton(android.R.string.ok, null)
                .create();
    }
}