package com.cet4.config;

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
import java.util.List;

/**
 * 首次启动时若 word 表为空，自动导入 classpath 下的内置四级核心词 CSV。
 * CSV 格式：word,phonetic,meaning ，每行一个单词（音标可为空）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WordDataInitializer implements ApplicationRunner {

    private static final String CSV_PATH = "data/cet4-words.csv";

    private final WordMapper wordMapper;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Long count = wordMapper.selectCount(null);
        if (count != null && count > 0) {
            log.info("单词表已有 {} 个单词，跳过内置词库导入", count);
            return;
        }
        List<Word> words = new ArrayList<>();
        ClassPathResource resource = new ClassPathResource(CSV_PATH);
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
                words.add(w);
            }
        }
        for (Word w : words) {
            wordMapper.insert(w);
        }
        log.info("内置词库导入完成，共 {} 个单词", words.size());
    }
}
