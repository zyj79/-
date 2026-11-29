package com.zyj79.tiku;

import android.content.Context;
import android.net.Uri;
import android.util.Xml;

import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import org.xmlpull.v1.XmlPullParser;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Reads TXT, text-based PDF, or DOCX files and parses a documented plain-text quiz format. */
public final class QuestionFileImporter {
    private static final int MAX_FILE_BYTES = 20 * 1024 * 1024;
    private static final Pattern QUESTION_LINE = Pattern.compile("^\\s*(?:第\\s*)?\\d+\\s*[.、．)）]\\s*(.*)$");
    private static final Pattern OPTION_LINE = Pattern.compile("^\\s*([A-Ha-h])\\s*[.、．:：)）]\\s*(.+?)\\s*$");
    private static final Pattern ANSWER_LINE = Pattern.compile("^\\s*(?:参考答案|正确答案|答案)\\s*[:：]?\\s*([A-Ha-h](?:\\s*[,，、和及]?\\s*[A-Ha-h])*)");
    private static final Pattern LETTER = Pattern.compile("[A-Ha-h]");

    private QuestionFileImporter() {}

    public static ImportResult readAndParse(Context context, Uri uri, String fileName) throws Exception {
        byte[] bytes;
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) throw new IOException("无法读取所选文件");
            bytes = readLimited(input);
        }
        String lowerName = fileName == null ? "" : fileName.toLowerCase(Locale.ROOT);
        String text;
        if (lowerName.endsWith(".pdf")) {
            PDFBoxResourceLoader.init(context.getApplicationContext());
            try (PDDocument document = PDDocument.load(bytes)) {
                text = new PDFTextStripper().getText(document);
            }
            if (text.trim().isEmpty()) {
                throw new IOException("PDF 中没有可提取的文本。扫描版 PDF 需要 OCR，本版本暂不支持。");
            }
        } else if (lowerName.endsWith(".docx")) {
            text = extractDocxText(bytes);
        } else {
            text = new String(bytes, StandardCharsets.UTF_8);
        }
        return parse(text);
    }

    private static byte[] readLimited(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int count;
        while ((count = input.read(buffer)) != -1) {
            total += count;
            if (total > MAX_FILE_BYTES) throw new IOException("文件超过 20 MB 限制，请拆分后再导入。");
            output.write(buffer, 0, count);
        }
        return output.toByteArray();
    }

    private static String extractDocxText(byte[] bytes) throws Exception {
        String documentXml = null;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if ("word/document.xml".equals(entry.getName())) {
                    ByteArrayOutputStream xml = new ByteArrayOutputStream();
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = zip.read(buffer)) != -1) {
                        if (xml.size() + count > MAX_FILE_BYTES) throw new IOException("DOCX 文档内容过大。");
                        xml.write(buffer, 0, count);
                    }
                    documentXml = xml.toString("UTF-8");
                    break;
                }
            }
        }
        if (documentXml == null) throw new IOException("文件不是有效的 DOCX 文档。");

        StringBuilder text = new StringBuilder();
        XmlPullParser parser = Xml.newPullParser();
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true);
        parser.setInput(new java.io.StringReader(documentXml));
        int event;
        while ((event = parser.next()) != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && "t".equals(parser.getName())) {
                text.append(parser.nextText());
            } else if (event == XmlPullParser.END_TAG && "p".equals(parser.getName())) {
                text.append('\n');
            }
        }
        return text.toString();
    }

    static ImportResult parse(String source) {
        List<QuestionEntity> questions = new ArrayList<>();
        Draft current = null;
        int ignored = 0;
        String[] lines = source.replace("\r", "").split("\n");
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;
            Matcher questionMatcher = QUESTION_LINE.matcher(line);
            if (questionMatcher.matches()) {
                if (current != null) {
                    if (finish(current, questions)) { /* parsed */ } else ignored++;
                }
                current = new Draft();
                current.prompt.append(questionMatcher.group(1).trim());
                continue;
            }
            if (current == null) continue;

            Matcher answerMatcher = ANSWER_LINE.matcher(line);
            if (answerMatcher.find()) {
                Matcher letters = LETTER.matcher(answerMatcher.group(1));
                while (letters.find()) current.answerLetters.append(Character.toUpperCase(letters.group().charAt(0)));
                continue;
            }
            if (line.startsWith("解析") || line.startsWith("解答解析")) {
                int colon = Math.max(line.indexOf('：'), line.indexOf(':'));
                if (colon >= 0 && colon + 1 < line.length()) current.explanation.append(line.substring(colon + 1).trim());
                current.inExplanation = true;
                continue;
            }
            Matcher optionMatcher = OPTION_LINE.matcher(line);
            if (optionMatcher.matches()) {
                current.inExplanation = false;
                current.optionLabels.add(optionMatcher.group(1).toUpperCase(Locale.ROOT));
                current.options.add(optionMatcher.group(2).trim());
                continue;
            }
            if (current.inExplanation) {
                appendLine(current.explanation, line);
            } else if (current.options.isEmpty()) {
                appendLine(current.prompt, line);
            }
        }
        if (current != null && !finish(current, questions)) ignored++;
        return new ImportResult(questions, ignored);
    }

    private static boolean finish(Draft draft, List<QuestionEntity> output) {
        if (draft.prompt.length() == 0 || draft.options.size() < 2 || draft.answerLetters.length() == 0) return false;
        List<Integer> answerIndexes = new ArrayList<>();
        for (int i = 0; i < draft.optionLabels.size(); i++) {
            if (draft.answerLetters.indexOf(draft.optionLabels.get(i)) >= 0) answerIndexes.add(i);
        }
        if (answerIndexes.isEmpty()) return false;
        String prompt = draft.prompt.toString().trim();
        String type;
        if (draft.answerLetters.length() > 1) type = "多选题";
        else if (prompt.contains("判断") || (draft.options.size() == 2
                && (draft.options.contains("正确") || draft.options.contains("错误")
                || draft.options.contains("对") || draft.options.contains("错")))) type = "判断题";
        else type = "单选题";
        output.add(new QuestionEntity(type, prompt,
                QuizConverters.stringsToJson(draft.options),
                QuizConverters.integersToJson(answerIndexes), draft.explanation.toString().trim()));
        return true;
    }

    private static void appendLine(StringBuilder target, String line) {
        if (target.length() > 0) target.append('\n');
        target.append(line);
    }

    static final class ImportResult {
        final List<QuestionEntity> questions;
        final int ignoredCount;

        ImportResult(List<QuestionEntity> questions, int ignoredCount) {
            this.questions = Collections.unmodifiableList(new ArrayList<>(questions));
            this.ignoredCount = ignoredCount;
        }
    }

    private static final class Draft {
        final StringBuilder prompt = new StringBuilder();
        final List<String> optionLabels = new ArrayList<>();
        final List<String> options = new ArrayList<>();
        final StringBuilder answerLetters = new StringBuilder();
        final StringBuilder explanation = new StringBuilder();
        boolean inExplanation;
    }
}
