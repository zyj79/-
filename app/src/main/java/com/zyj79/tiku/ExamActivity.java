package com.zyj79.tiku;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExamActivity extends Activity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final List<Question> examQuestions = new ArrayList<>();
    private final Map<Integer, Set<Integer>> answers = new HashMap<>();
    private QuizDao dao;
    private CountDownTimer timer;
    private long durationMillis;
    private long deadlineMillis;
    private int currentIndex;
    private boolean submitted;
    private boolean reviewMode;
    private TextView timerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dao = QuizDatabase.getInstance(this).quizDao();
        getWindow().setStatusBarColor(Color.rgb(245, 247, 251));
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        showSetup();
    }

    private void showSetup() {
        executor.execute(() -> {
            int available = dao.getQuestionCount();
            runOnUiThread(() -> {
                LinearLayout page = page();
                page.addView(label("模拟考试", 28, Color.rgb(28, 38, 58), true));
                page.addView(label("随机抽题，交卷后查看成绩和解析。", 15, Color.GRAY, false), params(6, 18));
                page.addView(label("题库共有 " + available + " 道题", 16, Color.rgb(56, 103, 214), true), params(0, 8));
                EditText countField = new EditText(this);
                countField.setHint("考试题数（默认最多 10 题）");
                countField.setInputType(InputType.TYPE_CLASS_NUMBER);
                countField.setText(String.valueOf(Math.max(1, Math.min(10, available))));
                page.addView(countField, params(0, 8));
                EditText minutesField = new EditText(this);
                minutesField.setHint("考试时长（分钟）");
                minutesField.setInputType(InputType.TYPE_CLASS_NUMBER);
                minutesField.setText("30");
                page.addView(minutesField, params(0, 16));
                Button start = new Button(this);
                start.setText("开始考试");
                start.setEnabled(available > 0);
                start.setOnClickListener(v -> {
                    int count;
                    int minutes;
                    try {
                        count = Integer.parseInt(countField.getText().toString());
                        minutes = Integer.parseInt(minutesField.getText().toString());
                    } catch (NumberFormatException error) {
                        Toast.makeText(this, "请输入有效的题数和时长", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (count < 1 || count > available || minutes < 1 || minutes > 240) {
                        Toast.makeText(this, "题数需在 1 到 " + available + " 之间，时长需在 1 到 240 分钟之间", Toast.LENGTH_LONG).show();
                        return;
                    }
                    startExam(count, minutes);
                });
                page.addView(start, params(0, 8));
                Button practice = new Button(this);
                practice.setText("返回日常练习");
                practice.setOnClickListener(v -> finish());
                page.addView(practice, params(0, 0));
                setContentView(page);
            });
        });
    }

    private void startExam(int count, int minutes) {
        executor.execute(() -> {
            List<QuestionEntity> entities = dao.getRandomQuestions(count);
            List<Question> chosen = new ArrayList<>();
            for (QuestionEntity entity : entities) {
                chosen.add(new Question(entity.id, entity.type, entity.prompt,
                        QuizConverters.jsonToStrings(entity.optionsJson),
                        QuizConverters.jsonToIntegers(entity.correctIndexesJson), entity.explanation));
            }
            runOnUiThread(() -> {
                if (chosen.isEmpty()) {
                    Toast.makeText(this, "题库没有可用题目", Toast.LENGTH_LONG).show();
                    showSetup();
                    return;
                }
                examQuestions.clear();
                examQuestions.addAll(chosen);
                durationMillis = minutes * 60_000L;
                deadlineMillis = System.currentTimeMillis() + durationMillis;
                currentIndex = 0;
                submitted = false;
                reviewMode = false;
                startTimer();
                renderQuestion();
            });
        });
    }

    private void startTimer() {
        if (timer != null) timer.cancel();
        long remaining = Math.max(0, deadlineMillis - System.currentTimeMillis());
        timer = new CountDownTimer(remaining, 1000) {
            @Override public void onTick(long millisUntilFinished) {
                if (timerView != null) timerView.setText("剩余时间：" + formatTime(millisUntilFinished));
            }
            @Override public void onFinish() {
                if (!submitted) submitExam(true);
            }
        }.start();
    }

    private void renderQuestion() {
        if (examQuestions.isEmpty()) return;
        Question q = examQuestions.get(currentIndex);
        LinearLayout page = page();
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        timerView = label("剩余时间：" + formatTime(Math.max(0, deadlineMillis - System.currentTimeMillis())),
                16, Color.rgb(184, 70, 55), true);
        header.addView(timerView, new LinearLayout.LayoutParams(0, -2, 1));
        Button answerSheet = new Button(this);
        answerSheet.setText("答题卡");
        answerSheet.setOnClickListener(v -> showAnswerSheet());
        header.addView(answerSheet);
        page.addView(header, params(0, 10));
        page.addView(label("第 " + (currentIndex + 1) + " / " + examQuestions.size() + " 题 · " + q.getType(),
                14, Color.rgb(56, 103, 214), true), params(0, 10));
        TextView prompt = label(q.getPrompt(), 20, Color.rgb(28, 38, 58), true);
        prompt.setPadding(dp(16), dp(16), dp(16), dp(16));
        prompt.setBackgroundColor(Color.WHITE);
        page.addView(prompt, params(0, 12));
        Set<Integer> selected = answers.computeIfAbsent(currentIndex, key -> new HashSet<>());
        for (int i = 0; i < q.getOptions().size(); i++) {
            final int optionIndex = i;
            if (q.getCorrectOptionIndexes().size() > 1) {
                CheckBox option = new CheckBox(this);
                option.setText(q.getOptions().get(i));
                option.setTextSize(16);
                option.setPadding(dp(8), dp(8), dp(8), dp(8));
                option.setBackgroundColor(Color.WHITE);
                option.setChecked(selected.contains(i));
                option.setEnabled(!submitted);
                option.setOnClickListener(v -> {
                    if (selected.contains(optionIndex)) selected.remove(optionIndex);
                    else selected.add(optionIndex);
                    renderQuestion();
                });
                page.addView(option, params(0, 6));
            } else {
                RadioButton option = new RadioButton(this);
                option.setText(q.getOptions().get(i));
                option.setTextSize(16);
                option.setPadding(dp(8), dp(8), dp(8), dp(8));
                option.setBackgroundColor(Color.WHITE);
                option.setChecked(selected.contains(i));
                option.setEnabled(!submitted);
                option.setOnClickListener(v -> {
                    selected.clear();
                    selected.add(optionIndex);
                    renderQuestion();
                });
                page.addView(option, params(0, 6));
            }
        }
        if (reviewMode) {
            boolean correct = selected.equals(new HashSet<>(q.getCorrectOptionIndexes()));
            String explanation = "\n" + (correct ? "你的答案正确。" : "你的答案错误。")
                    + "正确答案：" + answerLabels(q) + "\n" + q.getExplanation();
            page.addView(label(explanation, 15, correct ? Color.rgb(36, 124, 81) : Color.rgb(184, 70, 55), false), params(8, 8));
        }
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        Button previous = new Button(this);
        previous.setText("上一题");
        previous.setEnabled(currentIndex > 0);
        previous.setOnClickListener(v -> { currentIndex--; renderQuestion(); });
        nav.addView(previous, new LinearLayout.LayoutParams(0, -2, 1));
        Button next = new Button(this);
        next.setText(currentIndex == examQuestions.size() - 1 ? "答题卡" : "下一题");
        next.setOnClickListener(v -> {
            if (currentIndex < examQuestions.size() - 1) { currentIndex++; renderQuestion(); }
            else showAnswerSheet();
        });
        nav.addView(next, new LinearLayout.LayoutParams(0, -2, 1));
        page.addView(nav, params(12, 4));
        if (!submitted) {
            Button submit = new Button(this);
            submit.setText("交卷");
            submit.setOnClickListener(v -> confirmSubmit());
            page.addView(submit, params(4, 0));
        } else if (reviewMode) {
            Button result = new Button(this);
            result.setText("返回成绩");
            result.setOnClickListener(v -> showResults());
            page.addView(result, params(4, 0));
        }
        setContentView(page);
    }

    private void showAnswerSheet() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(20), dp(12), dp(20), dp(12));
        list.addView(label("点击题号跳转。已答题目显示所选选项。", 14, Color.GRAY, false), params(0, 8));
        for (int i = 0; i < examQuestions.size(); i++) {
            final int index = i;
            Question q = examQuestions.get(i);
            Set<Integer> selected = answers.get(i);
            String state = selected == null || selected.isEmpty() ? "未作答" : "已作答：" + selectedLabels(q, selected);
            Button item = new Button(this);
            item.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            item.setText((i + 1) + ". " + state + "\n" + q.getPrompt());
            item.setOnClickListener(v -> { currentIndex = index; reviewMode = submitted; renderQuestion(); });
            list.addView(item, params(0, 6));
        }
        scroll.addView(list);
        AlertDialog.Builder builder = new AlertDialog.Builder(this).setTitle("答题卡").setView(scroll)
                .setNegativeButton("返回当前题", (dialog, which) -> renderQuestion());
        if (!submitted) builder.setPositiveButton("交卷", (dialog, which) -> confirmSubmit());
        else builder.setPositiveButton("查看成绩", (dialog, which) -> showResults());
        builder.show();
    }

    private void confirmSubmit() {
        int unanswered = 0;
        for (int i = 0; i < examQuestions.size(); i++) {
            if (answers.get(i) == null || answers.get(i).isEmpty()) unanswered++;
        }
        new AlertDialog.Builder(this).setTitle("确认交卷？")
                .setMessage(unanswered == 0 ? "提交后将显示���试成绩。" : "还有 " + unanswered + " 道题未作答，仍要交卷吗？")
                .setNegativeButton("继续答题", null)
                .setPositiveButton("交卷", (dialog, which) -> submitExam(false)).show();
    }

    private void submitExam(boolean timedOut) {
        if (submitted) return;
        submitted = true;
        if (timer != null) timer.cancel();
        long now = System.currentTimeMillis();
        executor.execute(() -> {
            for (int i = 0; i < examQuestions.size(); i++) {
                Question q = examQuestions.get(i);
                Set<Integer> selected = answers.getOrDefault(i, Collections.emptySet());
                boolean correct = selected.equals(new HashSet<>(q.getCorrectOptionIndexes()));
                dao.insertAttempt(new AttemptEntity(q.getId(),
                        QuizConverters.integersToJson(new ArrayList<>(selected)), correct, now));
            }
            runOnUiThread(() -> {
                if (timedOut) Toast.makeText(this, "考试时间到，已自动交卷", Toast.LENGTH_LONG).show();
                showResults();
            });
        });
    }

    private void showResults() {
        int correct = 0;
        int unanswered = 0;
        for (int i = 0; i < examQuestions.size(); i++) {
            Question q = examQuestions.get(i);
            Set<Integer> selected = answers.getOrDefault(i, Collections.emptySet());
            if (selected.isEmpty()) unanswered++;
            if (selected.equals(new HashSet<>(q.getCorrectOptionIndexes()))) correct++;
        }
        int wrong = examQuestions.size() - correct - unanswered;
        int percent = examQuestions.isEmpty() ? 0 : Math.round(correct * 100f / examQuestions.size());
        LinearLayout page = page();
        page.addView(label("考试完成", 28, Color.rgb(28, 38, 58), true));
        page.addView(label(correct + " / " + examQuestions.size() + " 题正确 · " + percent + "%", 22,
                Color.rgb(56, 103, 214), true), params(12, 8));
        page.addView(label("答对 " + correct + " · 答错 " + wrong + " · 未作答 " + unanswered, 16,
                Color.rgb(80, 90, 110), false), params(0, 16));
        Button review = new Button(this);
        review.setText("逐题复盘");
        review.setOnClickListener(v -> {
            reviewMode = true;
            currentIndex = 0;
            renderQuestion();
        });
        page.addView(review, params(0, 8));
        Button done = new Button(this);
        done.setText("返回练习");
        done.setOnClickListener(v -> finish());
        page.addView(done, params(0, 0));
        setContentView(page);
    }

    private String selectedLabels(Question q, Set<Integer> indexes) {
        List<String> labels = new ArrayList<>();
        for (Integer index : indexes) if (index >= 0 && index < q.getOptions().size()) labels.add(q.getOptions().get(index));
        return String.join("、", labels);
    }

    private String answerLabels(Question q) {
        return selectedLabels(q, new HashSet<>(q.getCorrectOptionIndexes()));
    }

    private String formatTime(long millis) {
        long seconds = Math.max(0, millis / 1000);
        return String.format(java.util.Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60);
    }

    private LinearLayout page() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(20), dp(16), dp(20), dp(28));
        column.setBackgroundColor(Color.rgb(245, 247, 251));
        scroll.addView(column);
        rootScroll = scroll;
        return column;
    }

    private ScrollView rootScroll;

    private LinearLayout.LayoutParams params(int top, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(top), 0, dp(bottom));
        return p;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD);
        return view;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        executor.shutdown();
        super.onDestroy();
    }
}
