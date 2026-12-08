package com.example.nagoyameshi.form;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewForm {
    @NotNull(message = "評価を選択してください。")
    @Min(value = 1, message = "1以上の評価を選択してください。")
    @Max(value = 5, message = "5以下の評価を選択してください。")
    private Integer score;

    @NotBlank(message = "感想を入力してください。")
    private String content;
}
