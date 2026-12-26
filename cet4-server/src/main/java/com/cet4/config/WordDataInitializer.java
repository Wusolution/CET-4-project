package com.cet4.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet4.entity.Word;
import com.cet4.mapper.WordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 启动时按词书导入 classpath 下的内置 CSV 词库（某词书单词数为 0 时才导入）。
 * CSV 格式：word,phonetic,meaning ，每行一个单词（音标可为空）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WordDataInitializer implements ApplicationRunner {

    private static final Map<String, String> BOOK_CSV = new LinkedHashMap<>() {{
        put("CET4", "data/cet4-words.csv");
        put("CET6", "data/cet6-words.csv");
    }};

    private final WordMapper wordMapper;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        for (Map.Entry<String, String> entry : BOOK_CSV.entrySet()) {
            importBook(entry.getKey(), entry.getValue());
        }
    }

    private void importBook(String book, String csvPath) throws Exception {
        Long count = wordMapper.selectCount(new LambdaQueryWrapper<Word>().eq(Word::getBook, book));
        if (count != null && count > 0) {
            log.info("词书 {} 已有 {} 个单词，跳过导入", book, count);
            return;
        }
        List<Word> words = new ArrayList<>();
        ClassPathResource resource = new ClassPathResource(csvPath);
        try (InputStream in = resource.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",", 3);
                if (parts.length < 3) {
                    log.warn("忽略格式错误的行: {}", line);
                    continue;
                }
                Word w = new Word();
                w.setWord(parts[0].trim());
                w.setPhonetic(parts[1].trim().isEmpty() ? null : parts[1].trim());
                w.setMeaning(parts[2].trim());
                w.setBook(book);
                words.add(w);
            }
        }
        for (Word w : words) {
            wordMapper.insert(w);
        }
        log.info("词书 {} 导入完成，共 {} 个单词", book, words.size());
    }
}
