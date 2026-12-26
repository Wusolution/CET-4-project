package com.cet4.dto;

import com.cet4.entity.Word;

public record WordVO(
        Long id,
        String word,
        String phonetic,
        String meaning,
        String book
) {
    public static WordVO from(Word w) {
        return new WordVO(w.getId(), w.getWord(), w.getPhonetic(), w.getMeaning(), w.getBook());
    }
}
