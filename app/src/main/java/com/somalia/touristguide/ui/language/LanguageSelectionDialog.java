package com.somalia.touristguide.ui.language;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.somalia.touristguide.databinding.DialogLanguageSelectionBinding;
import com.somalia.touristguide.utils.Constants;
import com.somalia.touristguide.utils.LocaleHelper;

public class LanguageSelectionDialog extends BottomSheetDialogFragment {

    private DialogLanguageSelectionBinding binding;
    private OnLanguageSelectedListener listener;

    public interface OnLanguageSelectedListener {
        void onLanguageSelected(String langCode);
    }

    public static LanguageSelectionDialog newInstance() {
        return new LanguageSelectionDialog();
    }

    public void setOnLanguageSelectedListener(OnLanguageSelectedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogLanguageSelectionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String currentLang = LocaleHelper.getLanguage(requireContext());
        if (Constants.LANG_SOMALI.equalsIgnoreCase(currentLang)) {
            binding.rbSomali.setChecked(true);
        } else if (Constants.LANG_ARABIC.equalsIgnoreCase(currentLang)) {
            binding.rbArabic.setChecked(true);
        } else {
            binding.rbEnglish.setChecked(true);
        }

        binding.btnApplyLanguage.setOnClickListener(v -> {
            String selectedLang = Constants.LANG_ENGLISH;
            int checkedId = binding.rgLanguageOptions.getCheckedRadioButtonId();

            if (checkedId == binding.rbSomali.getId()) {
                selectedLang = Constants.LANG_SOMALI;
            } else if (checkedId == binding.rbArabic.getId()) {
                selectedLang = Constants.LANG_ARABIC;
            }

            LocaleHelper.setLocale(requireContext(), selectedLang);

            if (listener != null) {
                listener.onLanguageSelected(selectedLang);
            }

            dismiss();

            Activity activity = getActivity();
            if (activity != null) {
                activity.recreate();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
