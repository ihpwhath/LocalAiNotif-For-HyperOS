package io.github.internetbugs.localainotif;

import android.app.Activity;
import android.app.Dialog;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.Consumer;

/** HyperOS 4 bottom-sheet input and result dialogs for online API configuration. */
final class OnlineApiDialogs {
    private OnlineApiDialogs() {}

    static Dialog showTextInputDialog(
            Activity activity,
            HyperSettingsUi.Palette palette,
            String titleText,
            String subtitleText,
            String hintText,
            String initialValue,
            boolean passwordMode,
            Consumer<String> onSave) {
        Dialog dialog = HyperSettingsUi.createBottomSheetDialog(activity, palette);
        LinearLayout sheet = HyperSettingsUi.createDialogCard(activity, palette);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f);
        title.setTypeface(HyperSettingsUi.typeface(500));
        title.setTextColor(palette.textPrimary);
        title.setGravity(Gravity.CENTER);
        title.setIncludeFontPadding(false);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.setMargins(
                HyperSettingsUi.dp(activity, 22),
                HyperSettingsUi.dp(activity, 22),
                HyperSettingsUi.dp(activity, 22),
                HyperSettingsUi.dp(activity, subtitleText != null && !subtitleText.isEmpty() ? 8 : 16));
        sheet.addView(title, titleLp);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            TextView sub = new TextView(activity);
            sub.setText(subtitleText);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            sub.setTypeface(HyperSettingsUi.typeface(400));
            sub.setTextColor(palette.textSecondary);
            sub.setLineSpacing(HyperSettingsUi.dp(activity, 3), 1.0f);
            sub.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.setMargins(
                    HyperSettingsUi.dp(activity, 24), 0,
                    HyperSettingsUi.dp(activity, 24), HyperSettingsUi.dp(activity, 14));
            sheet.addView(sub, subLp);
        }

        EditText input = new EditText(activity);
        input.setText(initialValue != null ? initialValue : "");
        input.setHint(hintText != null ? hintText : "");
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        input.setTypeface(HyperSettingsUi.typeface(400));
        input.setTextColor(palette.textPrimary);
        input.setHintTextColor(palette.textTertiary);
        input.setSingleLine(true);
        input.setInputType(passwordMode
                ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)
                : (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI));
        input.setBackground(HyperSettingsUi.createPillDrawable(
                activity, palette.secondaryBtnBg, palette.secondaryBtnBg, 14f, false));
        input.setPadding(
                HyperSettingsUi.dp(activity, 14), HyperSettingsUi.dp(activity, 12),
                HyperSettingsUi.dp(activity, 14), HyperSettingsUi.dp(activity, 12));
        if (input.getText() != null) {
            input.setSelection(input.getText().length());
        }
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.setMargins(
                HyperSettingsUi.dp(activity, 20), 0,
                HyperSettingsUi.dp(activity, 20), HyperSettingsUi.dp(activity, 20));
        sheet.addView(input, inputLp);

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancelBtn = HyperSettingsUi.createSheetButton(
                activity, palette, "取消", HyperSettingsUi.CapsuleStyle.SECONDARY_GRAY);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                0, HyperSettingsUi.dp(activity, 46), 1f);
        leftLp.setMarginEnd(HyperSettingsUi.dp(activity, 10));
        btnRow.addView(cancelBtn, leftLp);

        TextView saveBtn = HyperSettingsUi.createSheetButton(
                activity, palette, "保存", HyperSettingsUi.CapsuleStyle.PRIMARY_BLUE);
        saveBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            String value = input.getText() != null ? input.getText().toString().trim() : "";
            dialog.dismiss();
            if (onSave != null) onSave.accept(value);
        });
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(
                0, HyperSettingsUi.dp(activity, 46), 1f);
        btnRow.addView(saveBtn, rightLp);

        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.setMargins(
                HyperSettingsUi.dp(activity, 20), 0,
                HyperSettingsUi.dp(activity, 20), HyperSettingsUi.dp(activity, 20));
        sheet.addView(btnRow, rowLp);

        HyperSettingsUi.attachBottomSheetContent(activity, dialog, sheet);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        dialog.show();
        input.requestFocus();
        return dialog;
    }

    static Dialog showInfoDialog(
            Activity activity,
            HyperSettingsUi.Palette palette,
            String titleText,
            String messageText,
            String buttonText) {
        Dialog dialog = HyperSettingsUi.createBottomSheetDialog(activity, palette);
        LinearLayout sheet = HyperSettingsUi.createDialogCard(activity, palette);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f);
        title.setTypeface(HyperSettingsUi.typeface(500));
        title.setTextColor(palette.textPrimary);
        title.setGravity(Gravity.CENTER);
        title.setIncludeFontPadding(false);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.setMargins(
                HyperSettingsUi.dp(activity, 22), HyperSettingsUi.dp(activity, 22),
                HyperSettingsUi.dp(activity, 22), HyperSettingsUi.dp(activity, 10));
        sheet.addView(title, titleLp);

        TextView msg = new TextView(activity);
        msg.setText(messageText);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        msg.setTypeface(HyperSettingsUi.typeface(400));
        msg.setTextColor(palette.textSecondary);
        msg.setLineSpacing(HyperSettingsUi.dp(activity, 3), 1.0f);
        msg.setGravity(Gravity.START);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        msgLp.setMargins(
                HyperSettingsUi.dp(activity, 24), 0,
                HyperSettingsUi.dp(activity, 24), HyperSettingsUi.dp(activity, 20));
        sheet.addView(msg, msgLp);

        TextView okBtn = HyperSettingsUi.createSheetButton(
                activity, palette, buttonText != null ? buttonText : "确定",
                HyperSettingsUi.CapsuleStyle.PRIMARY_BLUE);
        okBtn.setOnClickListener(v -> dialog.dismiss());
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, HyperSettingsUi.dp(activity, 46));
        btnLp.setMargins(
                HyperSettingsUi.dp(activity, 20), 0,
                HyperSettingsUi.dp(activity, 20), HyperSettingsUi.dp(activity, 20));
        sheet.addView(okBtn, btnLp);

        HyperSettingsUi.attachBottomSheetContent(activity, dialog, sheet);
        dialog.show();
        return dialog;
    }
}
