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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int REQUEST_IMPORT = 1001;
    private final List<Question> questions = new ArrayList<>();
    private final Set<Integer> selected = new HashSet<>();
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    private QuizDao quizDao;
    private int questionIndex;
    private boolean answered;
    private int attemptCount;
    private int correctCount;
    private long currentQuestionMistakes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(245, 247, 251));
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        quizDao = QuizDatabase.getInstance(this).quizDao();
        renderLoading();
        loadQuestions();
    }

    private void loadQuestions() {
        databaseExecutor.execute(() -> {
            List<QuestionEntity> stored = quizDao.getAllQuestions();
            if (stored.isEmpty()) {
                quizDao.insertQuestions(createSampleEntities());
                stored = quizDao.getAllQuestions();
            }
            List<Question> loaded = new ArrayList<>();
            for (QuestionEntity entity : stored) {
                loaded.add(new Question(entity.id, entity.type, entity.prompt,
                        QuizConverters.jsonToStrings(entity.optionsJson),
                        QuizConverters.jsonToIntegers(entity.correctIndexesJson), entity.explanation));
            }
            int attempts = quizDao.getAttemptCount();
            int correct = quizDao.getCorrectAttemptCount();
            runOnUiThread(() -> {
                questions.clear();
                questions.addAll(loaded);
                attemptCount = attempts;
                correctCount = correct;
                if (questions.isEmpty()) {
                    showDatabaseError("题库为空，请重新启动应用。 ");
                    return;
                }
                render();
                loadMistakesForCurrentQuestion();
            });
        });
    }

    private List<QuestionEntity> createSampleEntities() {
        List<QuestionEntity> samples = new ArrayList<>();
        samples.add(new QuestionEntity("单选题", "Android 应用中，负责显示界面并与用户交互的基础组件通常是什么？",
                QuizConverters.stringsToJson(Arrays.asList("Activity", "BroadcastReceiver", "ContentProvider", "Service")),
                QuizConverters.integersToJson(Arrays.asList(0)),
                "Activity 通常负责一个可交互的界面；其他组件分别处理广播、数据共享和后台任务。"));
        samples.add(new QuestionEntity("多选题", "以下哪些属于常见的 Android 应用组件？（多选）",
                QuizConverters.stringsToJson(Arrays.asList("Activity", "Service", "BroadcastReceiver", "CSS Selector")),
                QuizConverters.integersToJson(Arrays.asList(0, 1, 2)),
                "Android 四大组件包括 Activity、Service、BroadcastReceiver 和 ContentProvider。"));
        samples.add(new QuestionEntity("判断题", "AndroidManifest.xml 可以声明应用组件。",
                QuizConverters.stringsToJson(Arrays.asList("正确", "错误")),
                QuizConverters.integersToJson(Arrays.asList(0)),
                "Manifest 用于声明应用组件、权限及应用的基本信息。"));
        return samples;
    }

    private void renderLoading() {
        TextView loading = text("正在加载题库…", 18, Color.rgb(28, 38, 58), true);
        loading.setGravity(Gravity.CENTER);
        setContentView(loading);
    }

    private void render() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(18), dp(22), dp(28));
        page.setBackgroundColor(Color.rgb(245, 247, 251));
        scroll.addView(page);

        page.addView(text("中文刷题", 28, Color.rgb(28, 38, 58), true));
        page.addView(text("练习记录会自动保存在本机", 14, Color.rgb(105, 117, 139), false), gapParams(4, 18));

        Button importButton = new Button(this);
        importButton.setText("导入 PDF / Word（选择文件）");
        importButton.setOnClickListener(v -> openDocumentPicker());
        page.addView(importButton, matchWrapParams(0, 12));

        Question q = questions.get(questionIndex);
        page.addView(text("题目 " + (questionIndex + 1) + " / " + questions.size()
                + "    ·    " + q.getType(), 14, Color.rgb(56, 103, 214), true), gapParams(0, 10));

        TextView prompt = text(q.getPrompt(), 20, Color.rgb(28, 38, 58), true);
        prompt.setPadding(dp(16), dp(16), dp(16), dp(16));
        prompt.setBackgroundColor(Color.WHITE);
        page.addView(prompt, matchWrapParams(0, 12));
        page.addView(text(q.getCorrectOptionIndexes().size() > 1 ? "请选择所有正确选项" : "请选择一个答案",
                13, Color.rgb(105, 117, 139), false), gapParams(0, 4));

        for (int i = 0; i < q.getOptions().size(); i++) {
            final int optionIndex = i;
            if (q.getCorrectOptionIndexes().size() > 1) {
                CheckBox option = new CheckBox(this);
                option.setText(q.getOptions().get(i));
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
                option.setText(q.getOptions().get(i));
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

        TextView feedback = text("", 14, Color.rgb(47, 125, 86), false);
        feedback.setPadding(dp(4), dp(12), dp(4), dp(12));
        if (answered) {
            boolean correct = selected.equals(new HashSet<>(q.getCorrectOptionIndexes()));
            feedback.setText((correct ? "回答正确！" : "回答错误。正确答案：" + answerLabels(q))
                    + "\n" + q.getExplanation());
            feedback.setTextColor(correct ? Color.rgb(36, 124, 81) : Color.rgb(184, 70, 55));
        }
        page.addView(feedback, matchWrapParams(0, 4));

        Button submitButton = new Button(this);
        submitButton.setText(answered ? "下一题" : "提交答案");
        submitButton.setEnabled(answered || !selected.isEmpty());
        submitButton.setOnClickListener(v -> {
            if (!answered) submitAnswer(q);
            else {
                questionIndex = (questionIndex + 1) % questions.size();
                selected.clear();
                answered = false;
                currentQuestionMistakes = 0;
                render();
                loadMistakesForCurrentQuestion();
            }
        });
        page.addView(submitButton, matchWrapParams(0, 8));
        TextView score = text("累计答对 " + correctCount + " / " + attemptCount
                + " 次    ·    本题錯答 " + currentQuestionMistakes + " 次", 13,
                Color.rgb(105, 117, 139), false);
        score.setGravity(Gravity.CENTER);
        page.addView(score, gapParams(8, 0));
        setContentView(scroll);
    }

    private void submitAnswer(Question q) {
        answered = true;
        boolean correct = selected.equals(new HashSet<>(q.getCorrectOptionIndexes()));
        attemptCount++;
        if (correct) correctCount++;
        AttemptEntity attempt = new AttemptEntity(q.getId(),
                QuizConverters.integersToJson(new ArrayList<>(selected)), correct, System.currentTimeMillis());
        render();
        databaseExecutor.execute(() -> {
            quizDao.insertAttempt(attempt);
            long mistakes = quizDao.getMistakeCount(q.getId());
            runOnUiThread(() -> {
                currentQuestionMistakes = mistakes;
                if (!isFinishing()) render();
            });
        });
    }

    private void loadMistakesForCurrentQuestion() {
        if (questions.isEmpty()) return;
        long questionId = questions.get(questionIndex).getId();
        databaseExecutor.execute(() -> {
            long mistakes = quizDao.getMistakeCount(questionId);
            runOnUiThread(() -> {
                if (!isFinishing() && !questions.isEmpty()
                        && questions.get(questionIndex).getId() == questionId) {
                    currentQuestionMistakes = mistakes;
                    render();
                }
            });
        });
    }

    private String answerLabels(Question q) {
        List<String> labels = new ArrayList<>();
        for (Integer index : q.getCorrectOptionIndexes()) {
            if (index >= 0 && index < q.getOptions().size()) labels.add(q.getOptions().get(index));
        }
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
        new AlertDialog.Builder(this).setTitle("文件已选择")
                .setMessage(name + "\n\n当前版本已完成文件选择入口，PDF/Word 内容解析和题目识别尚未实现。")
                .setPositiveButton("知道了", null).show();
    }

    private void showDatabaseError(String message) {
        new AlertDialog.Builder(this).setTitle("题库加载失败").setMessage(message)
                .setPositiveButton("重试", (dialog, which) -> loadQuestions())
                .setNegativeButton("退出", (dialog, which) -> finish()).show();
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        databaseExecutor.shutdown();
    }
}
