package com.zyj79.tiku;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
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
    private boolean managingQuestions;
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
            for (QuestionEntity entity : stored) loaded.add(toQuestion(entity));
            int attempts = quizDao.getAttemptCount();
            int correct = quizDao.getCorrectAttemptCount();
            runOnUiThread(() -> {
                questions.clear();
                questions.addAll(loaded);
                attemptCount = attempts;
                correctCount = correct;
                questionIndex = Math.max(0, Math.min(questionIndex, questions.size() - 1));
                if (managingQuestions) renderQuestionManager();
                else {
                    render();
                    loadMistakesForCurrentQuestion();
                }
            });
        });
    }

    private Question toQuestion(QuestionEntity entity) {
        return new Question(entity.id, entity.type, entity.prompt,
                QuizConverters.jsonToStrings(entity.optionsJson),
                QuizConverters.jsonToIntegers(entity.correctIndexesJson), entity.explanation);
    }

    private List<QuestionEntity> createSampleEntities() {
        List<QuestionEntity> samples = new ArrayList<>();
        samples.add(new QuestionEntity("单选题", "Android 应用中，负责显示界面并与用户交互的基础组件通常是什么？",
                QuizConverters.stringsToJson(Arrays.asList("Activity", "BroadcastReceiver", "ContentProvider", "Service")),
                QuizConverters.integersToJson(Arrays.asList(0)), "Activity 通常负责一个可交互的界面；其他组件分别处理广播、数据共享和后台任务。"));
        samples.add(new QuestionEntity("多选题", "以下哪些属于常见的 Android 应用组件？（多选）",
                QuizConverters.stringsToJson(Arrays.asList("Activity", "Service", "BroadcastReceiver", "CSS Selector")),
                QuizConverters.integersToJson(Arrays.asList(0, 1, 2)), "Android 四大组件包括 Activity、Service、BroadcastReceiver 和 ContentProvider。"));
        samples.add(new QuestionEntity("判断题", "AndroidManifest.xml 可以声明应用组件。",
                QuizConverters.stringsToJson(Arrays.asList("正确", "错误")),
                QuizConverters.integersToJson(Arrays.asList(0)), "Manifest 用于声明应用组件、权限及应用的基本信息。"));
        return samples;
    }

    private void renderLoading() {
        TextView loading = text("正在加载题库…", 18, Color.rgb(28, 38, 58), true);
        loading.setGravity(Gravity.CENTER);
        setContentView(loading);
    }

    private void render() {
        if (questions.isEmpty()) {
            renderLoading();
            return;
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(18), dp(22), dp(28));
        page.setBackgroundColor(Color.rgb(245, 247, 251));
        scroll.addView(page);
        page.addView(text("中文刷题", 28, Color.rgb(28, 38, 58), true));
        page.addView(text("练习记录会自动保存在本机", 14, Color.rgb(105, 117, 139), false), gapParams(4, 12));

        Button managerButton = new Button(this);
        managerButton.setText("题库管理 · " + questions.size() + " 题");
        managerButton.setOnClickListener(v -> {
            managingQuestions = true;
            renderQuestionManager();
        });
        page.addView(managerButton, matchWrapParams(0, 8));
        Button importButton = new Button(this);
        importButton.setText("导入 TXT / PDF / DOCX");
        importButton.setOnClickListener(v -> openDocumentPicker());
        page.addView(importButton, matchWrapParams(0, 12));

        Question q = questions.get(questionIndex);
        page.addView(text("题目 " + (questionIndex + 1) + " / " + questions.size() + "    ·    " + q.getType(),
                14, Color.rgb(56, 103, 214), true), gapParams(0, 10));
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
            feedback.setText((correct ? "回答正确！" : "回答错误。正确答案：" + answerLabels(q)) + "\n" + q.getExplanation());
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
        TextView score = text("累计答对 " + correctCount + " / " + attemptCount + " 次    ·    本题错答 "
                + currentQuestionMistakes + " 次", 13, Color.rgb(105, 117, 139), false);
        score.setGravity(Gravity.CENTER);
        page.addView(score, gapParams(8, 0));
        setContentView(scroll);
    }

    private void renderQuestionManager() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(16), dp(20), dp(28));
        page.setBackgroundColor(Color.rgb(245, 247, 251));
        scroll.addView(page);
        page.addView(text("题库管理", 26, Color.rgb(28, 38, 58), true));
        page.addView(text("共 " + questions.size() + " 道题目", 14, Color.rgb(105, 117, 139), false), gapParams(4, 12));
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button back = new Button(this);
        back.setText("返回练习");
        back.setOnClickListener(v -> {
            managingQuestions = false;
            render();
            loadMistakesForCurrentQuestion();
        });
        actions.addView(back, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button add = new Button(this);
        add.setText("新增题目");
        add.setOnClickListener(v -> showQuestionEditor(null));
        actions.addView(add, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        page.addView(actions, matchWrapParams(0, 10));
        for (Question question : new ArrayList<>(questions)) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(12), dp(10), dp(12), dp(8));
            card.setBackgroundColor(Color.WHITE);
            card.addView(text(question.getType(), 13, Color.rgb(56, 103, 214), true));
            TextView prompt = text(question.getPrompt(), 16, Color.rgb(28, 38, 58), true);
            prompt.setMaxLines(3);
            card.addView(prompt, gapParams(4, 4));
            card.addView(text("选项 " + question.getOptions().size() + " 个 · 答案 " + answerLabels(question),
                    13, Color.rgb(105, 117, 139), false));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            Button edit = new Button(this);
            edit.setText("编辑");
            edit.setOnClickListener(v -> showQuestionEditor(question));
            row.addView(edit, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            Button delete = new Button(this);
            delete.setText("删除");
            delete.setOnClickListener(v -> confirmDelete(question));
            row.addView(delete, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            card.addView(row, gapParams(4, 0));
            page.addView(card, matchWrapParams(0, 10));
        }
        setContentView(scroll);
    }

    private void showQuestionEditor(Question existing) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), dp(4));
        String[] types = {"单选题", "多选题", "判断题"};
        Spinner type = new Spinner(this);
        type.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));
        EditText prompt = field("题干", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        EditText options = field("每行一个选项", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        options.setMinLines(3);
        EditText answers = field("正确答案序号，从 1 开始；多选用逗号分隔", InputType.TYPE_CLASS_TEXT);
        EditText explanation = field("解析（可选）", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        explanation.setMinLines(2);
        if (existing != null) {
            type.setSelection(Math.max(Arrays.asList(types).indexOf(existing.getType()), 0));
            prompt.setText(existing.getPrompt());
            options.setText(String.join("\n", existing.getOptions()));
            List<String> answerNumbers = new ArrayList<>();
            for (Integer index : existing.getCorrectOptionIndexes()) answerNumbers.add(String.valueOf(index + 1));
            answers.setText(String.join(",", answerNumbers));
            explanation.setText(existing.getExplanation());
        } else {
            options.setText("选项一\n选项二");
            answers.setText("1");
        }
        form.addView(type);
        form.addView(prompt, matchWrapParams(6, 2));
        form.addView(options, matchWrapParams(6, 2));
        form.addView(answers, matchWrapParams(6, 2));
        form.addView(explanation, matchWrapParams(6, 2));
        ScrollView container = new ScrollView(this);
        container.addView(form);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(existing == null ? "新增题目" : "编辑题目")
                .setView(container).setNegativeButton("取消", null).setPositiveButton("保存", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                QuestionEntity entity = buildEntity(types[type.getSelectedItemPosition()], prompt.getText().toString(),
                        options.getText().toString(), answers.getText().toString(), explanation.getText().toString());
                if (existing != null) entity.id = existing.getId();
                databaseExecutor.execute(() -> {
                    if (existing == null) quizDao.insertQuestion(entity);
                    else quizDao.updateQuestion(entity);
                    runOnUiThread(() -> { dialog.dismiss(); loadQuestions(); });
                });
            } catch (IllegalArgumentException error) {
                Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        }));
        dialog.show();
    }

    private QuestionEntity buildEntity(String type, String promptText, String optionsText,
                                       String answersText, String explanationText) {
        String cleanPrompt = promptText.trim();
        if (cleanPrompt.isEmpty()) throw new IllegalArgumentException("请填写题干");
        List<String> optionList = new ArrayList<>();
        for (String line : optionsText.split("\\R")) if (!line.trim().isEmpty()) optionList.add(line.trim());
        if (optionList.size() < 2) throw new IllegalArgumentException("至少填写两个选项");
        if ("判断题".equals(type) && optionList.size() != 2) throw new IllegalArgumentException("判断题必须恰好有两个选项");
        Set<Integer> answerSet = new HashSet<>();
        for (String token : answersText.split("[,，\\s]+")) {
            if (token.trim().isEmpty()) continue;
            try {
                int index = Integer.parseInt(token.trim()) - 1;
                if (index < 0 || index >= optionList.size()) throw new IllegalArgumentException("答案序号超出选项范围");
                answerSet.add(index);
            } catch (NumberFormatException error) { throw new IllegalArgumentException("答案序号格式不正确"); }
        }
        if (answerSet.isEmpty()) throw new IllegalArgumentException("请至少指定一个正确答案");
        if (!"多选题".equals(type) && answerSet.size() != 1) throw new IllegalArgumentException("单选题和判断题只能设置一个正确答案");
        List<Integer> answerList = new ArrayList<>(answerSet);
        java.util.Collections.sort(answerList);
        return new QuestionEntity(type, cleanPrompt, QuizConverters.stringsToJson(optionList),
                QuizConverters.integersToJson(answerList), explanationText.trim());
    }

    private EditText field(String hint, int inputType) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setInputType(inputType);
        editText.setTextSize(15);
        return editText;
    }

    private void confirmDelete(Question question) {
        if (questions.size() <= 1) {
            new AlertDialog.Builder(this).setTitle("无法删除").setMessage("至少保留一道题目。")
                    .setPositiveButton("知道了", null).show();
            return;
        }
        new AlertDialog.Builder(this).setTitle("删除题目？")
                .setMessage("删除后，该题关联的答题记录也会一并删除，且无法撤销。")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) -> databaseExecutor.execute(() -> {
                    QuestionEntity entity = new QuestionEntity(question.getType(), question.getPrompt(),
                            QuizConverters.stringsToJson(question.getOptions()),
                            QuizConverters.integersToJson(question.getCorrectOptionIndexes()), question.getExplanation());
                    entity.id = question.getId();
                    quizDao.deleteQuestion(entity);
                    runOnUiThread(() -> {
                        if (questionIndex >= questions.size() - 1) questionIndex = Math.max(0, questions.size() - 2);
                        selected.clear();
                        answered = false;
                        loadQuestions();
                    });
                })).show();
    }

    private void submitAnswer(Question q) {
        answered = true;
        boolean correct = selected.equals(new HashSet<>(q.getCorrectOptionIndexes()));
        attemptCount++;
        if (correct) correctCount++;
        AttemptEntity attempt = new AttemptEntity(q.getId(), QuizConverters.integersToJson(new ArrayList<>(selected)),
                correct, System.currentTimeMillis());
        render();
        databaseExecutor.execute(() -> {
            quizDao.insertAttempt(attempt);
            long mistakes = quizDao.getMistakeCount(q.getId());
            runOnUiThread(() -> {
                currentQuestionMistakes = mistakes;
                if (!managingQuestions) render();
            });
        });
    }

    private void loadMistakesForCurrentQuestion() {
        if (questions.isEmpty()) return;
        long questionId = questions.get(questionIndex).getId();
        databaseExecutor.execute(() -> {
            long mistakes = quizDao.getMistakeCount(questionId);
            runOnUiThread(() -> {
                if (!managingQuestions && !questions.isEmpty() && questions.get(questionIndex).getId() == questionId) {
                    currentQuestionMistakes = mistakes;
                    render();
                }
            });
        });
    }

    private String answerLabels(Question q) {
        List<String> labels = new ArrayList<>();
        for (Integer index : q.getCorrectOptionIndexes())
            if (index >= 0 && index < q.getOptions().size()) labels.add(q.getOptions().get(index));
        return String.join("、", labels);
    }

    private void openDocumentPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"text/plain", "application/pdf",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"});
        try {
            startActivityForResult(intent, REQUEST_IMPORT);
        } catch (Exception error) {
            Toast.makeText(this, "无法打开文件选择器", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_IMPORT || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        String name = "题库文件";
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (column >= 0 && cursor.getString(column) != null) name = cursor.getString(column);
            }
        } catch (Exception ignored) { }
        final String fileName = name;
        Toast.makeText(this, "正在读取 " + fileName, Toast.LENGTH_SHORT).show();
        databaseExecutor.execute(() -> {
            try {
                QuestionFileImporter.ImportResult result = QuestionFileImporter.readAndParse(this, uri, fileName);
                runOnUiThread(() -> showImportPreview(fileName, result));
            } catch (Exception error) {
                String message = error.getMessage() == null ? "文件读取或解析失败" : error.getMessage();
                runOnUiThread(() -> new AlertDialog.Builder(this).setTitle("导入失败").setMessage(message)
                        .setPositiveButton("知道了", null).show());
            }
        });
    }

    private void showImportPreview(String fileName, QuestionFileImporter.ImportResult result) {
        if (result.questions.isEmpty()) {
            new AlertDialog.Builder(this).setTitle("没有识别到题目")
                    .setMessage("已读取 " + fileName + "，但没有找到符合格式的题目。请检查文件格式和答案行。")
                    .setPositiveButton("知道了", null).show();
            return;
        }
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(16), dp(8), dp(16), dp(8));
        TextView notice = text("识别到 " + result.questions.size() + " 道题"
                + (result.ignoredCount == 0 ? "" : "，跳过 " + result.ignoredCount + " 道格式不完整的题")
                + "。默认全选，可取消不需要的题目。", 14, Color.rgb(80, 90, 110), false);
        list.addView(notice, matchWrapParams(0, 8));
        List<CheckBox> selections = new ArrayList<>();
        for (int i = 0; i < result.questions.size(); i++) {
            QuestionEntity entity = result.questions.get(i);
            List<String> options = QuizConverters.jsonToStrings(entity.optionsJson);
            List<Integer> answers = QuizConverters.jsonToIntegers(entity.correctIndexesJson);
            List<String> answerLabels = new ArrayList<>();
            for (Integer index : answers) if (index >= 0 && index < options.size()) answerLabels.add(options.get(index));
            CheckBox item = new CheckBox(this);
            item.setChecked(true);
            item.setText((i + 1) + ". [" + entity.type + "] " + entity.prompt
                    + "\n選項：" + String.join(" / ", options)
                    + "\n答案：" + String.join("、", answerLabels)
                    + (entity.explanation.isEmpty() ? "" : "\n解析：" + entity.explanation));
            item.setTextSize(14);
            item.setPadding(dp(4), dp(8), dp(4), dp(8));
            selections.add(item);
            list.addView(item, matchWrapParams(0, 4));
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("导入预览 · " + fileName)
                .setView(scroll).setNegativeButton("取消", null).setPositiveButton("导入所选", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            List<QuestionEntity> chosen = new ArrayList<>();
            for (int i = 0; i < selections.size(); i++) if (selections.get(i).isChecked()) chosen.add(result.questions.get(i));
            if (chosen.isEmpty()) {
                Toast.makeText(this, "请至少选择一道题", Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            databaseExecutor.execute(() -> {
                quizDao.insertQuestions(chosen);
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    dialog.dismiss();
                    Toast.makeText(this, "已导入 " + chosen.size() + " 道题", Toast.LENGTH_LONG).show();
                    loadQuestions();
                });
            });
        }));
        dialog.show();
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

    private LinearLayout.LayoutParams gapParams(int top, int bottom) { return matchWrapParams(top, bottom); }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        databaseExecutor.shutdown();
    }
}
