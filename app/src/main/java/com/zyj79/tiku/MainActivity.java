package com.zyj79.tiku;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int REQUEST_IMPORT = 1001;
    private final List<Question> questions = new ArrayList<>();
    private final Set<Integer> selected = new HashSet<>();
    private int questionIndex = 0;
    private boolean answered = false;
    private int correctCount = 0;
    private LinearLayout page;
    private TextView resultView;
    private Button submitButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(245, 247, 251));
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        seedQuestions();
        render();
    }

    private void seedQuestions() {
        questions.add(new Question("单选题", "Android 应用中，负责显示界面并与用户交互的基础组件通常是什么？",
                Arrays.asList("Activity", "BroadcastReceiver", "ContentProvider", "Service"),
                setOf(0), "Activity 通常负责一个可交互的界面；其他组件分别处理广播、数据共享和后台任务。"));
        questions.add(new Question("多选题", "以下哪些属于常见的 Android 应用组件？（多选）",
                Arrays.asList("Activity", "Service", "BroadcastReceiver", "CSS Selector"),
                setOf(0, 1, 2), "Android 四大组件包括 Activity、Service、BroadcastReceiver 和 ContentProvider。"));
        questions.add(new Question("判断题", "AndroidManifest.xml 可以声明应用组件。",
                Arrays.asList("正确", "错误"), setOf(0), "Manifest 用于声明应用组件、权限及应用的基本信息。"));
    }

    private static Set<Integer> setOf(Integer... values) {
        return new HashSet<>(Arrays.asList(values));
    }

    private void render() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(18), dp(22), dp(28));
        page.setBackgroundColor(Color.rgb(245, 247, 251));
        scroll.addView(page);

        TextView title = text("中文刷题", 28, Color.rgb(28, 38, 58), true);
        page.addView(title);
        TextView subtitle = text("先从每日练习开始", 14, Color.rgb(105, 117, 139), false);
        page.addView(subtitle, gapParams(4, 18));

        Button importButton = new Button(this);
        importButton.setText("导入 PDF / Word（选择文件）");
        importButton.setOnClickListener(v -> openDocumentPicker());
        page.addView(importButton, matchWrapParams(0, 12));

        Question q = questions.get(questionIndex);
        TextView progress = text("题目 " + (questionIndex + 1) + " / " + questions.size()
                + "    ·    " + q.type, 14, Color.rgb(56, 103, 214), true);
        page.addView(progress, gapParams(0, 10));

        TextView prompt = text(q.prompt, 20, Color.rgb(28, 38, 58), true);
        prompt.setPadding(dp(16), dp(16), dp(16), dp(16));
        prompt.setBackgroundColor(Color.WHITE);
        page.addView(prompt, matchWrapParams(0, 12));

        TextView hint = text(q.answer.size() > 1 ? "请选择所有正确选项" : "请选择一个答案", 13,
                Color.rgb(105, 117, 139), false);
        page.addView(hint, gapParams(0, 4));

        for (int i = 0; i < q.options.size(); i++) {
            final int optionIndex = i;
            if (q.answer.size() > 1) {
                CheckBox option = new CheckBox(this);
                option.setText(q.options.get(i));
                option.setTextSize(16);
                option.setPadding(dp(8), dp(8), dp(8), dp(8));
                option.setBackgroundColor(Color.WHITE);
                option.setChecked(selected.contains(i));
                option.setEnabled(!answered);
                option.setOnClickListener(v -> {
                    if (selected.contains(optionIndex)) selected.remove(optionIndex);
                    else selected.add(optionIndex);
                    render();
                });
                page.addView(option, matchWrapParams(0, 6));
            } else {
                RadioButton option = new RadioButton(this);
                option.setText(q.options.get(i));
                option.setTextSize(16);
                option.setPadding(dp(8), dp(8), dp(8), dp(8));
                option.setBackgroundColor(Color.WHITE);
                option.setChecked(selected.contains(i));
                option.setEnabled(!answered);
                option.setOnClickListener(v -> {
                    selected.clear();
                    selected.add(optionIndex);
                    render();
                });
                page.addView(option, matchWrapParams(0, 6));
            }
        }

        resultView = text("", 14, Color.rgb(47, 125, 86), false);
        resultView.setPadding(dp(4), dp(12), dp(4), dp(12));
        if (answered) {
            boolean correct = selected.equals(q.answer);
            resultView.setText((correct ? "回答正确！" : "回答错误。正确答案：" + answerLabels(q))
                    + "\n" + q.explanation);
            resultView.setTextColor(correct ? Color.rgb(36, 124, 81) : Color.rgb(184, 70, 55));
        }
        page.addView(resultView, matchWrapParams(0, 4));

        submitButton = new Button(this);
        submitButton.setText(answered ? "下一题" : "提交答案");
        submitButton.setEnabled(answered || !selected.isEmpty());
        submitButton.setOnClickListener(v -> {
            if (!answered) {
                answered = true;
                if (selected.equals(q.answer)) correctCount++;
                render();
            } else {
                questionIndex = (questionIndex + 1) % questions.size();
                selected.clear();
                answered = false;
                render();
            }
        });
        page.addView(submitButton, matchWrapParams(0, 8));

        TextView score = text("本轮答对 " + correctCount + " 题", 13, Color.rgb(105, 117, 139), false);
        score.setGravity(Gravity.CENTER);
        page.addView(score, gapParams(8, 0));
        setContentView(scroll);
    }

    private String answerLabels(Question q) {
        List<String> labels = new ArrayList<>();
        for (Integer index : q.answer) labels.add(q.options.get(index));
        return String.join("、", labels);
    }

    private void openDocumentPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "application/pdf",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/msword"
        });
        try {
            startActivityForResult(intent, REQUEST_IMPORT);
        } catch (Exception e) {
            Toast.makeText(this, "无法打开文件选择器", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_IMPORT || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        String name = "已选择文件";
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (column >= 0) name = cursor.getString(column);
            }
        } catch (Exception ignored) {
            // Some document providers do not expose display-name metadata.
        }
        new AlertDialog.Builder(this)
                .setTitle("文件已选择")
                .setMessage(name + "\n\n当前版本已完成文件选择入口，PDF/Word 内容解析和题目识别尚未实现。")
                .setPositiveButton("知道了", null)
                .show();
    }

    private TextView text(String value, int sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD);
        return view;
    }

    private LinearLayout.LayoutParams matchWrapParams(int top, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(top), 0, dp(bottom));
        return params;
    }

    private LinearLayout.LayoutParams gapParams(int top, int bottom) {
        return matchWrapParams(top, bottom);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static class Question {
        final String type;
        final String prompt;
        final List<String> options;
        final Set<Integer> answer;
        final String explanation;

        Question(String type, String prompt, List<String> options, Set<Integer> answer, String explanation) {
            this.type = type;
            this.prompt = prompt;
            this.options = options;
            this.answer = answer;
            this.explanation = explanation;
        }
    }
}
